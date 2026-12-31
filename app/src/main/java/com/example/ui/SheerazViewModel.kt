package com.example.ui

import android.graphics.Bitmap
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.SheerazAiService
import com.example.core.AppLanguage
import com.example.core.PreferencesManager
import com.example.core.ThemeMode
import com.example.core.UserPreferences
import com.example.data.CartItem
import com.example.data.Order
import com.example.data.OrderStatus
import com.example.data.PaymentMethod
import com.example.data.Product
import com.example.data.PromoBanner
import com.example.data.SavedDesign
import com.example.data.SheerazRepository
import com.example.data.StarterCatalog
import com.example.data.StudioTemplate
import com.example.data.UserProfile
import com.example.data.WishlistItem
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface TryOnUiState {
    data object Idle : TryOnUiState
    data object Loading : TryOnUiState
    data class Success(val resultBitmap: Bitmap) : TryOnUiState
    data class Error(val message: String) : TryOnUiState
}

sealed interface AiTextUiState {
    data object Idle : AiTextUiState
    data object Loading : AiTextUiState
    data class Streaming(val text: String) : AiTextUiState
    data class Success(val text: String) : AiTextUiState
    data class Error(val message: String) : AiTextUiState
}

class SheerazViewModel(
    private val repository: SheerazRepository,
    private val preferencesManager: PreferencesManager,
    private val aiService: SheerazAiService,
    private val currentUserId: String,
    private val currentUser: FirebaseUser,
    val isAdmin: Boolean
) : ViewModel() {

    private companion object {
        const val TAG = "SheerazVM"
        const val STOP_TIMEOUT = 5_000L
    }

    val preferences: StateFlow<UserPreferences> = preferencesManager.preferencesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT), UserPreferences())

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    fun showMessage(msg: String) {
        _toastMessage.value = msg
    }

    fun clearMessage() {
        _toastMessage.value = null
    }

    private fun <T> unwrapFirestoreError(streamName: String): suspend kotlinx.coroutines.flow.FlowCollector<T>.(Throwable) -> Unit = { error ->
        val fsError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (fsError == null && error is CancellationException) throw error
        Log.w(TAG, "Stream $streamName error", fsError ?: error)
    }

    val userProfile: StateFlow<UserProfile?> = repository.observeUserProfile(currentUserId)
        .catch(unwrapFirestoreError("userProfile"))
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT), null)

    val remoteProducts: StateFlow<List<Product>> = repository.observeProducts(isAdmin)
        .catch(unwrapFirestoreError("products"))
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT), emptyList())

    val catalogProducts: StateFlow<List<Product>> = remoteProducts
        .combine(MutableStateFlow(StarterCatalog.products)) { remote, starter ->
            if (remote.isNotEmpty()) remote else starter
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT), StarterCatalog.products)

    val banners: StateFlow<List<PromoBanner>> = repository.observeBanners(isAdmin)
        .catch(unwrapFirestoreError("banners"))
        .combine(MutableStateFlow(StarterCatalog.banners)) { remote, starter ->
            if (remote.isNotEmpty()) remote else starter
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT), StarterCatalog.banners)

    val templates: StateFlow<List<StudioTemplate>> = repository.observeTemplates(isAdmin)
        .catch(unwrapFirestoreError("templates"))
        .combine(MutableStateFlow(StarterCatalog.templates)) { remote, starter ->
            if (remote.isNotEmpty()) remote else starter
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT), StarterCatalog.templates)

    val cartItems: StateFlow<List<CartItem>> = repository.observeCart(currentUserId)
        .catch(unwrapFirestoreError("cart"))
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT), emptyList())

    val wishlistItems: StateFlow<List<WishlistItem>> = repository.observeWishlist(currentUserId)
        .catch(unwrapFirestoreError("wishlist"))
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT), emptyList())

    val orders: StateFlow<List<Order>> = repository.observeOrders(currentUserId, isAdmin)
        .catch(unwrapFirestoreError("orders"))
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT), emptyList())

    val savedDesigns: StateFlow<List<SavedDesign>> = repository.observeSavedDesigns(currentUserId)
        .catch(unwrapFirestoreError("designs"))
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT), emptyList())

    // --- AI Virtual Try-On State ---
    private val _tryOnState = MutableStateFlow<TryOnUiState>(TryOnUiState.Idle)
    val tryOnState: StateFlow<TryOnUiState> = _tryOnState.asStateFlow()

    // --- AI Creative Assistant State ---
    private val _aiTextState = MutableStateFlow<AiTextUiState>(AiTextUiState.Idle)
    val aiTextState: StateFlow<AiTextUiState> = _aiTextState.asStateFlow()

    // --- Admin busy state ---
    private val _isAdminBusy = MutableStateFlow(false)
    val isAdminBusy: StateFlow<Boolean> = _isAdminBusy.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureUserProfile(currentUser)
        }
    }

    // --- Preferences ---
    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { preferencesManager.setThemeMode(mode) }
    }

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch {
            preferencesManager.setLanguage(language)
            val profile = userProfile.value
            if (profile != null) {
                repository.updateUserProfile(
                    userId = currentUserId,
                    displayName = profile.displayName.ifBlank { currentUser.displayName ?: "Member" },
                    phone = profile.phone,
                    address = profile.address,
                    preferredLanguage = language.code
                )
            }
        }
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        viewModelScope.launch { preferencesManager.setNotificationsEnabled(enabled) }
    }

    fun setAutoDeletePhotos(enabled: Boolean) {
        viewModelScope.launch { preferencesManager.setAutoDeletePhotos(enabled) }
    }

    fun recordDownload() {
        viewModelScope.launch { preferencesManager.incrementDownloads() }
    }

    fun markProductViewed(productId: String) {
        viewModelScope.launch { preferencesManager.addRecentProduct(productId) }
    }

    // --- Profile ---
    fun updateProfile(displayName: String, phone: String, address: String) {
        viewModelScope.launch {
            val lang = preferences.value.language.code
            val res = repository.updateUserProfile(currentUserId, displayName, phone, address, lang)
            res.onSuccess { showMessage("Profile updated successfully") }
                .onFailure { showMessage(it.localizedMessage ?: "Failed to update profile") }
        }
    }

    // --- Shopping Cart ---
    fun addToCart(product: Product, color: String, size: String, qty: Int = 1) {
        viewModelScope.launch {
            repository.addToCart(currentUserId, product, color, size, qty)
                .onSuccess { showMessage("${product.name} added to bag") }
                .onFailure { showMessage(it.localizedMessage ?: "Could not add item to bag") }
        }
    }

    fun updateCartQty(itemId: String, qty: Int) {
        viewModelScope.launch {
            repository.updateCartQuantity(currentUserId, itemId, qty)
                .onFailure { showMessage(it.localizedMessage ?: "Could not update quantity") }
        }
    }

    fun removeCartItem(itemId: String) {
        viewModelScope.launch {
            repository.removeCartItem(currentUserId, itemId)
                .onFailure { showMessage(it.localizedMessage ?: "Could not remove item") }
        }
    }

    // --- Wishlist ---
    fun toggleWishlist(product: Product) {
        viewModelScope.launch {
            val isSaved = wishlistItems.value.any { it.productId == product.id }
            repository.toggleWishlist(currentUserId, product, isSaved)
                .onSuccess { nowSaved ->
                    showMessage(if (nowSaved) "Saved to wishlist" else "Removed from wishlist")
                }
                .onFailure { showMessage(it.localizedMessage ?: "Wishlist update failed") }
        }
    }

    // --- Orders ---
    fun placeOrder(
        customerName: String,
        customerPhone: String,
        shippingAddress: String,
        paymentMethod: PaymentMethod,
        onSuccess: (String) -> Unit
    ) {
        viewModelScope.launch {
            val items = cartItems.value
            repository.placeOrder(
                userId = currentUserId,
                customerName = customerName,
                customerPhone = customerPhone,
                shippingAddress = shippingAddress,
                paymentMethod = paymentMethod,
                cartItems = items
            ).onSuccess { tracking ->
                showMessage("Order placed! Tracking: $tracking")
                onSuccess(tracking)
            }.onFailure {
                showMessage(it.localizedMessage ?: "Order could not be placed")
            }
        }
    }

    fun cancelOrder(orderId: String) {
        viewModelScope.launch {
            repository.cancelOrder(orderId)
                .onSuccess { showMessage("Order cancelled") }
                .onFailure { showMessage(it.localizedMessage ?: "Could not cancel order") }
        }
    }

    fun adminUpdateOrderStatus(orderId: String, status: OrderStatus) {
        viewModelScope.launch {
            repository.updateOrderStatus(orderId, status)
                .onSuccess { showMessage("Order status updated to ${status.label}") }
                .onFailure { showMessage(it.localizedMessage ?: "Status update failed") }
        }
    }

    // --- Saved Designs ---
    fun saveDesign(design: SavedDesign, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            repository.saveDesign(currentUserId, design)
                .onSuccess {
                    showMessage("Design saved to your account")
                    onDone()
                }
                .onFailure { showMessage(it.localizedMessage ?: "Could not save design") }
        }
    }

    fun deleteDesign(designId: String) {
        viewModelScope.launch {
            repository.deleteDesign(currentUserId, designId)
                .onSuccess { showMessage("Design deleted") }
                .onFailure { showMessage(it.localizedMessage ?: "Delete failed") }
        }
    }

    // --- AI Virtual Try-On ---
    fun resetTryOnState() {
        _tryOnState.value = TryOnUiState.Idle
    }

    fun runVirtualTryOn(
        photo: Bitmap,
        product: Product,
        color: String,
        size: String
    ) {
        viewModelScope.launch {
            _tryOnState.value = TryOnUiState.Loading
            val res = aiService.generateVirtualTryOn(photo, product, color, size)
            res.onSuccess { outputBitmap ->
                _tryOnState.value = TryOnUiState.Success(outputBitmap)
            }.onFailure { err ->
                _tryOnState.value = TryOnUiState.Error(
                    err.localizedMessage ?: "AI virtual try-on failed. Please try again."
                )
            }
        }
    }

    // --- AI Creative Assistant ---
    fun resetAiTextState() {
        _aiTextState.value = AiTextUiState.Idle
    }

    fun generateCreativeContent(prompt: String) {
        viewModelScope.launch {
            _aiTextState.value = AiTextUiState.Loading
            val res = aiService.streamCreativeMessage(prompt) { partial ->
                _aiTextState.value = AiTextUiState.Streaming(partial)
            }
            res.onSuccess { finalText ->
                _aiTextState.value = AiTextUiState.Success(finalText)
            }.onFailure { err ->
                _aiTextState.value = AiTextUiState.Error(
                    err.localizedMessage ?: "AI assistant failed. Please check connection and retry."
                )
            }
        }
    }

    // --- Admin Actions ---
    fun adminSaveProduct(product: Product, isEdit: Boolean, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            _isAdminBusy.value = true
            repository.saveProduct(product, isEdit)
                .onSuccess {
                    showMessage(if (isEdit) "Product updated" else "Product added")
                    onDone()
                }
                .onFailure { showMessage(it.localizedMessage ?: "Product save failed") }
            _isAdminBusy.value = false
        }
    }

    fun adminDeleteProduct(productId: String) {
        viewModelScope.launch {
            repository.deleteProduct(productId)
                .onSuccess { showMessage("Product removed") }
                .onFailure { showMessage(it.localizedMessage ?: "Delete failed") }
        }
    }

    fun adminSaveBanner(banner: PromoBanner, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            repository.saveBanner(banner)
                .onSuccess {
                    showMessage("Banner saved")
                    onDone()
                }
                .onFailure { showMessage(it.localizedMessage ?: "Banner save failed") }
        }
    }

    fun adminDeleteBanner(bannerId: String) {
        viewModelScope.launch {
            repository.deleteBanner(bannerId)
                .onSuccess { showMessage("Banner removed") }
                .onFailure { showMessage(it.localizedMessage ?: "Banner delete failed") }
        }
    }

    fun adminSaveTemplate(template: StudioTemplate, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            repository.saveTemplate(template)
                .onSuccess {
                    showMessage("Template saved")
                    onDone()
                }
                .onFailure { showMessage(it.localizedMessage ?: "Template save failed") }
        }
    }

    fun adminSeedStarterCatalog() {
        viewModelScope.launch {
            _isAdminBusy.value = true
            repository.seedStarterCatalog()
                .onSuccess { count -> showMessage("Published $count starter items to Firestore!") }
                .onFailure { showMessage(it.localizedMessage ?: "Seed failed") }
            _isAdminBusy.value = false
        }
    }
}
