package com.example.ui.screens

import android.graphics.Bitmap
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
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.Save
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.core.AppLanguage
import com.example.core.MediaExportHelper
import com.example.data.DesignType
import com.example.data.SavedDesign
import com.example.data.StarterCatalog
import com.example.ui.AiTextUiState
import com.example.ui.theme.AmiriFamily
import com.example.ui.theme.CormorantGaramondFamily
import com.example.ui.theme.NotoNastaliqUrduFamily
import kotlinx.coroutines.launch
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun WishesStudioScreen(
    aiTextState: AiTextUiState,
    initialCategory: String?,
    onGenerateAi: (String) -> Unit,
    onResetAi: () -> Unit,
    onSaveDesign: (SavedDesign) -> Unit,
    onDownloadRecorded: () -> Unit,
    onMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var selectedCategory by remember(initialCategory) {
        mutableStateOf(initialCategory ?: StarterCatalog.wishCategories.first())
    }
    var senderName by remember { mutableStateOf("Ali") }
    var receiverName by remember { mutableStateOf("Ayesha") }
    var dob by remember { mutableStateOf("15 May") }
    var templateGender by remember { mutableStateOf("Female") }
    var cakeStyle by remember { mutableStateOf("Obsidian Gold") }
    var language by remember { mutableStateOf(AppLanguage.EN) }
    var messageText by remember {
        mutableStateOf("May your year sparkle with endless joy, good health, and golden moments.")
    }

    var showBalloons by remember { mutableStateOf(true) }
    var showCandles by remember { mutableStateOf(true) }
    var showFlowers by remember { mutableStateOf(true) }
    var showDecorations by remember { mutableStateOf(true) }
    var bgThemeIdx by remember { mutableIntStateOf(0) }
    var personalPhoto by remember { mutableStateOf<Bitmap?>(null) }

    val bgThemes = remember {
        listOf(
            Triple("Midnight Gold", "#0B1624", "#D4AF37"),
            Triple("Royal Emerald", "#0A2A22", "#E6C667"),
            Triple("Rose Velvet", "#2F1523", "#F3C5A8"),
            Triple("Imperial Sapphire", "#111D3B", "#F5D77F")
        )
    }
    val activeBg = bgThemes[bgThemeIdx]
    val isNewYear = selectedCategory.contains("New Year", ignoreCase = true)
    val isBirthday = selectedCategory.contains("Birthday", ignoreCase = true)

    val photoPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                personalPhoto = MediaExportHelper.decodeScaledBitmap(context, uri, 600)
            }
        }
    }

    val infinite = rememberInfiniteTransition(label = "celebration")
    val animPhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2600, easing = LinearEasing), RepeatMode.Restart),
        label = "phase"
    )

    fun exportBitmap(): Bitmap {
        val header = if (isNewYear) "HAPPY NEW YEAR" else selectedCategory.uppercase()
        val meta = buildString {
            if (isBirthday && dob.isNotBlank()) append("Born: $dob  •  ")
            if (senderName.isNotBlank()) append("From: $senderName")
        }
        return MediaExportHelper.renderStyledCardBitmap(
            backgroundHex = activeBg.second,
            accentHex = activeBg.third,
            header = header,
            primaryNames = receiverName.ifBlank { "Dearest Friend" },
            message = messageText,
            metaLine = meta,
            footer = "Crafted with SHEERAZ Wishes Studio",
            photoOverlay = personalPhoto,
            isLightBackground = false
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Banner Header
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(2.2f)
            ) {
                val preview = if (LocalInspectionMode.current) {
                    painterResource(R.drawable.img_celebration_banner_1798736927207)
                } else null
                AsyncImage(
                    model = R.drawable.img_celebration_banner_1798736927207,
                    contentDescription = "Celebrations Studio Banner",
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
                                listOf(Color(0xEE0A121C), Color(0x880D2331), Color.Transparent)
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .padding(18.dp)
                ) {
                    Text(
                        "Wishes & Celebrations",
                        fontFamily = CormorantGaramondFamily,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.headlineLarge,
                        color = Color(0xFFF3E5B5)
                    )
                    Text(
                        "Design animated birthday cakes, New Year fireworks & Urdu poetry",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFDCE4EE),
                        modifier = Modifier.fillMaxWidth(0.75f)
                    )
                }
            }
        }

        // Category Selector
        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(StarterCatalog.wishCategories) { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = cat },
                        label = { Text(cat) },
                        modifier = Modifier.testTag("wish_cat_$cat")
                    )
                }
            }
        }

        // LIVE Animated Preview Card
        item {
            val accentColor = Color(android.graphics.Color.parseColor(activeBg.third))
            val bgColor = Color(android.graphics.Color.parseColor(activeBg.second))
            val msgFont = when (language) {
                AppLanguage.UR -> NotoNastaliqUrduFamily
                AppLanguage.AR -> AmiriFamily
                else -> CormorantGaramondFamily
            }
            val layoutDir = if (language.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr

            Card(
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(2.dp, accentColor),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .aspectRatio(0.86f)
                    .testTag("wish_live_preview")
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Brush.verticalGradient(listOf(bgColor, bgColor.copy(alpha = 0.88f), Color.Black)))
                ) {
                    // Animated Fireworks / Balloons / Lights Canvas
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val w = size.width
                        val h = size.height

                        if (isNewYear || showDecorations) {
                            // Golden fireworks bursts / sparkling fairy lights
                            val bursts = listOf(Offset(w * 0.2f, h * 0.18f), Offset(w * 0.82f, h * 0.22f))
                            bursts.forEachIndexed { idx, center ->
                                val phase = (animPhase + idx * 0.45f) % 1f
                                val radius = phase * w * 0.18f
                                val rays = 12
                                for (r in 0 until rays) {
                                    val angle = (r * (360f / rays)) * (Math.PI / 180.0)
                                    val ex = center.x + (cos(angle) * radius).toFloat()
                                    val ey = center.y + (sin(angle) * radius).toFloat()
                                    drawCircle(
                                        color = accentColor.copy(alpha = (1f - phase).coerceIn(0f, 0.85f)),
                                        radius = 3.5f,
                                        center = Offset(ex, ey)
                                    )
                                }
                            }
                        }

                        if (showBalloons) {
                            val drift = sin(animPhase * Math.PI * 2).toFloat() * 14f
                            drawCircle(accentColor.copy(alpha = 0.55f), 26f, Offset(w * 0.14f, h * 0.34f + drift))
                            drawCircle(Color(0xFF2AA383).copy(alpha = 0.5f), 22f, Offset(w * 0.88f, h * 0.38f - drift))
                            drawLine(accentColor.copy(alpha = 0.4f), Offset(w * 0.14f, h * 0.34f + drift + 26f), Offset(w * 0.14f, h * 0.48f), 2f)
                            drawLine(Color.White.copy(alpha = 0.35f), Offset(w * 0.88f, h * 0.38f - drift + 22f), Offset(w * 0.88f, h * 0.50f), 2f)
                        }

                        if (showFlowers) {
                            listOf(Offset(w * 0.12f, h * 0.88f), Offset(w * 0.88f, h * 0.88f)).forEach { p ->
                                for (i in 0 until 6) {
                                    val a = (i * 60.0) * (Math.PI / 180.0)
                                    drawCircle(Color(0xFFF3C5A8).copy(alpha = 0.55f), 10f, Offset(p.x + (cos(a) * 14).toFloat(), p.y + (sin(a) * 14).toFloat()))
                                }
                                drawCircle(accentColor, 6f, p)
                            }
                        }
                    }

                    CompositionLocalProvider(LocalLayoutDirection provides layoutDir) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = if (isNewYear) "HAPPY NEW YEAR" else selectedCategory.uppercase(),
                                    style = MaterialTheme.typography.labelLarge,
                                    letterSpacing = 2.sp,
                                    color = accentColor,
                                    fontWeight = FontWeight.Bold
                                )
                                if (isBirthday) {
                                    Text(
                                        text = "$templateGender Edition • $cakeStyle Cake",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFFB4BFCD)
                                    )
                                }
                            }

                            if (personalPhoto != null) {
                                Image(
                                    bitmap = personalPhoto!!.asImageBitmap(),
                                    contentDescription = "Personal celebration photo",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(96.dp)
                                        .clip(CircleShape)
                                        .border(2.dp, accentColor, CircleShape)
                                )
                            } else if (isBirthday) {
                                // Custom Cake with Name
                                Surface(
                                    shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp, bottomStart = 10.dp, bottomEnd = 10.dp),
                                    color = if (cakeStyle.contains("Ivory")) Color(0xFFFAF3E0) else Color(0xFF1F1B18),
                                    border = BorderStroke(2.dp, accentColor),
                                    modifier = Modifier.padding(vertical = 4.dp)
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 10.dp)
                                    ) {
                                        if (showCandles) {
                                            val glow = if (animPhase > 0.5f) Color(0xFFFFD54F) else Color(0xFFFF9800)
                                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                                repeat(3) {
                                                    Box(
                                                        Modifier
                                                            .size(6.dp, 14.dp)
                                                            .clip(RoundedCornerShape(3.dp))
                                                            .background(glow)
                                                    )
                                                }
                                            }
                                            Spacer(Modifier.height(4.dp))
                                        }
                                        Text(
                                            text = receiverName.ifBlank { "Celebrate" },
                                            fontFamily = CormorantGaramondFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 18.sp,
                                            color = accentColor
                                        )
                                    }
                                }
                            }

                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = receiverName.ifBlank { "Dear Friend" },
                                    fontFamily = msgFont,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = if (language == AppLanguage.UR) 28.sp else 34.sp,
                                    color = Color(0xFFFAF6EE),
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = messageText,
                                    fontFamily = msgFont,
                                    fontSize = if (language == AppLanguage.UR) 17.sp else 18.sp,
                                    lineHeight = if (language == AppLanguage.UR) 30.sp else 25.sp,
                                    color = Color(0xFFE2E8F0),
                                    textAlign = TextAlign.Center
                                )
                            }

                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                if (isBirthday && dob.isNotBlank()) {
                                    Text("Birthday: $dob", style = MaterialTheme.typography.labelSmall, color = accentColor)
                                }
                                Text(
                                    text = if (senderName.isNotBlank()) "With Warm Wishes — $senderName" else "SHEERAZ Studio",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = accentColor
                                )
                            }
                        }
                    }
                }
            }
        }

        // Action Bar: Save, Download PNG, Share, Play Chime
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = {
                        val bmp = exportBitmap()
                        scope.launch {
                            MediaExportHelper.saveBitmapToGallery(context, bmp, "SHEERAZ_Wish")
                                .onSuccess {
                                    onDownloadRecorded()
                                    onMessage("Saved high-res PNG to Gallery/SHEERAZ")
                                }
                                .onFailure { onMessage("Save failed: ${it.localizedMessage}") }
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f).testTag("wish_download_btn")
                ) {
                    Icon(Icons.Outlined.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("PNG", style = MaterialTheme.typography.labelMedium)
                }
                OutlinedButton(
                    onClick = {
                        onSaveDesign(
                            SavedDesign(
                                title = "$selectedCategory - ${receiverName.ifBlank { "Friend" }}",
                                designType = if (isNewYear) DesignType.NEW_YEAR.code else if (isBirthday) DesignType.BIRTHDAY.code else DesignType.WISH.code,
                                category = selectedCategory,
                                language = language.code,
                                senderName = senderName,
                                receiverName = receiverName,
                                eventDate = dob,
                                messageText = messageText,
                                templateStyle = activeBg.first,
                                accentColorHex = activeBg.third
                            )
                        )
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f).testTag("wish_save_btn")
                ) {
                    Icon(Icons.Outlined.Save, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Save", style = MaterialTheme.typography.labelMedium)
                }
                OutlinedButton(
                    onClick = {
                        val bmp = exportBitmap()
                        scope.launch {
                            MediaExportHelper.saveExportPngFile(context, bmp, "sheeraz_wish")
                                .onSuccess { file ->
                                    MediaExportHelper.shareFile(context, file, "image/png", "$selectedCategory for $receiverName\n$messageText")
                                }
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f).testTag("wish_share_btn")
                ) {
                    Icon(Icons.Outlined.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Share", style = MaterialTheme.typography.labelMedium)
                }
                OutlinedButton(
                    onClick = { scope.launch { MediaExportHelper.playCelebrationChime(isNewYear) } },
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Outlined.MusicNote, contentDescription = "Play celebration chime", modifier = Modifier.size(18.dp))
                }
            }
        }

        // AI Creative Assistant Card
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                            Text("AI Poetry & Wish Writer", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        }
                        Button(
                            onClick = {
                                val langName = when (language) {
                                    AppLanguage.UR -> "Urdu (in Urdu Nastaliq script)"
                                    AppLanguage.HI -> "Hindi (in Devanagari script)"
                                    AppLanguage.AR -> "Arabic"
                                    AppLanguage.EN -> "English"
                                }
                                val prompt = "Write a heartfelt, poetic, luxurious 2-3 line $selectedCategory message in $langName from '$senderName' to '$receiverName'. Output only the greeting text, no quotes or commentary."
                                onGenerateAi(prompt)
                            },
                            enabled = aiTextState !is AiTextUiState.Loading,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            modifier = Modifier.testTag("wish_ai_generate_btn")
                        ) {
                            Text("Generate")
                        }
                    }

                    when (aiTextState) {
                        is AiTextUiState.Loading -> Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                            Text("Crafting personalized wishes…", style = MaterialTheme.typography.bodySmall)
                        }
                        is AiTextUiState.Streaming -> Text(aiTextState.text, style = MaterialTheme.typography.bodyMedium)
                        is AiTextUiState.Success -> {
                            Text(aiTextState.text, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
                            TextButtonRow(
                                applyText = "Use on Design",
                                onApply = {
                                    messageText = aiTextState.text.trim()
                                    onResetAi()
                                }
                            )
                        }
                        is AiTextUiState.Error -> Text(aiTextState.message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                        AiTextUiState.Idle -> {
                            Text("Tap Generate to write bespoke wishes or poetry with AI in English, Urdu, Hindi, or Arabic.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }

        // Customization Controls
        item {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Personalize Details", style = MaterialTheme.typography.headlineMedium)

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(AppLanguage.entries) { lang ->
                        FilterChip(
                            selected = language == lang,
                            onClick = {
                                language = lang
                                StarterCatalog.samplePoetryByLang[lang.code]?.firstOrNull()?.let { messageText = it }
                            },
                            label = { Text(lang.nativeName) }
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(receiverName, { receiverName = it }, label = { Text("Receiver Name") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(senderName, { senderName = it }, label = { Text("Sender Name") }, singleLine = true, modifier = Modifier.weight(1f))
                }

                if (isBirthday) {
                    OutlinedTextField(dob, { dob = it }, label = { Text("Date of Birth") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Female", "Male").forEach { g ->
                            FilterChip(selected = templateGender == g, onClick = { templateGender = g }, label = { Text("$g Template") })
                        }
                    }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(listOf("Obsidian Gold", "Ivory Pearl", "Emerald Velvet")) { style ->
                            FilterChip(selected = cakeStyle == style, onClick = { cakeStyle = style }, label = { Text("$style Cake") })
                        }
                    }
                }

                OutlinedTextField(
                    value = messageText,
                    onValueChange = { messageText = it },
                    label = { Text("Message / Poetry") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Background Theme", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(bgThemes.indices.toList()) { idx ->
                        FilterChip(
                            selected = bgThemeIdx == idx,
                            onClick = { bgThemeIdx = idx },
                            label = { Text(bgThemes[idx].first) }
                        )
                    }
                }

                OutlinedButton(
                    onClick = { photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Outlined.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(if (personalPhoto == null) "Upload Personal Photo from Gallery" else "Change Uploaded Photo")
                }

                // Toggles
                ToggleRow("Floating Balloons", showBalloons) { showBalloons = it }
                ToggleRow("Twinkling Candles", showCandles) { showCandles = it }
                ToggleRow("Floral Accents", showFlowers) { showFlowers = it }
                ToggleRow("Fireworks & Golden Lights", showDecorations) { showDecorations = it }
            }
        }
    }
}

@Composable
private fun TextButtonRow(applyText: String, onApply: () -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
        Button(onClick = onApply, shape = RoundedCornerShape(10.dp)) {
            Text(applyText)
        }
    }
}

@Composable
private fun ToggleRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium)
        Switch(checked = checked, onCheckedChange = onChange)
    }
}
