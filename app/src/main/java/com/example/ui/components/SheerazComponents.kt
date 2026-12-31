package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Checkroom
import androidx.compose.material.icons.outlined.Devices
import androidx.compose.material.icons.outlined.Diamond
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.IceSkating
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material.icons.outlined.Spa
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.Watch
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.Product
import com.example.data.ProductCategory
import com.example.ui.theme.CormorantGaramondFamily
import com.example.ui.theme.ImperialEmerald
import java.text.NumberFormat
import java.util.Locale

fun formatPkr(amount: Double): String {
    val formatter = NumberFormat.getNumberInstance(Locale.US)
    formatter.maximumFractionDigits = 0
    return "Rs. ${formatter.format(amount)}"
}

fun categoryIcon(category: String): ImageVector = when (category) {
    ProductCategory.MENS_CLOTHING.displayName,
    ProductCategory.WOMENS_CLOTHING.displayName,
    ProductCategory.KIDS_CLOTHING.displayName -> Icons.Outlined.Checkroom
    ProductCategory.SHOES.displayName -> Icons.Outlined.IceSkating
    ProductCategory.SUNGLASSES.displayName -> Icons.Outlined.Visibility
    ProductCategory.WATCHES.displayName -> Icons.Outlined.Watch
    ProductCategory.JEWELLERY.displayName -> Icons.Outlined.Diamond
    ProductCategory.BAGS.displayName -> Icons.Outlined.ShoppingBag
    ProductCategory.BEAUTY.displayName -> Icons.Outlined.Spa
    ProductCategory.ELECTRONICS.displayName -> Icons.Outlined.Devices
    ProductCategory.HOME.displayName -> Icons.Outlined.Home
    else -> Icons.Outlined.AutoAwesome
}

fun categoryGradient(category: String): List<Color> = when (category) {
    ProductCategory.MENS_CLOTHING.displayName -> listOf(Color(0xFF0D2331), Color(0xFF1D4058))
    ProductCategory.WOMENS_CLOTHING.displayName -> listOf(Color(0xFF0F4C3D), Color(0xFF1E7861))
    ProductCategory.KIDS_CLOTHING.displayName -> listOf(Color(0xFF283A63), Color(0xFF47639E))
    ProductCategory.SHOES.displayName -> listOf(Color(0xFF3E2A1E), Color(0xFF6B4834))
    ProductCategory.SUNGLASSES.displayName -> listOf(Color(0xFF1E293B), Color(0xFF4C4128))
    ProductCategory.WATCHES.displayName -> listOf(Color(0xFF0B1929), Color(0xFF3A301A))
    ProductCategory.JEWELLERY.displayName -> listOf(Color(0xFF4A2538), Color(0xFF834A3C))
    ProductCategory.BAGS.displayName -> listOf(Color(0xFF2B2118), Color(0xFF5D4632))
    ProductCategory.BEAUTY.displayName -> listOf(Color(0xFF4E2B34), Color(0xFF82505A))
    ProductCategory.ELECTRONICS.displayName -> listOf(Color(0xFF111E2D), Color(0xFF2A4A63))
    ProductCategory.HOME.displayName -> listOf(Color(0xFF323428), Color(0xFF5E5738))
    else -> listOf(Color(0xFF24243B), Color(0xFF4A4269))
}

@Composable
fun SheerazWordmark(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        val previewPainter = if (LocalInspectionMode.current) {
            painterResource(R.drawable.ic_sheeraz_logo_1798736925823)
        } else null
        AsyncImage(
            model = R.drawable.ic_sheeraz_logo_1798736925823,
            contentDescription = "SHEERAZ logo",
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(10.dp))
        )
        Column {
            Text(
                text = "SHEERAZ",
                fontFamily = CormorantGaramondFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp,
                letterSpacing = 3.sp,
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1
            )
            Text(
                text = "ATELIER • LUXURY • STUDIO",
                style = MaterialTheme.typography.labelSmall,
                letterSpacing = 1.6.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}

@Composable
fun ProductVisualArtwork(
    product: Product,
    modifier: Modifier = Modifier
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_hero_fashion_1798736925992)
    } else null

    if (product.imageUrl.isNotBlank()) {
        AsyncImage(
            model = product.imageUrl,
            contentDescription = product.name,
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = modifier
        )
    } else {
        val gradient = categoryGradient(product.category)
        Box(
            modifier = modifier.background(
                Brush.linearGradient(gradient)
            ),
            contentAlignment = Alignment.Center
        ) {
            // Subtle luxury ring behind icon
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.08f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = categoryIcon(product.category),
                    contentDescription = product.name,
                    tint = Color(0xFFF3E5B5),
                    modifier = Modifier.size(34.dp)
                )
            }
            Text(
                text = product.category.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                letterSpacing = 1.4.sp,
                color = Color.White.copy(alpha = 0.65f),
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(10.dp)
            )
        }
    }
}

@Composable
fun LuxuryProductCard(
    product: Product,
    isWishlisted: Boolean,
    tryNowLabel: String,
    onProductClick: () -> Unit,
    onTryNowClick: () -> Unit,
    onWishlistToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .testTag("product_card_${product.id}")
            .clickable(onClick = onProductClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1.05f)
                    .clip(RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp))
            ) {
                ProductVisualArtwork(
                    product = product,
                    modifier = Modifier.fillMaxSize()
                )
                // Discount badge
                if (product.discountPercent > 0) {
                    Surface(
                        color = ImperialEmerald,
                        shape = RoundedCornerShape(bottomEnd = 12.dp),
                        modifier = Modifier.align(Alignment.TopStart)
                    ) {
                        Text(
                            text = "-${product.discountPercent}%",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
                // Wishlist button (48dp touch target)
                IconButton(
                    onClick = onWishlistToggle,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .testTag("wishlist_btn_${product.id}")
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.45f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isWishlisted) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = "Toggle wishlist",
                            tint = if (isWishlisted) Color(0xFFFF7A85) else Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = product.name,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Star,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = "${product.rating} (${product.reviewCount})",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Row(
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = formatPkr(product.discountedPrice),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    if (product.discountPercent > 0) {
                        Text(
                            text = formatPkr(product.price),
                            style = MaterialTheme.typography.labelSmall,
                            textDecoration = TextDecoration.LineThrough,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                if (product.tryOnSupported) {
                    Spacer(Modifier.height(4.dp))
                    Button(
                        onClick = onTryNowClick,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("try_now_btn_${product.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = tryNowLabel,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SectionHeader(
    title: String,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground
        )
        if (actionLabel != null && onActionClick != null) {
            Text(
                text = actionLabel,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onActionClick)
                    .padding(horizontal = 8.dp, vertical = 12.dp)
            )
        }
    }
}
