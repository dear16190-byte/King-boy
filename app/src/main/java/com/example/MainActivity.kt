package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.outlined.CardGiftcard
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material.icons.outlined.Style
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.ai.SheerazAiService
import com.example.core.PreferencesManager
import com.example.core.ThemeMode
import com.example.core.authStateFlow
import com.example.core.configureAppCheck
import com.example.core.isSheerazAdmin
import com.example.core.signOutUser
import com.example.core.stringsFor
import com.example.data.MainDestination
import com.example.data.Product
import com.example.data.SheerazRepository
import com.example.ui.SheerazViewModel
import com.example.ui.screens.AccountScreen
import com.example.ui.screens.AdminDashboardScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.CardMakerScreen
import com.example.ui.screens.CartAndCheckoutScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.OrdersHistoryScreen
import com.example.ui.screens.ProductDetailScreen
import com.example.ui.screens.ShopScreen
import com.example.ui.screens.VirtualTryOnScreen
import com.example.ui.screens.WishesStudioScreen
import com.example.ui.theme.SheerazTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

sealed interface OverlayScreen {
    data class ProductDetail(val product: Product) : OverlayScreen
    data class VirtualTryOn(val product: Product, val color: String, val size: String) : OverlayScreen
    data object Cart : OverlayScreen
    data object Orders : OverlayScreen
    data object Admin : OverlayScreen
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Wire App Check with launch Intent BEFORE setContent or any Firebase calls
        configureAppCheck(this, intent)

        // STEP 2: Enable Edge-to-Edge luxury display
        enableEdgeToEdge()

        setContent {
            val auth = remember { Firebase.auth }
            val currentUser by auth.authStateFlow()
                .collectAsStateWithLifecycle(initialValue = auth.currentUser)

            val user = currentUser
            if (user == null) {
                SheerazTheme(darkTheme = true) {
                    AuthScreen(onAuthSuccess = {})
                }
            } else {
                key(user.uid) {
                    AuthenticatedSheerazApp(user = user)
                }
            }
        }
    }
}

@Composable
private fun AuthenticatedSheerazApp(user: FirebaseUser) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val vm: SheerazViewModel = viewModel(
        key = user.uid,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                SheerazViewModel(
                    repository = SheerazRepository(db, Firebase.auth),
                    preferencesManager = PreferencesManager(app),
                    aiService = SheerazAiService(),
                    currentUserId = user.uid,
                    currentUser = user,
                    isAdmin = user.isSheerazAdmin()
                )
            }
        }
    )

    val preferences by vm.preferences.collectAsStateWithLifecycle()
    val profile by vm.userProfile.collectAsStateWithLifecycle()
    val products by vm.catalogProducts.collectAsStateWithLifecycle()
    val banners by vm.banners.collectAsStateWithLifecycle()
    val templates by vm.templates.collectAsStateWithLifecycle()
    val cartItems by vm.cartItems.collectAsStateWithLifecycle()
    val wishlistItems by vm.wishlistItems.collectAsStateWithLifecycle()
    val orders by vm.orders.collectAsStateWithLifecycle()
    val savedDesigns by vm.savedDesigns.collectAsStateWithLifecycle()
    val tryOnState by vm.tryOnState.collectAsStateWithLifecycle()
    val aiTextState by vm.aiTextState.collectAsStateWithLifecycle()
    val isAdminBusy by vm.isAdminBusy.collectAsStateWithLifecycle()
    val toastMsg by vm.toastMessage.collectAsStateWithLifecycle()

    val isDark = when (preferences.themeMode) {
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }
    val strings = remember(preferences.language) { stringsFor(preferences.language) }
    val wishlistIds = remember(wishlistItems) { wishlistItems.map { it.productId }.toSet() }
    val cartCount = remember(cartItems) { cartItems.sumOf { it.quantity }.toInt() }

    var activeTab by remember { mutableStateOf(MainDestination.HOME) }
    var pendingShopCategory by remember { mutableStateOf<String?>(null) }
    var pendingStudioCategory by remember { mutableStateOf<String?>(null) }
    var overlay by remember { mutableStateOf<OverlayScreen?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(toastMsg) {
        val m = toastMsg
        if (!m.isNullOrBlank()) {
            snackbarHostState.showSnackbar(m)
            vm.clearMessage()
        }
    }

    SheerazTheme(
        darkTheme = isDark,
        isRtl = preferences.language.isRtl
    ) {
        val currentOverlay = overlay
        if (currentOverlay != null) {
            Scaffold(
                snackbarHost = { SnackbarHost(snackbarHostState) }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    when (currentOverlay) {
                        is OverlayScreen.ProductDetail -> {
                            ProductDetailScreen(
                                product = currentOverlay.product,
                                isWishlisted = wishlistIds.contains(currentOverlay.product.id),
                                strings = strings,
                                onBack = { overlay = null },
                                onTryNow = { p, color, size ->
                                    overlay = OverlayScreen.VirtualTryOn(p, color, size)
                                },
                                onAddToCart = { p, color, size -> vm.addToCart(p, color, size) },
                                onBuyNow = { p, color, size ->
                                    vm.addToCart(p, color, size)
                                    overlay = OverlayScreen.Cart
                                },
                                onWishlistToggle = { vm.toggleWishlist(it) }
                            )
                        }

                        is OverlayScreen.VirtualTryOn -> {
                            VirtualTryOnScreen(
                                product = currentOverlay.product,
                                initialColor = currentOverlay.color,
                                initialSize = currentOverlay.size,
                                tryOnState = tryOnState,
                                autoDeleteTempFile = preferences.privacyAutoDeletePhotos,
                                onBack = { overlay = null },
                                onRunTryOn = { bmp, p, c, s -> vm.runVirtualTryOn(bmp, p, c, s) },
                                onResetTryOn = { vm.resetTryOnState() },
                                onSaveDesignRecord = { vm.saveDesign(it) },
                                onDownloadRecorded = { vm.recordDownload() },
                                onMessage = { vm.showMessage(it) }
                            )
                        }

                        OverlayScreen.Cart -> {
                            CartAndCheckoutScreen(
                                cartItems = cartItems,
                                initialName = profile?.displayName ?: user.displayName.orEmpty(),
                                initialPhone = profile?.phone.orEmpty(),
                                initialAddress = profile?.address.orEmpty(),
                                strings = strings,
                                onBack = { overlay = null },
                                onQtyChange = { id, qty -> vm.updateCartQty(id, qty) },
                                onRemove = { id -> vm.removeCartItem(id) },
                                onPlaceOrder = { n, p, a, m, done -> vm.placeOrder(n, p, a, m, done) }
                            )
                        }

                        OverlayScreen.Orders -> {
                            OrdersHistoryScreen(
                                orders = orders.filter { it.userId == user.uid || !vm.isAdmin },
                                onBack = { overlay = null },
                                onCancelOrder = { vm.cancelOrder(it) }
                            )
                        }

                        OverlayScreen.Admin -> {
                            AdminDashboardScreen(
                                products = products,
                                orders = orders,
                                banners = banners,
                                templates = templates,
                                isBusy = isAdminBusy,
                                onBack = { overlay = null },
                                onSeedStarter = { vm.adminSeedStarterCatalog() },
                                onSaveProduct = { p, isEdit, done -> vm.adminSaveProduct(p, isEdit, done) },
                                onDeleteProduct = { vm.adminDeleteProduct(it) },
                                onUpdateOrderStatus = { id, st -> vm.adminUpdateOrderStatus(id, st) },
                                onSaveBanner = { b, done -> vm.adminSaveBanner(b, done) },
                                onDeleteBanner = { vm.adminDeleteBanner(it) },
                                onSaveTemplate = { t, done -> vm.adminSaveTemplate(t, done) }
                            )
                        }
                    }
                }
            }
        } else {
            Scaffold(
                snackbarHost = { SnackbarHost(snackbarHostState) },
                bottomBar = {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        val navItems = listOf(
                            Triple(MainDestination.HOME, strings.navHome, Icons.Filled.Home to Icons.Outlined.Home),
                            Triple(MainDestination.SHOP, strings.navShop, Icons.Filled.ShoppingBag to Icons.Outlined.ShoppingBag),
                            Triple(MainDestination.WISHES, strings.navWishes, Icons.Filled.CardGiftcard to Icons.Outlined.CardGiftcard),
                            Triple(MainDestination.CARDS, strings.navCards, Icons.Filled.Style to Icons.Outlined.Style),
                            Triple(MainDestination.ACCOUNT, strings.navAccount, Icons.Filled.Person to Icons.Outlined.Person),
                        )
                        navItems.forEach { (dest, label, icons) ->
                            val selected = activeTab == dest
                            NavigationBarItem(
                                selected = selected,
                                onClick = { activeTab = dest },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) icons.first else icons.second,
                                        contentDescription = label
                                    )
                                },
                                label = { Text(label, maxLines = 1) },
                                modifier = Modifier.testTag("nav_${dest.route}")
                            )
                        }
                    }
                }
            ) { innerPadding ->
                Crossfade(
                    targetState = activeTab,
                    label = "mainTab",
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) { tab ->
                    when (tab) {
                        MainDestination.HOME -> HomeScreen(
                            strings = strings,
                            products = products,
                            banners = banners,
                            templates = templates,
                            wishlistIds = wishlistIds,
                            recentProductIds = preferences.recentProductIds,
                            cartCount = cartCount,
                            onProductClick = { p ->
                                vm.markProductViewed(p.id)
                                overlay = OverlayScreen.ProductDetail(p)
                            },
                            onTryNowClick = { p ->
                                overlay = OverlayScreen.VirtualTryOn(
                                    p,
                                    p.colors.firstOrNull() ?: "Standard",
                                    p.sizes.firstOrNull() ?: "Standard"
                                )
                            },
                            onWishlistToggle = { vm.toggleWishlist(it) },
                            onNavigateTab = { dest, cat ->
                                if (dest == MainDestination.SHOP) pendingShopCategory = cat
                                else pendingStudioCategory = cat
                                activeTab = dest
                            },
                            onOpenCart = { overlay = OverlayScreen.Cart }
                        )

                        MainDestination.SHOP -> ShopScreen(
                            strings = strings,
                            products = products,
                            wishlistIds = wishlistIds,
                            cartCount = cartCount,
                            initialCategory = pendingShopCategory,
                            onProductClick = { p ->
                                vm.markProductViewed(p.id)
                                overlay = OverlayScreen.ProductDetail(p)
                            },
                            onTryNowClick = { p ->
                                overlay = OverlayScreen.VirtualTryOn(
                                    p,
                                    p.colors.firstOrNull() ?: "Standard",
                                    p.sizes.firstOrNull() ?: "Standard"
                                )
                            },
                            onWishlistToggle = { vm.toggleWishlist(it) },
                            onOpenCart = { overlay = OverlayScreen.Cart }
                        )

                        MainDestination.WISHES -> WishesStudioScreen(
                            aiTextState = aiTextState,
                            initialCategory = pendingStudioCategory,
                            onGenerateAi = { vm.generateCreativeContent(it) },
                            onResetAi = { vm.resetAiTextState() },
                            onSaveDesign = { vm.saveDesign(it) },
                            onDownloadRecorded = { vm.recordDownload() },
                            onMessage = { vm.showMessage(it) }
                        )

                        MainDestination.CARDS -> CardMakerScreen(
                            templates = templates,
                            aiTextState = aiTextState,
                            initialCategory = pendingStudioCategory,
                            onGenerateAi = { vm.generateCreativeContent(it) },
                            onResetAi = { vm.resetAiTextState() },
                            onSaveDesign = { vm.saveDesign(it) },
                            onDownloadRecorded = { vm.recordDownload() },
                            onMessage = { vm.showMessage(it) }
                        )

                        MainDestination.ACCOUNT -> AccountScreen(
                            firebaseUser = user,
                            profile = profile,
                            preferences = preferences,
                            strings = strings,
                            isAdmin = vm.isAdmin,
                            ordersCount = orders.count { it.userId == user.uid },
                            cartCount = cartCount,
                            wishlistItems = wishlistItems,
                            savedDesigns = savedDesigns,
                            onUpdateProfile = { n, p, a -> vm.updateProfile(n, p, a) },
                            onLanguageChange = { vm.setLanguage(it) },
                            onThemeChange = { vm.setThemeMode(it) },
                            onNotificationsToggle = { vm.setNotificationsEnabled(it) },
                            onAutoDeleteToggle = { vm.setAutoDeletePhotos(it) },
                            onDeleteDesign = { vm.deleteDesign(it) },
                            onOpenCart = { overlay = OverlayScreen.Cart },
                            onOpenOrders = { overlay = OverlayScreen.Orders },
                            onOpenAdmin = { overlay = OverlayScreen.Admin },
                            onSignOut = { signOutUser(credentialManager, scope) },
                            onMessage = { vm.showMessage(it) }
                        )
                    }
                }
            }
        }
    }
}
