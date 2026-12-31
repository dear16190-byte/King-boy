package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

enum class MainDestination(val route: String) {
    HOME("home"),
    SHOP("shop"),
    WISHES("wishes"),
    CARDS("cards"),
    ACCOUNT("account")
}

enum class ProductCategory(val displayName: String, val tryOnDefault: String = "") {
    MENS_CLOTHING("Men's Clothing", "SHIRT"),
    WOMENS_CLOTHING("Women's Clothing", "DRESS"),
    KIDS_CLOTHING("Kids' Clothing", "SHIRT"),
    SHOES("Shoes", "SHOES"),
    SUNGLASSES("Sunglasses", "SUNGLASSES"),
    WATCHES("Watches", "WATCH"),
    JEWELLERY("Jewellery", "JEWELLERY"),
    BAGS("Bags", "BAG"),
    BEAUTY("Beauty", ""),
    ELECTRONICS("Electronics", ""),
    HOME("Home", ""),
    OTHER("Other", "")
}

enum class OrderStatus(val code: String, val label: String) {
    PLACED("PLACED", "Order Placed"),
    CONFIRMED("CONFIRMED", "Confirmed"),
    PACKED("PACKED", "Packed"),
    SHIPPED("SHIPPED", "In Transit"),
    DELIVERED("DELIVERED", "Delivered"),
    CANCELLED("CANCELLED", "Cancelled");

    companion object {
        fun fromCode(raw: String): OrderStatus =
            entries.firstOrNull { it.code.equals(raw, ignoreCase = true) } ?: PLACED
    }
}

enum class PaymentMethod(val code: String, val label: String) {
    COD("COD", "Cash on Delivery"),
    CARD("CARD", "Debit / Credit Card"),
    WALLET("WALLET", "Mobile Wallet");

    companion object {
        fun fromCode(raw: String): PaymentMethod =
            entries.firstOrNull { it.code.equals(raw, ignoreCase = true) } ?: COD
    }
}

enum class DesignType(val code: String) {
    BIRTHDAY("BIRTHDAY"),
    NEW_YEAR("NEW_YEAR"),
    WISH("WISH"),
    INVITATION("INVITATION"),
    TRY_ON("TRY_ON")
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val email: String = "",
    val phone: String = "",
    val address: String = "",
    val photoUrl: String = "",
    val preferredLanguage: String = "en",
    val role: String = "customer",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Product(
    @DocumentId val id: String = "",
    val name: String = "",
    val description: String = "",
    val category: String = ProductCategory.MENS_CLOTHING.displayName,
    val price: Double = 0.0,
    val discountPercent: Long = 0L,
    val colors: List<String> = emptyList(),
    val sizes: List<String> = emptyList(),
    val imageUrl: String = "",
    val tryOnSupported: Boolean = false,
    val tryOnCategory: String = "",
    val featured: Boolean = false,
    val trending: Boolean = false,
    val newArrival: Boolean = false,
    val deliveryInfo: String = "Standard delivery: 2–4 business days • Free returns within 14 days",
    val rating: Double = 4.7,
    val reviewCount: Long = 0L,
    val stock: Long = 10L,
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val discountedPrice: Double
        get() = if (discountPercent in 1..95) price * (100.0 - discountPercent) / 100.0 else price
}

data class ProductReview(
    val author: String,
    val rating: Int,
    val comment: String,
    val date: String
)

@Keep
@IgnoreExtraProperties
data class CartItem(
    @DocumentId val id: String = "",
    val productId: String = "",
    val name: String = "",
    val category: String = "",
    val unitPrice: Double = 0.0,
    val discountPercent: Long = 0L,
    val quantity: Long = 1L,
    val selectedColor: String = "Standard",
    val selectedSize: String = "M",
    val imageUrl: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val lineFinalPrice: Double
        get() {
            val net = if (discountPercent in 1..95) unitPrice * (100.0 - discountPercent) / 100.0 else unitPrice
            return net * quantity
        }
}

@Keep
@IgnoreExtraProperties
data class WishlistItem(
    @DocumentId val id: String = "",
    val productId: String = "",
    val name: String = "",
    val category: String = "",
    val price: Double = 0.0,
    val discountPercent: Long = 0L,
    val imageUrl: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Order(
    @DocumentId val id: String = "",
    val userId: String = "",
    val customerName: String = "",
    val customerPhone: String = "",
    val shippingAddress: String = "",
    val paymentMethod: String = PaymentMethod.COD.code,
    val itemSummary: String = "",
    val itemCount: Long = 1L,
    val subtotal: Double = 0.0,
    val discountTotal: Double = 0.0,
    val shippingFee: Double = 0.0,
    val totalAmount: Double = 0.0,
    val status: String = OrderStatus.PLACED.code,
    val trackingCode: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SavedDesign(
    @DocumentId val id: String = "",
    val title: String = "",
    val designType: String = DesignType.WISH.code,
    val category: String = "Birthday Wishes",
    val language: String = "en",
    val senderName: String = "",
    val receiverName: String = "",
    val eventDate: String = "",
    val venue: String = "",
    val messageText: String = "",
    val templateStyle: String = "MIDNIGHT_GOLD",
    val accentColorHex: String = "#D4AF37",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PromoBanner(
    @DocumentId val id: String = "",
    val title: String = "",
    val subtitle: String = "",
    val tag: String = "LUXURY EDIT",
    val targetSection: String = "SHOP",
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class StudioTemplate(
    @DocumentId val id: String = "",
    val title: String = "",
    val templateGroup: String = "INVITATION",
    val category: String = "Wedding Invitations",
    val language: String = "en",
    val sampleMessage: String = "",
    val styleKey: String = "MUGHAL_ROYAL",
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)
