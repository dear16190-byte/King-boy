package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.core.SheerazStrings
import com.example.data.MainDestination
import com.example.data.Product
import com.example.data.ProductCategory
import com.example.data.PromoBanner
import com.example.data.StarterCatalog
import com.example.data.StudioTemplate
import com.example.ui.components.LuxuryProductCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.SheerazWordmark
import com.example.ui.components.categoryIcon
import com.example.ui.theme.CormorantGaramondFamily

@Composable
fun HomeScreen(
    strings: SheerazStrings,
    products: List<Product>,
    banners: List<PromoBanner>,
    templates: List<StudioTemplate>,
    wishlistIds: Set<String>,
    recentProductIds: List<String>,
    cartCount: Int,
    onProductClick: (Product) -> Unit,
    onTryNowClick: (Product) -> Unit,
    onWishlistToggle: (Product) -> Unit,
    onNavigateTab: (MainDestination, String?) -> Unit,
    onOpenCart: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var showNotifications by remember { mutableStateOf(false) }

    val featuredProducts by remember(products) { derivedStateOf { products.filter { it.featured }.ifEmpty { products.take(6) } } }
    val trendingProducts by remember(products) { derivedStateOf { products.filter { it.trending }.ifEmpty { products.take(6) } } }
    val newArrivals by remember(products) { derivedStateOf { products.filter { it.newArrival }.ifEmpty { products.take(6) } } }
    val specialOffers by remember(products) { derivedStateOf { products.filter { it.discountPercent >= 15 } } }
    val recentlyViewed by remember(products, recentProductIds) {
        derivedStateOf {
            recentProductIds.mapNotNull { id -> products.firstOrNull { it.id == id } }
        }
    }

    val searchMatches by remember(searchQuery, products, templates) {
        derivedStateOf {
            val q = searchQuery.trim().lowercase()
            if (q.isEmpty()) emptyList<Product>()
            else products.filter {
                it.name.lowercase().contains(q) ||
                    it.category.lowercase().contains(q) ||
                    it.description.lowercase().contains(q)
            }
        }
    }
    val templateMatches by remember(searchQuery, templates) {
        derivedStateOf {
            val q = searchQuery.trim().lowercase()
            if (q.isEmpty()) emptyList<StudioTemplate>()
            else templates.filter {
                it.title.lowercase().contains(q) ||
                    it.category.lowercase().contains(q) ||
                    it.sampleMessage.lowercase().contains(q)
            }
        }
    }

    if (showNotifications) {
        AlertDialog(
            onDismissRequest = { showNotifications = false },
            title = { Text("Notifications") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    NotificationRow("Welcome to SHEERAZ", "Try any shirt, dress, sunglasses or watch with AI Virtual Try-On.")
                    NotificationRow("Festive Offer Live", "Save up to 25% on Aurelia Gold Aviators & Royal Sherwani.")
                    NotificationRow("New Mughal Templates", "Design Urdu RTL & English wedding cards and export high-res PDF.")
                }
            },
            confirmButton = {
                TextButton(onClick = { showNotifications = false }) { Text("Done") }
            }
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // Luxury Header Bar
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 8.dp, top = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                SheerazWordmark()
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onOpenCart,
                        modifier = Modifier.testTag("home_cart_button")
                    ) {
                        BadgedBox(
                            badge = {
                                if (cartCount > 0) {
                                    Badge { Text("$cartCount") }
                                }
                            }
                        ) {
                            Icon(Icons.Outlined.ShoppingBag, contentDescription = "Shopping bag")
                        }
                    }
                    IconButton(
                        onClick = { showNotifications = true },
                        modifier = Modifier.testTag("home_notifications_button")
                    ) {
                        Icon(Icons.Outlined.Notifications, contentDescription = "Notifications")
                    }
                    IconButton(
                        onClick = { onNavigateTab(MainDestination.ACCOUNT, null) },
                        modifier = Modifier.testTag("home_profile_button")
                    ) {
                        Icon(Icons.Outlined.Person, contentDescription = "Profile")
                    }
                }
            }
        }

        // Search Bar
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = {
                    Text(
                        text = strings.searchPlaceholder,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = MaterialTheme.typography.bodyMedium
                    )
                },
                leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Outlined.Close, contentDescription = "Clear search")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .testTag("home_search_input")
            )
        }

        // Inline Universal Search Results
        if (searchQuery.isNotBlank()) {
            item {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Search Results (${searchMatches.size + templateMatches.size})",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    if (searchMatches.isEmpty() && templateMatches.isEmpty()) {
                        Text(
                            text = "No matching products, templates, or poetry found. Try searching 'watch', 'wedding', 'glasses', or 'birthday'.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (searchMatches.isNotEmpty()) {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            items(searchMatches, key = { it.id }) { p ->
                                LuxuryProductCard(
                                    product = p,
                                    isWishlisted = wishlistIds.contains(p.id),
                                    tryNowLabel = strings.tryNow,
                                    onProductClick = { onProductClick(p) },
                                    onTryNowClick = { onTryNowClick(p) },
                                    onWishlistToggle = { onWishlistToggle(p) },
                                    modifier = Modifier.width(178.dp)
                                )
                            }
                        }
                    }
                    if (templateMatches.isNotEmpty()) {
                        templateMatches.forEach { tpl ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        onNavigateTab(
                                            if (tpl.templateGroup == "WISH") MainDestination.WISHES else MainDestination.CARDS,
                                            tpl.category
                                        )
                                    }
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(Modifier.weight(1f)) {
                                        Text(tpl.title, style = MaterialTheme.typography.titleSmall)
                                        Text(tpl.category, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    Text("Open", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelLarge)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Promotional Banners Carousel
        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(banners, key = { it.id }) { banner ->
                    HeroBannerCard(
                        banner = banner,
                        onAction = {
                            val dest = when (banner.targetSection.uppercase()) {
                                "WISHES" -> MainDestination.WISHES
                                "CARDS" -> MainDestination.CARDS
                                else -> MainDestination.SHOP
                            }
                            onNavigateTab(dest, null)
                        }
                    )
                }
            }
        }

        // Popular Categories Strip
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader(
                    title = strings.categoriesTitle,
                    actionLabel = "See All",
                    onActionClick = { onNavigateTab(MainDestination.SHOP, null) },
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(ProductCategory.entries) { cat ->
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .width(76.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { onNavigateTab(MainDestination.SHOP, cat.displayName) }
                                .padding(vertical = 4.dp)
                                .testTag("home_cat_${cat.name}")
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
                                modifier = Modifier.size(56.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = categoryIcon(cat.displayName),
                                        contentDescription = cat.displayName,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = cat.displayName,
                                style = MaterialTheme.typography.labelSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        }
                    }
                }
            }
        }

        // AI Virtual Try-On Spotlight Banner
        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clickable {
                        val firstTryOn = products.firstOrNull { it.tryOnSupported }
                        if (firstTryOn != null) onTryNowClick(firstTryOn)
                    }
                    .testTag("home_ai_studio_card")
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1.7f)
                ) {
                    val studioPreview = if (LocalInspectionMode.current) {
                        painterResource(R.drawable.img_tryon_studio_1798736927186)
                    } else null
                    AsyncImage(
                        model = R.drawable.img_tryon_studio_1798736927186,
                        contentDescription = "AI Virtual Try-On Atelier",
                        placeholder = studioPreview,
                        error = studioPreview,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(Color(0xEE0A121C), Color(0xAA0D2331), Color.Transparent)
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = Color(0xFFD4AF37),
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "POWERED BY AI",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFD4AF37),
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = strings.aiStudioTitle,
                            fontFamily = CormorantGaramondFamily,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = strings.aiStudioSubtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFDCE4EE),
                            maxLines = 2,
                            modifier = Modifier.fillMaxWidth(0.75f)
                        )
                        Spacer(Modifier.height(12.dp))
                        Button(
                            onClick = {
                                val firstTryOn = products.firstOrNull { it.tryOnSupported }
                                if (firstTryOn != null) onTryNowClick(firstTryOn)
                            },
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFFD4AF37),
                                contentColor = Color(0xFF0A121C)
                            )
                        ) {
                            Text(strings.openStudio, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Featured Collection
        item {
            HorizontalProductSection(
                title = strings.featuredTitle,
                products = featuredProducts,
                wishlistIds = wishlistIds,
                tryNowLabel = strings.tryNow,
                onSeeAll = { onNavigateTab(MainDestination.SHOP, null) },
                onProductClick = onProductClick,
                onTryNowClick = onTryNowClick,
                onWishlistToggle = onWishlistToggle
            )
        }

        // Trending Now
        item {
            HorizontalProductSection(
                title = strings.trendingTitle,
                products = trendingProducts,
                wishlistIds = wishlistIds,
                tryNowLabel = strings.tryNow,
                onSeeAll = { onNavigateTab(MainDestination.SHOP, null) },
                onProductClick = onProductClick,
                onTryNowClick = onTryNowClick,
                onWishlistToggle = onWishlistToggle
            )
        }

        // Special Offers
        if (specialOffers.isNotEmpty()) {
            item {
                HorizontalProductSection(
                    title = strings.specialOffersTitle,
                    products = specialOffers,
                    wishlistIds = wishlistIds,
                    tryNowLabel = strings.tryNow,
                    onSeeAll = { onNavigateTab(MainDestination.SHOP, null) },
                    onProductClick = onProductClick,
                    onTryNowClick = onTryNowClick,
                    onWishlistToggle = onWishlistToggle
                )
            }
        }

        // New Arrivals
        item {
            HorizontalProductSection(
                title = strings.newArrivalsTitle,
                products = newArrivals,
                wishlistIds = wishlistIds,
                tryNowLabel = strings.tryNow,
                onSeeAll = { onNavigateTab(MainDestination.SHOP, null) },
                onProductClick = onProductClick,
                onTryNowClick = onTryNowClick,
                onWishlistToggle = onWishlistToggle
            )
        }

        // Recently Viewed
        if (recentlyViewed.isNotEmpty()) {
            item {
                HorizontalProductSection(
                    title = strings.recentlyViewedTitle,
                    products = recentlyViewed,
                    wishlistIds = wishlistIds,
                    tryNowLabel = strings.tryNow,
                    onSeeAll = null,
                    onProductClick = onProductClick,
                    onTryNowClick = onTryNowClick,
                    onWishlistToggle = onWishlistToggle
                )
            }
        }

        // Quick Celebration & Card Maker Entry
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StudioShortcutCard(
                    title = strings.navWishes,
                    subtitle = "Birthday & New Year",
                    accent = Color(0xFFD4AF37),
                    onClick = { onNavigateTab(MainDestination.WISHES, null) },
                    modifier = Modifier.weight(1f)
                )
                StudioShortcutCard(
                    title = strings.navCards,
                    subtitle = "Wedding & Urdu RTL",
                    accent = Color(0xFF2AA383),
                    onClick = { onNavigateTab(MainDestination.CARDS, null) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun HeroBannerCard(
    banner: PromoBanner,
    onAction: () -> Unit
) {
    val bgRes = when (banner.targetSection.uppercase()) {
        "CARDS", "WISHES" -> R.drawable.img_celebration_banner_1798736927207
        else -> R.drawable.img_hero_fashion_1798736925992
    }
    Card(
        shape = RoundedCornerShape(22.dp),
        modifier = Modifier
            .width(316.dp)
            .aspectRatio(16f / 9f)
            .clickable(onClick = onAction)
            .testTag("hero_banner_${banner.id}"),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            val preview = if (LocalInspectionMode.current) painterResource(bgRes) else null
            AsyncImage(
                model = bgRes,
                contentDescription = banner.title,
                placeholder = preview,
                error = preview,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            listOf(Color(0xF00A121C), Color(0x990D2331), Color.Transparent)
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(18.dp),
                verticalArrangement = Arrangement.Center
            ) {
                Surface(
                    color = Color(0xFFD4AF37).copy(alpha = 0.22f),
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = banner.tag.ifBlank { "SHEERAZ" },
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFF3E5B5),
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = banner.title,
                    fontFamily = CormorantGaramondFamily,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = banner.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFFDCE4EE),
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth(0.76f)
                )
            }
        }
    }
}

@Composable
private fun HorizontalProductSection(
    title: String,
    products: List<Product>,
    wishlistIds: Set<String>,
    tryNowLabel: String,
    onSeeAll: (() -> Unit)?,
    onProductClick: (Product) -> Unit,
    onTryNowClick: (Product) -> Unit,
    onWishlistToggle: (Product) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SectionHeader(
            title = title,
            actionLabel = if (onSeeAll != null) "Explore" else null,
            onActionClick = onSeeAll,
            modifier = Modifier.padding(horizontal = 16.dp)
        )
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(products, key = { it.id }) { product ->
                LuxuryProductCard(
                    product = product,
                    isWishlisted = wishlistIds.contains(product.id),
                    tryNowLabel = tryNowLabel,
                    onProductClick = { onProductClick(product) },
                    onTryNowClick = { onTryNowClick(product) },
                    onWishlistToggle = { onWishlistToggle(product) },
                    modifier = Modifier.width(178.dp)
                )
            }
        }
    }
}

@Composable
private fun StudioShortcutCard(
    title: String,
    subtitle: String,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.45f))
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Icon(Icons.Outlined.AutoAwesome, contentDescription = null, tint = accent, modifier = Modifier.size(22.dp))
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun NotificationRow(title: String, body: String) {
    Column {
        Text(title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
        Text(body, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
