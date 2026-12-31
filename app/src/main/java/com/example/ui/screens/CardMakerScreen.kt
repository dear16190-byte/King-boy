package com.example.ui.screens

import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.PictureAsPdf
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
import com.example.data.StudioTemplate
import com.example.ui.AiTextUiState
import com.example.ui.theme.AmiriFamily
import com.example.ui.theme.CormorantGaramondFamily
import com.example.ui.theme.NotoNastaliqUrduFamily
import kotlinx.coroutines.launch

private data class CardStylePreset(
    val key: String,
    val label: String,
    val bgHex: String,
    val accentHex: String,
    val isLight: Boolean,
    val useMughalImage: Boolean = false
)

@Composable
fun CardMakerScreen(
    templates: List<StudioTemplate>,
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

    val stylePresets = remember {
        listOf(
            CardStylePreset("MUGHAL_ROYAL", "Royal Mughal", "#FAF3E4", "#B58E1E", isLight = true, useMughalImage = true),
            CardStylePreset("MIDNIGHT_GOLD", "Midnight Gold", "#0B1624", "#D4AF37", isLight = false),
            CardStylePreset("EMERALD_GOLD", "Pakistani Emerald", "#0A2E25", "#E5C158", isLight = false),
            CardStylePreset("IVORY_LUXE", "Alabaster Ivory", "#FAF6EE", "#8A6B1C", isLight = true)
        )
    }

    var selectedCategory by remember(initialCategory) {
        mutableStateOf(initialCategory ?: StarterCatalog.cardCategories.first())
    }
    var styleIdx by remember { mutableIntStateOf(0) }
    var language by remember { mutableStateOf(AppLanguage.EN) }
    var eventTitle by remember { mutableStateOf("Nikah & Walima Ceremony") }
    var names by remember { mutableStateOf("Zara & Hamza") }
    var message by remember {
        mutableStateOf("Together with their families, request the honour of your presence to celebrate the beginning of their forever.")
    }
    var eventDate by remember { mutableStateOf("Saturday, 20th February 2027 • 7:00 PM") }
    var venue by remember { mutableStateOf("Royal Palm Golf & Country Club, Lahore") }
    var photoBitmap by remember { mutableStateOf<Bitmap?>(null) }

    val activeStyle = stylePresets[styleIdx]
    val invitationTemplates = remember(templates) {
        templates.filter { it.templateGroup == "INVITATION" }
    }

    val photoPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                photoBitmap = MediaExportHelper.decodeScaledBitmap(context, uri, 600)
            }
        }
    }

    fun renderInvitationBitmap(): Bitmap = MediaExportHelper.renderStyledCardBitmap(
        backgroundHex = activeStyle.bgHex,
        accentHex = activeStyle.accentHex,
        header = eventTitle.ifBlank { selectedCategory },
        primaryNames = names.ifBlank { "Special Celebration" },
        message = message,
        metaLine = "$eventDate\n$venue",
        footer = "Designed with SHEERAZ Card Maker",
        photoOverlay = photoBitmap,
        isLightBackground = activeStyle.isLight
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column(modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 12.dp)) {
                Text(
                    "Invitation Card Maker",
                    fontFamily = CormorantGaramondFamily,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.displaySmall,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    "Pakistani Mughal weddings, birthdays & events • Urdu/Arabic RTL • PNG & PDF",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Category Chips
        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(StarterCatalog.cardCategories) { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = {
                            selectedCategory = cat
                            if (cat.contains("Birthday")) eventTitle = "Birthday Soirée"
                            else if (cat.contains("Engagement")) eventTitle = "Engagement Ceremony"
                            else if (cat.contains("Wedding")) eventTitle = "Nikah & Walima Ceremony"
                            else if (cat.contains("Anniversary")) eventTitle = "Golden Anniversary"
                        },
                        label = { Text(cat) }
                    )
                }
            }
        }

        // LIVE Print-Quality Card Preview
        item {
            val accent = Color(android.graphics.Color.parseColor(activeStyle.accentHex))
            val bg = Color(android.graphics.Color.parseColor(activeStyle.bgHex))
            val primaryInk = if (activeStyle.isLight) Color(0xFF1A222E) else Color(0xFFFAF6EE)
            val secondaryInk = if (activeStyle.isLight) Color(0xFF475569) else Color(0xFFDCE4EE)
            val cardFont = when (language) {
                AppLanguage.UR -> NotoNastaliqUrduFamily
                AppLanguage.AR -> AmiriFamily
                else -> CormorantGaramondFamily
            }
            val layoutDir = if (language.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr

            Card(
                shape = RoundedCornerShape(22.dp),
                border = BorderStroke(2.dp, accent),
                elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .aspectRatio(0.75f)
                    .testTag("card_maker_preview")
            ) {
                Box(modifier = Modifier.fillMaxSize().background(bg)) {
                    if (activeStyle.useMughalImage) {
                        val preview = if (LocalInspectionMode.current) {
                            painterResource(R.drawable.img_wedding_card_bg_1798736927129)
                        } else null
                        AsyncImage(
                            model = R.drawable.img_wedding_card_bg_1798736927129,
                            contentDescription = "Royal Mughal floral border background",
                            placeholder = preview,
                            error = preview,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    // Inner ornamental frame
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(if (activeStyle.useMughalImage) 36.dp else 14.dp)
                            .border(1.dp, accent.copy(alpha = 0.7f), RoundedCornerShape(12.dp))
                            .padding(horizontal = 18.dp, vertical = 22.dp)
                    ) {
                        CompositionLocalProvider(LocalLayoutDirection provides layoutDir) {
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.SpaceEvenly
                            ) {
                                Text(
                                    text = if (language == AppLanguage.UR || language == AppLanguage.AR) "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ" else "✦  ${eventTitle.uppercase()}  ✦",
                                    fontFamily = if (language.isRtl) AmiriFamily else CormorantGaramondFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = if (language.isRtl) 20.sp else 14.sp,
                                    letterSpacing = if (language.isRtl) 0.sp else 1.5.sp,
                                    color = accent,
                                    textAlign = TextAlign.Center
                                )

                                if (photoBitmap != null) {
                                    Image(
                                        bitmap = photoBitmap!!.asImageBitmap(),
                                        contentDescription = "Custom card photo",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .size(84.dp)
                                            .clip(CircleShape)
                                            .border(2.dp, accent, CircleShape)
                                    )
                                }

                                Text(
                                    text = names,
                                    fontFamily = cardFont,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = if (language == AppLanguage.UR) 30.sp else 36.sp,
                                    lineHeight = if (language == AppLanguage.UR) 44.sp else 40.sp,
                                    color = primaryInk,
                                    textAlign = TextAlign.Center
                                )

                                Box(
                                    modifier = Modifier
                                        .width(80.dp)
                                        .height(1.dp)
                                        .background(accent)
                                )

                                Text(
                                    text = message,
                                    fontFamily = cardFont,
                                    fontSize = if (language == AppLanguage.UR) 16.sp else 16.sp,
                                    lineHeight = if (language == AppLanguage.UR) 28.sp else 23.sp,
                                    color = secondaryInk,
                                    textAlign = TextAlign.Center
                                )

                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Text(
                                        text = eventDate,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = accent,
                                        textAlign = TextAlign.Center
                                    )
                                    Text(
                                        text = venue,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = primaryInk,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Export Bar: PNG, PDF, Save, Share
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = {
                        val bmp = renderInvitationBitmap()
                        scope.launch {
                            MediaExportHelper.saveBitmapToGallery(context, bmp, "SHEERAZ_Card")
                                .onSuccess {
                                    onDownloadRecorded()
                                    onMessage("Saved high-resolution PNG card to Gallery/SHEERAZ")
                                }
                                .onFailure { onMessage("PNG export failed: ${it.localizedMessage}") }
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f).testTag("card_png_btn")
                ) {
                    Icon(Icons.Outlined.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("PNG", style = MaterialTheme.typography.labelSmall)
                }
                OutlinedButton(
                    onClick = {
                        val bmp = renderInvitationBitmap()
                        scope.launch {
                            MediaExportHelper.exportCardAsPdf(context, bmp, eventTitle)
                                .onSuccess { pdfFile ->
                                    onDownloadRecorded()
                                    MediaExportHelper.shareFile(context, pdfFile, "application/pdf", "$eventTitle — $names")
                                }
                                .onFailure { onMessage("PDF export failed: ${it.localizedMessage}") }
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f).testTag("card_pdf_btn")
                ) {
                    Icon(Icons.Outlined.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("PDF", style = MaterialTheme.typography.labelSmall)
                }
                OutlinedButton(
                    onClick = {
                        onSaveDesign(
                            SavedDesign(
                                title = "$eventTitle — $names",
                                designType = DesignType.INVITATION.code,
                                category = selectedCategory,
                                language = language.code,
                                receiverName = names,
                                eventDate = eventDate,
                                venue = venue,
                                messageText = message,
                                templateStyle = activeStyle.key,
                                accentColorHex = activeStyle.accentHex
                            )
                        )
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f).testTag("card_save_btn")
                ) {
                    Icon(Icons.Outlined.Save, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Save", style = MaterialTheme.typography.labelSmall)
                }
                OutlinedButton(
                    onClick = {
                        val bmp = renderInvitationBitmap()
                        scope.launch {
                            MediaExportHelper.saveExportPngFile(context, bmp, "sheeraz_invitation")
                                .onSuccess { file ->
                                    MediaExportHelper.shareFile(context, file, "image/png", "$eventTitle\n$names\n$eventDate\n$venue")
                                }
                        }
                    },
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Outlined.Share, contentDescription = "Share card", modifier = Modifier.size(16.dp))
                }
            }
        }

        // Templates Strip
        if (invitationTemplates.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Luxury Templates",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(invitationTemplates, key = { it.id }) { tpl ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
                                onClick = {
                                    selectedCategory = tpl.category
                                    eventTitle = tpl.title
                                    message = tpl.sampleMessage
                                    language = AppLanguage.fromCode(tpl.language)
                                    val presetIdx = stylePresets.indexOfFirst { it.key == tpl.styleKey }
                                    if (presetIdx >= 0) styleIdx = presetIdx
                                }
                            ) {
                                Column(Modifier.padding(12.dp).width(150.dp)) {
                                    Text(tpl.title, style = MaterialTheme.typography.titleSmall, maxLines = 1)
                                    Text(tpl.category, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary, maxLines = 1)
                                }
                            }
                        }
                    }
                }
            }
        }

        // AI Invitation Copywriter
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
            ) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                            Text("AI Invitation Wording", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        }
                        Button(
                            onClick = {
                                val langName = when (language) {
                                    AppLanguage.UR -> "Urdu (in proper Urdu script)"
                                    AppLanguage.AR -> "Arabic"
                                    AppLanguage.HI -> "Hindi"
                                    AppLanguage.EN -> "English"
                                }
                                onGenerateAi("Write an elegant, formal 2-sentence $selectedCategory invitation wording in $langName for '$names'. Output only the invitation body.")
                            },
                            enabled = aiTextState !is AiTextUiState.Loading,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            )
                        ) { Text("Write") }
                    }
                    when (aiTextState) {
                        is AiTextUiState.Loading -> CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                        is AiTextUiState.Streaming -> Text(aiTextState.text, style = MaterialTheme.typography.bodySmall)
                        is AiTextUiState.Success -> {
                            Text(aiTextState.text, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                            Button(onClick = { message = aiTextState.text.trim(); onResetAi() }) { Text("Apply to Card") }
                        }
                        is AiTextUiState.Error -> Text(aiTextState.message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                        AiTextUiState.Idle -> Text("Compose authentic Pakistani wedding, engagement, or birthday wording instantly.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }

        // Customization Form
        item {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Customize Text & Style", style = MaterialTheme.typography.headlineMedium)

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(AppLanguage.entries) { lang ->
                        FilterChip(selected = language == lang, onClick = { language = lang }, label = { Text(lang.nativeName) })
                    }
                }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(stylePresets.indices.toList()) { idx ->
                        FilterChip(selected = styleIdx == idx, onClick = { styleIdx = idx }, label = { Text(stylePresets[idx].label) })
                    }
                }

                OutlinedTextField(eventTitle, { eventTitle = it }, label = { Text("Event Title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(names, { names = it }, label = { Text("Names (Couple / Honoree)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(message, { message = it }, label = { Text("Invitation Message") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(eventDate, { eventDate = it }, label = { Text("Date & Time") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(venue, { venue = it }, label = { Text("Venue / Location") }, singleLine = true, modifier = Modifier.fillMaxWidth())

                OutlinedButton(
                    onClick = { photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Outlined.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(if (photoBitmap == null) "Add Personal Photo" else "Change Photo")
                }
            }
        }
    }
}
