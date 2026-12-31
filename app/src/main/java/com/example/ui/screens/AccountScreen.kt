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
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.HelpOutline
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.LocalShipping
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.core.AppLanguage
import com.example.core.MediaExportHelper
import com.example.core.SheerazStrings
import com.example.core.ThemeMode
import com.example.core.UserPreferences
import com.example.data.SavedDesign
import com.example.data.UserProfile
import com.example.data.WishlistItem
import com.example.ui.components.formatPkr
import com.google.firebase.auth.FirebaseUser

@Composable
fun AccountScreen(
    firebaseUser: FirebaseUser,
    profile: UserProfile?,
    preferences: UserPreferences,
    strings: SheerazStrings,
    isAdmin: Boolean,
    ordersCount: Int,
    cartCount: Int,
    wishlistItems: List<WishlistItem>,
    savedDesigns: List<SavedDesign>,
    onUpdateProfile: (String, String, String) -> Unit,
    onLanguageChange: (AppLanguage) -> Unit,
    onThemeChange: (ThemeMode) -> Unit,
    onNotificationsToggle: (Boolean) -> Unit,
    onAutoDeleteToggle: (Boolean) -> Unit,
    onDeleteDesign: (String) -> Unit,
    onOpenCart: () -> Unit,
    onOpenOrders: () -> Unit,
    onOpenAdmin: () -> Unit,
    onSignOut: () -> Unit,
    onMessage: (String) -> Unit
) {
    val context = LocalContext.current

    var showEditProfile by remember { mutableStateOf(false) }
    var showWishlistDialog by remember { mutableStateOf(false) }
    var showDesignsDialog by remember { mutableStateOf(false) }
    var showHelpDialog by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }

    val displayName = profile?.displayName?.ifBlank { firebaseUser.displayName ?: "SHEERAZ Member" }
        ?: (firebaseUser.displayName ?: "SHEERAZ Member")
    val email = profile?.email?.ifBlank { firebaseUser.email ?: "" } ?: (firebaseUser.email ?: "")

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = strings.navAccount,
                style = MaterialTheme.typography.displaySmall,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        // Profile Card
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f))
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    val avatarUrl = profile?.photoUrl?.ifBlank { firebaseUser.photoUrl?.toString() }
                        ?: firebaseUser.photoUrl?.toString()
                    if (!avatarUrl.isNullOrBlank()) {
                        AsyncImage(
                            model = avatarUrl,
                            contentDescription = "Profile photo",
                            modifier = Modifier.size(62.dp).clip(CircleShape)
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(62.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = displayName.take(1).uppercase(),
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    Column(Modifier.weight(1f)) {
                        Text(displayName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(email, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        if (isAdmin) {
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer,
                                shape = RoundedCornerShape(6.dp),
                                modifier = Modifier.padding(top = 4.dp)
                            ) {
                                Text(
                                    "ADMINISTRATOR",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                    IconButton(onClick = { showEditProfile = true }, modifier = Modifier.testTag("edit_profile_btn")) {
                        Icon(Icons.Outlined.Edit, contentDescription = "Edit personal information")
                    }
                }
            }
        }

        // Quick Stats & Actions
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column {
                    AccountMenuRow(Icons.Outlined.LocalShipping, strings.myOrders, "$ordersCount orders", onOpenOrders)
                    HorizontalDivider(Modifier.padding(horizontal = 16.dp))
                    AccountMenuRow(Icons.Outlined.ShoppingBag, strings.cartTitle, "$cartCount items", onOpenCart)
                    HorizontalDivider(Modifier.padding(horizontal = 16.dp))
                    AccountMenuRow(Icons.Outlined.FavoriteBorder, strings.wishlist, "${wishlistItems.size} saved") { showWishlistDialog = true }
                    HorizontalDivider(Modifier.padding(horizontal = 16.dp))
                    AccountMenuRow(Icons.Outlined.Palette, strings.savedDesigns, "${savedDesigns.size} designs") { showDesignsDialog = true }
                    HorizontalDivider(Modifier.padding(horizontal = 16.dp))
                    AccountMenuRow(Icons.Outlined.Download, strings.myDownloads, "${preferences.downloadsCount} exported") {
                        onMessage("Saved PNG & PDF files are stored in Pictures/SHEERAZ & Share Exports.")
                    }
                }
            }
        }

        // Admin Dashboard shortcut (only visible to verified admin)
        if (isAdmin) {
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                    modifier = Modifier.fillMaxWidth().clickable(onClick = onOpenAdmin).testTag("open_admin_btn")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Icon(Icons.Outlined.AdminPanelSettings, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Column {
                                Text(strings.adminDashboard, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text("Manage products, orders, banners & templates", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                        Icon(Icons.Outlined.ChevronRight, contentDescription = null)
                    }
                }
            }
        }

        // Language Settings
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Outlined.Language, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text(strings.languageSettings, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(AppLanguage.entries) { lang ->
                            FilterChip(
                                selected = preferences.language == lang,
                                onClick = { onLanguageChange(lang) },
                                label = { Text(lang.nativeName) },
                                modifier = Modifier.testTag("lang_chip_${lang.code}")
                            )
                        }
                    }
                }
            }
        }

        // Appearance (Dark / Light / System)
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Outlined.DarkMode, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text(strings.appearanceSettings, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ThemeMode.entries.forEach { mode ->
                            FilterChip(
                                selected = preferences.themeMode == mode,
                                onClick = { onThemeChange(mode) },
                                label = { Text(mode.label) },
                                modifier = Modifier.testTag("theme_chip_${mode.key}")
                            )
                        }
                    }
                }
            }
        }

        // Notifications & Privacy
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Outlined.Notifications, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Text("Notifications", style = MaterialTheme.typography.bodyMedium)
                        }
                        Switch(checked = preferences.notificationsEnabled, onCheckedChange = onNotificationsToggle)
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Outlined.Security, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Text("Auto-delete try-on photos", style = MaterialTheme.typography.bodyMedium)
                        }
                        Switch(checked = preferences.privacyAutoDeletePhotos, onCheckedChange = onAutoDeleteToggle)
                    }
                    OutlinedButton(
                        onClick = {
                            val deleted = MediaExportHelper.clearTryOnCache(context)
                            onMessage("Cleared $deleted temporary try-on photos from cache.")
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Wipe Cached Try-On Photos Now")
                    }
                }
            }
        }

        // Support & About
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column {
                    AccountMenuRow(Icons.Outlined.HelpOutline, "Help & Support", "24/7 Care") { showHelpDialog = true }
                    HorizontalDivider(Modifier.padding(horizontal = 16.dp))
                    AccountMenuRow(Icons.Outlined.Info, "About SHEERAZ", "v1.0") { showAboutDialog = true }
                }
            }
        }

        // Sign Out
        item {
            OutlinedButton(
                onClick = onSignOut,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error),
                modifier = Modifier.fillMaxWidth().height(52.dp).testTag("sign_out_btn")
            ) {
                Icon(Icons.AutoMirrored.Outlined.Logout, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                Spacer(Modifier.width(8.dp))
                Text(strings.signOut, color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
            }
        }
    }

    if (showEditProfile) {
        var name by remember { mutableStateOf(displayName) }
        var phone by remember { mutableStateOf(profile?.phone ?: "") }
        var address by remember { mutableStateOf(profile?.address ?: "") }
        AlertDialog(
            onDismissRequest = { showEditProfile = false },
            title = { Text("Edit Profile") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(name, { name = it }, label = { Text("Full Name") }, singleLine = true)
                    OutlinedTextField(phone, { phone = it }, label = { Text("Phone Number") }, singleLine = true)
                    OutlinedTextField(address, { address = it }, label = { Text("Default Shipping Address") }, minLines = 2)
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (name.isNotBlank()) {
                        onUpdateProfile(name, phone, address)
                        showEditProfile = false
                    }
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showEditProfile = false }) { Text("Cancel") } }
        )
    }

    if (showWishlistDialog) {
        AlertDialog(
            onDismissRequest = { showWishlistDialog = false },
            title = { Text(strings.wishlist) },
            text = {
                if (wishlistItems.isEmpty()) Text("No saved favourites yet.")
                else LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(wishlistItems, key = { it.id }) { item ->
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Column(Modifier.weight(1f)) {
                                Text(item.name, style = MaterialTheme.typography.titleSmall)
                                Text(item.category, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Text(formatPkr(item.price), color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showWishlistDialog = false }) { Text("Close") } }
        )
    }

    if (showDesignsDialog) {
        AlertDialog(
            onDismissRequest = { showDesignsDialog = false },
            title = { Text(strings.savedDesigns) },
            text = {
                if (savedDesigns.isEmpty()) Text("No saved wishes or cards yet.")
                else LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(savedDesigns, key = { it.id }) { design ->
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(design.title, style = MaterialTheme.typography.titleSmall)
                                Text("${design.category} • ${design.language.uppercase()}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                            }
                            IconButton(onClick = { onDeleteDesign(design.id) }) {
                                Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete design", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showDesignsDialog = false }) { Text("Close") } }
        )
    }

    if (showHelpDialog) {
        AlertDialog(
            onDismissRequest = { showHelpDialog = false },
            title = { Text("Help & Support") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("• Virtual Try-On uses Firebase AI Logic (`gemini-nano-banana-2.1`) via App Check. Image generation requires an active Firebase Blaze billing plan.")
                    Text("• AI Poetry & Invitation Writer uses Gemini via Firebase AI Logic (no API key required).")
                    Text("• Online payment gateways (Stripe/JazzCash/Easypaisa) require merchant keys for live card processing; COD works immediately.")
                    Text("• Need help? Contact support@sheeraz.app")
                }
            },
            confirmButton = { TextButton(onClick = { showHelpDialog = false }) { Text("OK") } }
        )
    }

    if (showAboutDialog) {
        AlertDialog(
            onDismissRequest = { showAboutDialog = false },
            title = { Text("About SHEERAZ") },
            text = { Text("SHEERAZ — Shop • Try • Create • Celebrate.\n\nOne App. Endless Possibilities.\nLuxury marketplace, AI Virtual Try-On Atelier, Wishes & Celebrations Studio, and Multilingual Wedding & Event Card Maker.") },
            confirmButton = { TextButton(onClick = { showAboutDialog = false }) { Text("Close") } }
        )
    }
}

@Composable
private fun AccountMenuRow(
    icon: ImageVector,
    title: String,
    trailing: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(22.dp))
            Text(title, style = MaterialTheme.typography.bodyLarge)
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(trailing, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Icon(Icons.Outlined.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
        }
    }
}
