package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.core.MediaExportHelper
import com.example.data.DesignType
import com.example.data.Product
import com.example.data.SavedDesign
import com.example.ui.TryOnUiState
import com.example.ui.theme.ImperialEmerald
import kotlinx.coroutines.launch
import java.io.File

@Composable
fun VirtualTryOnScreen(
    product: Product,
    initialColor: String,
    initialSize: String,
    tryOnState: TryOnUiState,
    autoDeleteTempFile: Boolean,
    onBack: () -> Unit,
    onRunTryOn: (Bitmap, Product, String, String) -> Unit,
    onResetTryOn: () -> Unit,
    onSaveDesignRecord: (SavedDesign) -> Unit,
    onDownloadRecorded: () -> Unit,
    onMessage: (String) -> Unit
) {
    BackHandler {
        onResetTryOn()
        onBack()
    }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var selectedColor by remember(product.id) {
        mutableStateOf(initialColor.ifBlank { product.colors.firstOrNull() ?: "Standard" })
    }
    var selectedSize by remember(product.id) {
        mutableStateOf(initialSize.ifBlank { product.sizes.firstOrNull() ?: "Standard" })
    }
    var userPhoto by remember { mutableStateOf<Bitmap?>(null) }
    var tempCameraFile by remember { mutableStateOf<File?>(null) }
    var pendingCameraUri by remember { mutableStateOf<android.net.Uri?>(null) }
    var compareSplit by remember { mutableFloatStateOf(0.55f) }

    val takePictureLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { success ->
        val uri = pendingCameraUri
        if (success && uri != null) {
            scope.launch {
                val bmp = MediaExportHelper.decodeScaledBitmap(context, uri)
                if (bmp != null) {
                    userPhoto = bmp
                    onResetTryOn()
                } else {
                    onMessage("Could not load captured photo.")
                }
            }
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            val (uri, file) = MediaExportHelper.createTryOnCameraUri(context)
            tempCameraFile = file
            pendingCameraUri = uri
            takePictureLauncher.launch(uri)
        } else {
            onMessage("Camera permission is needed to capture a live try-on photo.")
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val bmp = MediaExportHelper.decodeScaledBitmap(context, uri)
                if (bmp != null) {
                    userPhoto = bmp
                    onResetTryOn()
                } else {
                    onMessage("Could not decode selected photo.")
                }
            }
        }
    }

    fun launchLiveCamera() {
        val granted = ContextCompat.checkSelfPermission(
            context, Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED
        if (granted) {
            val (uri, file) = MediaExportHelper.createTryOnCameraUri(context)
            tempCameraFile = file
            pendingCameraUri = uri
            takePictureLauncher.launch(uri)
        } else {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    fun deleteUserPhoto() {
        userPhoto = null
        tempCameraFile?.delete()
        tempCameraFile = null
        MediaExportHelper.clearTryOnCache(context)
        onResetTryOn()
        onMessage("Your photo and temporary cache have been permanently deleted.")
    }

    Scaffold(
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = {
                    if (autoDeleteTempFile) deleteUserPhoto()
                    onResetTryOn()
                    onBack()
                }) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
                Text("AI Virtual Try-On", style = MaterialTheme.typography.headlineMedium)
                IconButton(
                    onClick = { deleteUserPhoto() },
                    modifier = Modifier.testTag("tryon_delete_photo_btn")
                ) {
                    Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete uploaded photo", tint = MaterialTheme.colorScheme.error)
                }
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Product Context Card
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(product.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(
                                "${product.category} • Try-On Target: ${product.tryOnCategory.ifBlank { "APPAREL" }}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                "AI STUDIO",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }

            // Two Options: Open Live Camera / Choose Photo From Gallery
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = { launchLiveCamera() },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .testTag("tryon_camera_button")
                    ) {
                        Icon(Icons.Outlined.CameraAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Live Camera", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .testTag("tryon_gallery_button")
                    ) {
                        Icon(Icons.Outlined.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("From Gallery", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Color & Size Previews
            if (product.colors.isNotEmpty() || product.sizes.isNotEmpty()) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (product.colors.isNotEmpty()) {
                            Text("Preview Color", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(product.colors) { c ->
                                    FilterChip(selected = selectedColor == c, onClick = { selectedColor = c }, label = { Text(c) })
                                }
                            }
                        }
                        if (product.sizes.isNotEmpty()) {
                            Text("Preview Size / Fit", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(product.sizes) { s ->
                                    FilterChip(selected = selectedSize == s, onClick = { selectedSize = s }, label = { Text(s) })
                                }
                            }
                        }
                    }
                }
            }

            // Preview / Comparison Canvas
            item {
                val photo = userPhoto
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    when (val state = tryOnState) {
                        is TryOnUiState.Loading -> {
                            val infinite = rememberInfiniteTransition(label = "shimmer")
                            val alpha by infinite.animateFloat(
                                initialValue = 0.25f,
                                targetValue = 0.7f,
                                animationSpec = infiniteRepeatable(tween(900, easing = LinearEasing), RepeatMode.Reverse),
                                label = "alpha"
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(0.82f)
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(
                                                Color(0xFF0D2331).copy(alpha = alpha + 0.2f),
                                                Color(0xFF1A2C40)
                                            )
                                        )
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(12.dp),
                                    modifier = Modifier.padding(24.dp)
                                ) {
                                    CircularProgressIndicator(color = Color(0xFFD4AF37))
                                    Text(
                                        "AI is tailoring ${product.name} ($selectedColor) onto your photo…",
                                        color = Color.White,
                                        textAlign = TextAlign.Center,
                                        style = MaterialTheme.typography.titleSmall
                                    )
                                    Text(
                                        "Preserving your face, pose & natural lighting (typically 30–60s)",
                                        color = Color(0xFFB4BFCD),
                                        textAlign = TextAlign.Center,
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                            }
                        }

                        is TryOnUiState.Success -> {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                if (photo != null) {
                                    BoxWithConstraints(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .aspectRatio(0.82f)
                                            .clip(RoundedCornerShape(14.dp))
                                    ) {
                                        // Base: Original photo
                                        Image(
                                            bitmap = photo.asImageBitmap(),
                                            contentDescription = "Original photo",
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                        // Overlay: AI Try-On clipped by compareSplit
                                        Image(
                                            bitmap = state.resultBitmap.asImageBitmap(),
                                            contentDescription = "AI Virtual Try-On result",
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .drawWithContent {
                                                    clipRect(left = 0f, top = 0f, right = size.width * compareSplit, bottom = size.height) {
                                                        this@drawWithContent.drawContent()
                                                    }
                                                }
                                        )
                                        // Vertical divider line
                                        Box(
                                            modifier = Modifier
                                                .fillMaxHeight()
                                                .width(2.dp)
                                                .align(Alignment.CenterStart)
                                                .padding(start = 0.dp)
                                        )
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .align(Alignment.BottomCenter)
                                                .padding(10.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Surface(color = Color.Black.copy(alpha = 0.6f), shape = RoundedCornerShape(6.dp)) {
                                                Text("AI Try-On", color = Color(0xFFD4AF37), style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                                            }
                                            Surface(color = Color.Black.copy(alpha = 0.6f), shape = RoundedCornerShape(6.dp)) {
                                                Text("Original", color = Color.White, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                                            }
                                        }
                                    }
                                    Slider(
                                        value = compareSplit,
                                        onValueChange = { compareSplit = it },
                                        valueRange = 0f..1f
                                    )
                                    Text(
                                        "Slide to compare AI Try-On vs. Original photo",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.align(Alignment.CenterHorizontally)
                                    )
                                } else {
                                    Image(
                                        bitmap = state.resultBitmap.asImageBitmap(),
                                        contentDescription = "AI Virtual Try-On result",
                                        contentScale = ContentScale.Fit,
                                        modifier = Modifier.fillMaxWidth().aspectRatio(0.82f)
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Button(
                                        onClick = {
                                            scope.launch {
                                                MediaExportHelper.saveBitmapToGallery(
                                                    context,
                                                    state.resultBitmap,
                                                    "SHEERAZ_TryOn_${product.id}"
                                                ).onSuccess {
                                                    onDownloadRecorded()
                                                    onSaveDesignRecord(
                                                        SavedDesign(
                                                            title = "Try-On: ${product.name}",
                                                            designType = DesignType.TRY_ON.code,
                                                            category = product.category,
                                                            language = "en",
                                                            messageText = "AI Virtual Try-On preview in $selectedColor ($selectedSize)",
                                                            templateStyle = product.tryOnCategory.ifBlank { "TRY_ON" }
                                                        )
                                                    )
                                                    onMessage("Saved try-on preview to Gallery/SHEERAZ")
                                                }.onFailure {
                                                    onMessage("Could not save image: ${it.localizedMessage}")
                                                }
                                            }
                                        },
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(Icons.Outlined.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("Save")
                                    }
                                    OutlinedButton(
                                        onClick = {
                                            scope.launch {
                                                MediaExportHelper.saveExportPngFile(context, state.resultBitmap, "sheeraz_tryon")
                                                    .onSuccess { file ->
                                                        MediaExportHelper.shareFile(
                                                            context, file, "image/png",
                                                            "Check out how ${product.name} looks on me with SHEERAZ AI Try-On!"
                                                        )
                                                    }
                                            }
                                        },
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(Icons.Outlined.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("Share")
                                    }
                                }
                            }
                        }

                        is TryOnUiState.Error -> {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(22.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text("AI Try-On Unavailable", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.error)
                                Text(
                                    state.message,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    "Integration Note: SHEERAZ calls Firebase AI Logic model `gemini-nano-banana-2.1` via App Check (no API key needed). Runtime image editing requires an active Firebase Blaze billing plan.",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    textAlign = TextAlign.Center
                                )
                                if (photo != null) {
                                    Button(onClick = { onRunTryOn(photo, product, selectedColor, selectedSize) }) {
                                        Text("Retry AI Try-On")
                                    }
                                }
                            }
                        }

                        TryOnUiState.Idle -> {
                            if (photo != null) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Image(
                                        bitmap = photo.asImageBitmap(),
                                        contentDescription = "Your selected photo",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .aspectRatio(0.82f)
                                            .clip(RoundedCornerShape(14.dp))
                                    )
                                    Button(
                                        onClick = { onRunTryOn(photo, product, selectedColor, selectedSize) },
                                        shape = RoundedCornerShape(14.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = ImperialEmerald,
                                            contentColor = Color.White
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(54.dp)
                                            .testTag("tryon_generate_button")
                                    ) {
                                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null)
                                        Spacer(Modifier.width(8.dp))
                                        Text("Generate Realistic AI Try-On", fontWeight = FontWeight.Bold)
                                    }
                                }
                            } else {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(28.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(
                                        Icons.Rounded.AutoAwesome,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(48.dp)
                                    )
                                    Text("Upload or Capture Your Photo", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Text(
                                        "Choose a clear, well-lit portrait or full-body photo. AI will preserve your face & proportions while fitting ${product.name}.",
                                        style = MaterialTheme.typography.bodySmall,
                                        textAlign = TextAlign.Center,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Privacy Notice
            item {
                Text(
                    text = "Privacy: Photos are processed securely only when you tap Generate and can be wiped anytime using the delete icon above.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
