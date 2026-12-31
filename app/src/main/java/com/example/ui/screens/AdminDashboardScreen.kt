package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CloudUpload
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.Order
import com.example.data.OrderStatus
import com.example.data.Product
import com.example.data.ProductCategory
import com.example.data.PromoBanner
import com.example.data.StudioTemplate
import com.example.ui.components.formatPkr

@Composable
fun AdminDashboardScreen(
    products: List<Product>,
    orders: List<Order>,
    banners: List<PromoBanner>,
    templates: List<StudioTemplate>,
    isBusy: Boolean,
    onBack: () -> Unit,
    onSeedStarter: () -> Unit,
    onSaveProduct: (Product, Boolean, () -> Unit) -> Unit,
    onDeleteProduct: (String) -> Unit,
    onUpdateOrderStatus: (String, OrderStatus) -> Unit,
    onSaveBanner: (PromoBanner, () -> Unit) -> Unit,
    onDeleteBanner: (String) -> Unit,
    onSaveTemplate: (StudioTemplate, () -> Unit) -> Unit
) {
    BackHandler(onBack = onBack)

    var selectedTab by remember { mutableIntStateOf(0) }
    var editingProduct by remember { mutableStateOf<Product?>(null) }
    var showAddProduct by remember { mutableStateOf(false) }
    var showAddBanner by remember { mutableStateOf(false) }
    var showAddTemplate by remember { mutableStateOf(false) }

    val totalRevenue = orders.filter { it.status != OrderStatus.CANCELLED.code }.sumOf { it.totalAmount }

    Scaffold(
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
                Text("Admin Dashboard", style = MaterialTheme.typography.headlineMedium)
                IconButton(
                    onClick = onSeedStarter,
                    enabled = !isBusy,
                    modifier = Modifier.testTag("admin_seed_button")
                ) {
                    if (isBusy) CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
                    else Icon(Icons.Outlined.CloudUpload, contentDescription = "Seed starter catalog")
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // KPI Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AdminStatCard("Products", "${products.size}", Modifier.weight(1f))
                AdminStatCard("Orders", "${orders.size}", Modifier.weight(1f))
                AdminStatCard("Revenue", formatPkr(totalRevenue), Modifier.weight(1.3f))
            }

            ScrollableTabRow(selectedTabIndex = selectedTab) {
                listOf("Products", "Orders", "Banners", "Templates").forEachIndexed { idx, label ->
                    Tab(
                        selected = selectedTab == idx,
                        onClick = { selectedTab = idx },
                        text = { Text(label) }
                    )
                }
            }

            when (selectedTab) {
                0 -> {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        item {
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Button(
                                    onClick = { showAddProduct = true },
                                    modifier = Modifier.weight(1f).testTag("admin_add_product_btn")
                                ) {
                                    Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Add Product")
                                }
                                OutlinedButton(
                                    onClick = onSeedStarter,
                                    enabled = !isBusy,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Publish Starter")
                                }
                            }
                        }
                        items(products, key = { it.id }) { prod ->
                            Card(
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(Modifier.weight(1f)) {
                                        Text(prod.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                        Text("${prod.category} • ${formatPkr(prod.discountedPrice)} (-${prod.discountPercent}%)", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    IconButton(onClick = { editingProduct = prod }) {
                                        Icon(Icons.Outlined.Edit, contentDescription = "Edit product")
                                    }
                                    IconButton(onClick = { onDeleteProduct(prod.id) }) {
                                        Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete product", tint = MaterialTheme.colorScheme.error)
                                    }
                                }
                            }
                        }
                    }
                }

                1 -> {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (orders.isEmpty()) {
                            item { Text("No orders placed yet.", color = MaterialTheme.colorScheme.onSurfaceVariant) }
                        }
                        items(orders, key = { it.id }) { order ->
                            Card(
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text(order.trackingCode, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                                        Text(formatPkr(order.totalAmount), fontWeight = FontWeight.Bold)
                                    }
                                    Text("${order.customerName} • ${order.shippingAddress}", style = MaterialTheme.typography.bodySmall)
                                    Text(order.itemSummary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        items(OrderStatus.entries) { st ->
                                            FilterChip(
                                                selected = order.status == st.code,
                                                onClick = { onUpdateOrderStatus(order.id, st) },
                                                label = { Text(st.label, style = MaterialTheme.typography.labelSmall) }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                2 -> {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        item {
                            Button(onClick = { showAddBanner = true }, modifier = Modifier.fillMaxWidth()) {
                                Icon(Icons.Outlined.Add, contentDescription = null)
                                Spacer(Modifier.width(6.dp))
                                Text("Add Promotional Banner")
                            }
                        }
                        items(banners, key = { it.id }) { banner ->
                            Card(
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Column(Modifier.weight(1f)) {
                                        Text(banner.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                        Text(banner.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    IconButton(onClick = { onDeleteBanner(banner.id) }) {
                                        Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete banner", tint = MaterialTheme.colorScheme.error)
                                    }
                                }
                            }
                        }
                    }
                }

                3 -> {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        item {
                            Button(onClick = { showAddTemplate = true }, modifier = Modifier.fillMaxWidth()) {
                                Icon(Icons.Outlined.Add, contentDescription = null)
                                Spacer(Modifier.width(6.dp))
                                Text("Add Studio Template")
                            }
                        }
                        items(templates, key = { it.id }) { tpl ->
                            Card(
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Column(Modifier.padding(14.dp)) {
                                    Text("${tpl.title} (${tpl.templateGroup})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text("${tpl.category} • ${tpl.language.uppercase()}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                    Text(tpl.sampleMessage, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddProduct || editingProduct != null) {
        ProductEditorDialog(
            initial = editingProduct,
            onDismiss = {
                showAddProduct = false
                editingProduct = null
            },
            onSave = { prod, isEdit ->
                onSaveProduct(prod, isEdit) {
                    showAddProduct = false
                    editingProduct = null
                }
            }
        )
    }

    if (showAddBanner) {
        var title by remember { mutableStateOf("") }
        var subtitle by remember { mutableStateOf("") }
        var tag by remember { mutableStateOf("NEW EDIT") }
        AlertDialog(
            onDismissRequest = { showAddBanner = false },
            title = { Text("New Banner") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(title, { title = it }, label = { Text("Title") }, singleLine = true)
                    OutlinedTextField(subtitle, { subtitle = it }, label = { Text("Subtitle") })
                    OutlinedTextField(tag, { tag = it }, label = { Text("Badge Tag") }, singleLine = true)
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (title.isNotBlank() && subtitle.isNotBlank()) {
                        onSaveBanner(PromoBanner(title = title, subtitle = subtitle, tag = tag, targetSection = "SHOP", active = true)) {
                            showAddBanner = false
                        }
                    }
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showAddBanner = false }) { Text("Cancel") } }
        )
    }

    if (showAddTemplate) {
        var title by remember { mutableStateOf("") }
        var category by remember { mutableStateOf("Wedding Invitations") }
        var msg by remember { mutableStateOf("") }
        var group by remember { mutableStateOf("INVITATION") }
        AlertDialog(
            onDismissRequest = { showAddTemplate = false },
            title = { Text("New Studio Template") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(title, { title = it }, label = { Text("Template Title") }, singleLine = true)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        FilterChip(selected = group == "INVITATION", onClick = { group = "INVITATION" }, label = { Text("Card") })
                        FilterChip(selected = group == "WISH", onClick = { group = "WISH" }, label = { Text("Wish") })
                    }
                    OutlinedTextField(category, { category = it }, label = { Text("Category") }, singleLine = true)
                    OutlinedTextField(msg, { msg = it }, label = { Text("Sample Message") })
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (title.isNotBlank() && msg.isNotBlank()) {
                        onSaveTemplate(StudioTemplate(title = title, templateGroup = group, category = category, sampleMessage = msg, styleKey = "MUGHAL_ROYAL")) {
                            showAddTemplate = false
                        }
                    }
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showAddTemplate = false }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun AdminStatCard(label: String, value: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(Modifier.padding(12.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        }
    }
}

@Composable
private fun ProductEditorDialog(
    initial: Product?,
    onDismiss: () -> Unit,
    onSave: (Product, Boolean) -> Unit
) {
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var desc by remember { mutableStateOf(initial?.description ?: "") }
    var category by remember { mutableStateOf(initial?.category ?: ProductCategory.MENS_CLOTHING.displayName) }
    var priceText by remember { mutableStateOf(initial?.price?.toString() ?: "") }
    var discountText by remember { mutableStateOf(initial?.discountPercent?.toString() ?: "0") }
    var imageUrl by remember { mutableStateOf(initial?.imageUrl ?: "") }
    var tryOn by remember { mutableStateOf(initial?.tryOnSupported ?: true) }
    var tryOnCat by remember { mutableStateOf(initial?.tryOnCategory ?: "SHIRT") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial != null) "Edit Product" else "Add Product") },
        text = {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                item { OutlinedTextField(name, { name = it }, label = { Text("Product Name") }, singleLine = true, modifier = Modifier.fillMaxWidth()) }
                item { OutlinedTextField(desc, { desc = it }, label = { Text("Description") }, modifier = Modifier.fillMaxWidth()) }
                item { OutlinedTextField(priceText, { priceText = it }, label = { Text("Price (PKR)") }, singleLine = true, modifier = Modifier.fillMaxWidth()) }
                item { OutlinedTextField(discountText, { discountText = it }, label = { Text("Discount %") }, singleLine = true, modifier = Modifier.fillMaxWidth()) }
                item { OutlinedTextField(imageUrl, { imageUrl = it }, label = { Text("Image URL (optional)") }, singleLine = true, modifier = Modifier.fillMaxWidth()) }
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(ProductCategory.entries) { cat ->
                            FilterChip(
                                selected = category == cat.displayName,
                                onClick = {
                                    category = cat.displayName
                                    if (cat.tryOnDefault.isNotEmpty()) tryOnCat = cat.tryOnDefault
                                },
                                label = { Text(cat.displayName, style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                    }
                }
                item {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = tryOn, onCheckedChange = { tryOn = it })
                        Text("Supports AI Virtual Try-On")
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                val p = priceText.toDoubleOrNull() ?: 0.0
                val d = (discountText.toLongOrNull() ?: 0L).coerceIn(0, 95)
                if (name.isNotBlank() && desc.isNotBlank() && p >= 0.0) {
                    val product = (initial ?: Product()).copy(
                        name = name,
                        description = desc,
                        category = category,
                        price = p,
                        discountPercent = d,
                        imageUrl = imageUrl,
                        colors = initial?.colors?.ifEmpty { listOf("Midnight", "Gold", "Ivory") } ?: listOf("Midnight", "Gold", "Ivory"),
                        sizes = initial?.sizes?.ifEmpty { listOf("S", "M", "L", "XL") } ?: listOf("S", "M", "L", "XL"),
                        tryOnSupported = tryOn,
                        tryOnCategory = if (tryOn) tryOnCat else "",
                        active = true
                    )
                    onSave(product, initial != null)
                }
            }) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
