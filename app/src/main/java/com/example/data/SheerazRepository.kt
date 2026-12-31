package com.example.data

import com.example.core.ADMIN_EMAIL
import com.example.core.OperationType
import com.example.core.handleFirestoreError
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlin.random.Random

class SheerazRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth
) {
    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("Please sign in with Google to continue.")

    private fun safeId(raw: String): String =
        raw.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(120).ifBlank { "item_${System.currentTimeMillis()}" }

    // --- User Profile ---
    fun observeUserProfile(userId: String): Flow<UserProfile?> =
        db.collection("users").document(userId)
            .snapshots()
            .map { snapshot ->
                if (snapshot.exists()) {
                    snapshot.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                } else null
            }

    suspend fun ensureUserProfile(user: FirebaseUser): Result<Unit> {
        val path = "users/${user.uid}"
        return try {
            val docRef = db.collection("users").document(user.uid)
            val snap = docRef.get().await()
            if (!snap.exists()) {
                val role = if (user.isEmailVerified && user.email.equals(ADMIN_EMAIL, ignoreCase = true)) "admin" else "customer"
                val payload = mapOf(
                    "userId" to user.uid,
                    "displayName" to (user.displayName?.take(100)?.ifBlank { "SHEERAZ Member" } ?: "SHEERAZ Member"),
                    "email" to (user.email ?: "${user.uid}@sheeraz.app").take(160),
                    "photoUrl" to (user.photoUrl?.toString()?.take(600) ?: ""),
                    "preferredLanguage" to "en",
                    "role" to role,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun updateUserProfile(
        userId: String,
        displayName: String,
        phone: String,
        address: String,
        preferredLanguage: String
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch." }
            val cleanName = displayName.trim().take(100)
            require(cleanName.isNotEmpty()) { "Display name is required." }
            db.collection("users").document(userId).update(
                mapOf(
                    "displayName" to cleanName,
                    "phone" to phone.trim().take(32),
                    "address" to address.trim().take(400),
                    "preferredLanguage" to preferredLanguage.take(10),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- Catalog ---
    fun observeProducts(isAdmin: Boolean): Flow<List<Product>> {
        val query = if (isAdmin) {
            db.collection("products")
        } else {
            db.collection("products").whereEqualTo("active", true)
        }
        return query.snapshots().map { snapshot ->
            snapshot.toObjects(Product::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        }
    }

    fun observeBanners(isAdmin: Boolean): Flow<List<PromoBanner>> {
        val query = if (isAdmin) {
            db.collection("banners")
        } else {
            db.collection("banners").whereEqualTo("active", true)
        }
        return query.snapshots().map { snapshot ->
            snapshot.toObjects(PromoBanner::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        }
    }

    fun observeTemplates(isAdmin: Boolean): Flow<List<StudioTemplate>> {
        val query = if (isAdmin) {
            db.collection("templates")
        } else {
            db.collection("templates").whereEqualTo("active", true)
        }
        return query.snapshots().map { snapshot ->
            snapshot.toObjects(StudioTemplate::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        }
    }

    // --- Shopping Cart ---
    fun observeCart(userId: String): Flow<List<CartItem>> =
        db.collection("users").document(userId).collection("cart")
            .snapshots()
            .map { it.toObjects(CartItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }

    suspend fun addToCart(
        userId: String,
        product: Product,
        selectedColor: String,
        selectedSize: String,
        quantity: Int = 1
    ): Result<Unit> {
        val docId = safeId("${product.id}_${selectedColor}_${selectedSize}")
        val path = "users/$userId/cart/$docId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val docRef = db.collection("users").document(uid).collection("cart").document(docId)
            val existing = docRef.get().await()
            if (existing.exists()) {
                val currentQty = (existing.getLong("quantity") ?: 1L).toInt()
                val nextQty = (currentQty + quantity).coerceIn(1, 99)
                docRef.update(
                    mapOf(
                        "quantity" to nextQty.toLong(),
                        "selectedColor" to selectedColor.take(40).ifBlank { "Standard" },
                        "selectedSize" to selectedSize.take(30).ifBlank { "Standard" },
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                val payload = mapOf(
                    "productId" to product.id.take(128).ifBlank { "prod" },
                    "name" to product.name.take(120),
                    "category" to product.category.take(60),
                    "unitPrice" to product.price.coerceAtLeast(0.0),
                    "discountPercent" to product.discountPercent.coerceIn(0, 95),
                    "quantity" to quantity.coerceIn(1, 99).toLong(),
                    "selectedColor" to selectedColor.take(40).ifBlank { "Standard" },
                    "selectedSize" to selectedSize.take(30).ifBlank { "Standard" },
                    "imageUrl" to product.imageUrl.take(600),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun updateCartQuantity(userId: String, cartItemId: String, newQty: Int): Result<Unit> {
        val path = "users/$userId/cart/$cartItemId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val docRef = db.collection("users").document(uid).collection("cart").document(cartItemId)
            if (newQty <= 0) {
                docRef.delete().await()
            } else {
                docRef.update(
                    mapOf(
                        "quantity" to newQty.coerceIn(1, 99).toLong(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun removeCartItem(userId: String, cartItemId: String): Result<Unit> {
        val path = "users/$userId/cart/$cartItemId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            db.collection("users").document(uid).collection("cart").document(cartItemId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- Wishlist ---
    fun observeWishlist(userId: String): Flow<List<WishlistItem>> =
        db.collection("users").document(userId).collection("wishlist")
            .snapshots()
            .map { it.toObjects(WishlistItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }

    suspend fun toggleWishlist(userId: String, product: Product, currentlySaved: Boolean): Result<Boolean> {
        val docId = safeId(product.id)
        val path = "users/$userId/wishlist/$docId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val docRef = db.collection("users").document(uid).collection("wishlist").document(docId)
            if (currentlySaved) {
                docRef.delete().await()
                Result.success(false)
            } else {
                docRef.set(
                    mapOf(
                        "productId" to product.id.take(128),
                        "name" to product.name.take(120),
                        "category" to product.category.take(60),
                        "price" to product.price.coerceAtLeast(0.0),
                        "discountPercent" to product.discountPercent.coerceIn(0, 95),
                        "imageUrl" to product.imageUrl.take(600),
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                ).await()
                Result.success(true)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    // --- Orders ---
    fun observeOrders(userId: String, isAdmin: Boolean): Flow<List<Order>> {
        val query = if (isAdmin) {
            db.collection("orders")
        } else {
            db.collection("orders").whereEqualTo("userId", userId)
        }
        return query.snapshots().map { snapshot ->
            snapshot.toObjects(Order::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        }
    }

    suspend fun placeOrder(
        userId: String,
        customerName: String,
        customerPhone: String,
        shippingAddress: String,
        paymentMethod: PaymentMethod,
        cartItems: List<CartItem>
    ): Result<String> {
        val orderId = "ord_${System.currentTimeMillis()}_${Random.nextInt(100, 999)}"
        val path = "orders/$orderId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            require(cartItems.isNotEmpty()) { "Your shopping bag is empty." }
            require(customerName.trim().isNotEmpty()) { "Recipient name is required." }
            require(shippingAddress.trim().length >= 5) { "Please enter a complete shipping address." }

            val subtotal = cartItems.sumOf { it.unitPrice * it.quantity }
            val netTotal = cartItems.sumOf { it.lineFinalPrice }
            val discountTotal = (subtotal - netTotal).coerceAtLeast(0.0)
            val shippingFee = if (netTotal >= 15000.0) 0.0 else 250.0
            val grandTotal = netTotal + shippingFee
            val itemCount = cartItems.sumOf { it.quantity }.coerceIn(1, 500)
            val summary = cartItems.joinToString(", ") { "${it.name} (${it.selectedSize}) x${it.quantity}" }.take(1000)
            val trackingCode = "SHZ-${System.currentTimeMillis().toString().takeLast(6)}-${Random.nextInt(10, 99)}"

            val payload = mapOf(
                "userId" to uid,
                "customerName" to customerName.trim().take(120),
                "customerPhone" to customerPhone.trim().take(32),
                "shippingAddress" to shippingAddress.trim().take(500),
                "paymentMethod" to paymentMethod.code,
                "itemSummary" to summary,
                "itemCount" to itemCount,
                "subtotal" to subtotal,
                "discountTotal" to discountTotal,
                "shippingFee" to shippingFee,
                "totalAmount" to grandTotal,
                "status" to OrderStatus.PLACED.code,
                "trackingCode" to trackingCode,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            val batch = db.batch()
            batch.set(db.collection("orders").document(orderId), payload)
            cartItems.forEach { item ->
                if (item.id.isNotBlank()) {
                    batch.delete(db.collection("users").document(uid).collection("cart").document(item.id))
                }
            }
            batch.commit().await()
            Result.success(trackingCode)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun cancelOrder(orderId: String): Result<Unit> {
        val path = "orders/$orderId"
        return try {
            requireUserId()
            db.collection("orders").document(orderId).update(
                mapOf(
                    "status" to OrderStatus.CANCELLED.code,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateOrderStatus(orderId: String, status: OrderStatus): Result<Unit> {
        val path = "orders/$orderId"
        return try {
            requireUserId()
            db.collection("orders").document(orderId).update(
                mapOf(
                    "status" to status.code,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- Saved Designs ---
    fun observeSavedDesigns(userId: String): Flow<List<SavedDesign>> =
        db.collection("users").document(userId).collection("designs")
            .snapshots()
            .map { it.toObjects(SavedDesign::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }

    suspend fun saveDesign(userId: String, design: SavedDesign): Result<Unit> {
        val docId = if (design.id.isNotBlank()) safeId(design.id) else "dsn_${System.currentTimeMillis()}"
        val path = "users/$userId/designs/$docId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val payload = mapOf(
                "title" to design.title.trim().take(120).ifBlank { "Untitled Design" },
                "designType" to design.designType,
                "category" to design.category.take(60).ifBlank { "Custom" },
                "language" to design.language.take(20).ifBlank { "en" },
                "senderName" to design.senderName.trim().take(100),
                "receiverName" to design.receiverName.trim().take(100),
                "eventDate" to design.eventDate.trim().take(60),
                "venue" to design.venue.trim().take(200),
                "messageText" to design.messageText.trim().take(2500).ifBlank { "Best wishes from SHEERAZ" },
                "templateStyle" to design.templateStyle.take(60).ifBlank { "MIDNIGHT_GOLD" },
                "accentColorHex" to design.accentColorHex.take(20).ifBlank { "#D4AF37" },
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("users").document(uid).collection("designs").document(docId).set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteDesign(userId: String, designId: String): Result<Unit> {
        val path = "users/$userId/designs/$designId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            db.collection("users").document(uid).collection("designs").document(designId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- Admin Catalog Management ---
    suspend fun saveProduct(product: Product, isEdit: Boolean): Result<Unit> {
        val docId = if (isEdit && product.id.isNotBlank()) safeId(product.id) else "prod_${System.currentTimeMillis()}"
        val path = "products/$docId"
        return try {
            requireUserId()
            val ref = db.collection("products").document(docId)
            val baseMap = mutableMapOf<String, Any>(
                "name" to product.name.trim().take(120),
                "description" to product.description.trim().take(1500),
                "category" to product.category.take(60),
                "price" to product.price.coerceIn(0.0, 10000000.0),
                "discountPercent" to product.discountPercent.coerceIn(0L, 95L),
                "colors" to product.colors.take(12).map { it.trim().take(60) }.filter { it.isNotEmpty() },
                "sizes" to product.sizes.take(12).map { it.trim().take(60) }.filter { it.isNotEmpty() },
                "imageUrl" to product.imageUrl.trim().take(600),
                "tryOnSupported" to product.tryOnSupported,
                "tryOnCategory" to product.tryOnCategory.take(40),
                "featured" to product.featured,
                "trending" to product.trending,
                "newArrival" to product.newArrival,
                "deliveryInfo" to product.deliveryInfo.take(200),
                "rating" to product.rating.coerceIn(0.0, 5.0),
                "reviewCount" to product.reviewCount.coerceIn(0L, 1000000L),
                "stock" to product.stock.coerceIn(0L, 1000000L),
                "active" to product.active,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (isEdit && product.id.isNotBlank()) {
                ref.update(baseMap).await()
            } else {
                baseMap["createdAt"] = FieldValue.serverTimestamp()
                ref.set(baseMap).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteProduct(productId: String): Result<Unit> {
        val path = "products/$productId"
        return try {
            requireUserId()
            db.collection("products").document(productId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun saveBanner(banner: PromoBanner): Result<Unit> {
        val docId = if (banner.id.isNotBlank()) safeId(banner.id) else "bnr_${System.currentTimeMillis()}"
        val path = "banners/$docId"
        return try {
            requireUserId()
            val payload = mapOf(
                "title" to banner.title.trim().take(100),
                "subtitle" to banner.subtitle.trim().take(240),
                "tag" to banner.tag.trim().take(40),
                "targetSection" to banner.targetSection.take(40).ifBlank { "SHOP" },
                "active" to banner.active,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("banners").document(docId).set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteBanner(bannerId: String): Result<Unit> {
        val path = "banners/$bannerId"
        return try {
            requireUserId()
            db.collection("banners").document(bannerId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun saveTemplate(template: StudioTemplate): Result<Unit> {
        val docId = if (template.id.isNotBlank()) safeId(template.id) else "tpl_${System.currentTimeMillis()}"
        val path = "templates/$docId"
        return try {
            requireUserId()
            val payload = mapOf(
                "title" to template.title.trim().take(100),
                "templateGroup" to template.templateGroup,
                "category" to template.category.take(60),
                "language" to template.language.take(20),
                "sampleMessage" to template.sampleMessage.trim().take(1500),
                "styleKey" to template.styleKey.take(60),
                "active" to template.active,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("templates").document(docId).set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun seedStarterCatalog(): Result<Int> {
        return try {
            requireUserId()
            val batch = db.batch()
            var count = 0
            StarterCatalog.products.forEach { p ->
                val docRef = db.collection("products").document(safeId(p.id))
                batch.set(
                    docRef,
                    mapOf(
                        "name" to p.name,
                        "description" to p.description,
                        "category" to p.category,
                        "price" to p.price,
                        "discountPercent" to p.discountPercent,
                        "colors" to p.colors,
                        "sizes" to p.sizes,
                        "imageUrl" to p.imageUrl,
                        "tryOnSupported" to p.tryOnSupported,
                        "tryOnCategory" to p.tryOnCategory,
                        "featured" to p.featured,
                        "trending" to p.trending,
                        "newArrival" to p.newArrival,
                        "deliveryInfo" to p.deliveryInfo,
                        "rating" to p.rating,
                        "reviewCount" to p.reviewCount,
                        "stock" to p.stock,
                        "active" to true,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                count++
            }
            StarterCatalog.banners.forEach { b ->
                val docRef = db.collection("banners").document(safeId(b.id))
                batch.set(
                    docRef,
                    mapOf(
                        "title" to b.title,
                        "subtitle" to b.subtitle,
                        "tag" to b.tag,
                        "targetSection" to b.targetSection,
                        "active" to true,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                count++
            }
            StarterCatalog.templates.forEach { t ->
                val docRef = db.collection("templates").document(safeId(t.id))
                batch.set(
                    docRef,
                    mapOf(
                        "title" to t.title,
                        "templateGroup" to t.templateGroup,
                        "category" to t.category,
                        "language" to t.language,
                        "sampleMessage" to t.sampleMessage,
                        "styleKey" to t.styleKey,
                        "active" to true,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                count++
            }
            batch.commit().await()
            Result.success(count)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "seed_starter_catalog")
            Result.failure(e)
        }
    }
}
