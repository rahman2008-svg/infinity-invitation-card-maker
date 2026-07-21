package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Invitation
import com.example.viewmodel.InvitationViewModel
import org.json.JSONArray
import org.json.JSONObject

// Sticker data class for live coordinate tracking
data class StickerInstance(val name: String, val x: Float, val y: Float, val scale: Float)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditorScreen(
    viewModel: InvitationViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToDetails: (Int) -> Unit
) {
    val invitation by viewModel.editingInvitation.collectAsState()
    val aiGenerating by viewModel.aiGeneratingText.collectAsState()
    val language by viewModel.appLanguage.collectAsState()

    val context = LocalContext.current

    if (invitation == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = Color(0xFFD4AF37))
        }
        return
    }

    val currentInvitation = invitation!!

    // Parse existing stickers
    var stickersList by remember { mutableStateOf(parseStickers(currentInvitation.stickersJson)) }

    // Keep state of chosen Editor Tab (0: Info, 1: Design, 2: Decor, 3: QR/Music, 4: Advanced)
    var activeTab by remember { mutableStateOf(0) }

    // Screen-level scroll state
    val scrollState = rememberScrollState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(getTranslation("app_title", language), fontWeight = FontWeight.Bold, fontSize = 20.sp, color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                actions = {
                    Button(
                        onClick = {
                            // Update stickers json before saving
                            val updatedStickersJson = serializeStickers(stickersList)
                            viewModel.updateEditingInvitation { it.copy(stickersJson = updatedStickersJson) }
                            viewModel.saveCurrentInvitation { savedId ->
                                Toast.makeText(context, if (language == "bn") "সংরক্ষণ করা হয়েছে!" else "Invitation saved!", Toast.LENGTH_SHORT).show()
                                onNavigateToDetails(savedId)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD4AF37)),
                        modifier = Modifier.testTag("save_invitation_button")
                    ) {
                        Icon(Icons.Default.Save, contentDescription = "Save", tint = Color(0xFF131024), modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(getTranslation("save", language), color = Color(0xFF131024), fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF131024))
            )
        },
        containerColor = Color(0xFF0F0C20)
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(scrollState),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // 1. LIVE PREVIEW BLOCK
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "✨ " + getTranslation("live_preview", language) + " ✨",
                fontSize = 14.sp,
                color = Color(0xFFD4AF37),
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
            Spacer(modifier = Modifier.height(10.dp))

            // Portrait Preview Container (Proportion 9:16)
            Card(
                modifier = Modifier
                    .width(280.dp)
                    .height(500.dp)
                    .shadow(12.dp, RoundedCornerShape(16.dp))
                    .testTag("live_card_preview"),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.Black)
            ) {
                LiveCardPreview(
                    invitation = currentInvitation,
                    stickers = stickersList,
                    onStickersChange = { stickersList = it },
                    language = language
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // 2. TAB CONTROLLER FOR EDITOR PANEL
            ScrollableTabRow(
                selectedTabIndex = activeTab,
                containerColor = Color(0xFF131024),
                contentColor = Color(0xFFD4AF37),
                edgePadding = 12.dp,
                indicator = { tabPositions ->
                    TabRowDefaults.SecondaryIndicator(
                        modifier = Modifier.tabIndicatorOffset(tabPositions[activeTab]),
                        color = Color(0xFFD4AF37)
                    )
                }
            ) {
                Tab(
                    selected = activeTab == 0,
                    onClick = { activeTab = 0 },
                    text = { Text(if (language == "bn") "তথ্য" else "Info", fontWeight = FontWeight.Bold, fontSize = 13.sp) }
                )
                Tab(
                    selected = activeTab == 1,
                    onClick = { activeTab = 1 },
                    text = { Text(if (language == "bn") "ডিজাইন" else "Design", fontWeight = FontWeight.Bold, fontSize = 13.sp) }
                )
                Tab(
                    selected = activeTab == 2,
                    onClick = { activeTab = 2 },
                    text = { Text(if (language == "bn") "সজ্জা" else "Decor", fontWeight = FontWeight.Bold, fontSize = 13.sp) }
                )
                Tab(
                    selected = activeTab == 3,
                    onClick = { activeTab = 3 },
                    text = { Text(if (language == "bn") "কিউআর ও মিউজিক" else "QR & Music", fontWeight = FontWeight.Bold, fontSize = 13.sp) }
                )
                Tab(
                    selected = activeTab == 4,
                    onClick = { activeTab = 4 },
                    text = { Text(if (language == "bn") "কাউন্টডাউন" else "Countdown", fontWeight = FontWeight.Bold, fontSize = 13.sp) }
                )
            }

            // 3. EDITOR PANEL DETAILS
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF131024))
                    .padding(16.dp)
            ) {
                when (activeTab) {
                    0 -> InfoEditorTab(
                        viewModel = viewModel,
                        invitation = currentInvitation,
                        aiGenerating = aiGenerating,
                        language = language
                    )
                    1 -> DesignEditorTab(
                        viewModel = viewModel,
                        invitation = currentInvitation,
                        language = language
                    )
                    2 -> DecorEditorTab(
                        language = language,
                        activeStickers = stickersList,
                        onAddSticker = { stickerName ->
                            stickersList = stickersList + StickerInstance(stickerName, 0.45f, 0.45f, 1.0f)
                            Toast.makeText(context, if (language == "bn") "স্টিকার যোগ হয়েছে! প্রিভিউ থেকে ড্র্যাগ করে বসাতে পারেন।" else "Sticker added! Drag to position on preview card.", Toast.LENGTH_SHORT).show()
                        },
                        onClearAll = { stickersList = emptyList() },
                        onRemoveSticker = { index ->
                            stickersList = stickersList.toMutableList().apply { removeAt(index) }
                        }
                    )
                    3 -> QrMusicEditorTab(
                        viewModel = viewModel,
                        invitation = currentInvitation,
                        language = language
                    )
                    4 -> AdvancedEditorTab(
                        viewModel = viewModel,
                        invitation = currentInvitation,
                        language = language
                    )
                }
            }
            Spacer(modifier = Modifier.height(30.dp))
        }
    }
}

// Live responsive portrait card drawing
@Composable
fun LiveCardPreview(
    invitation: Invitation,
    stickers: List<StickerInstance>,
    onStickersChange: (List<StickerInstance>) -> Unit,
    language: String
) {
    var previewSize by remember { mutableStateOf(IntSize.Zero) }

    // Parse custom fonts
    val customFont = when (invitation.textFont) {
        "Serif" -> FontFamily.Serif
        "Monospace" -> FontFamily.Monospace
        "Cursive" -> FontFamily.Cursive
        "Calligraphy" -> FontFamily.Serif // Simulated elegant font
        else -> FontFamily.Default
    }

    val customFontStyle = if (invitation.textFont == "Calligraphy") FontStyle.Italic else FontStyle.Normal
    val customFontWeight = if (invitation.textFont == "Calligraphy") FontWeight.Bold else FontWeight.Normal

    // Background selection (solid vs gradient)
    val parsedColor = remember(invitation.backgroundColor) {
        try { Color(android.graphics.Color.parseColor(invitation.backgroundColor)) } catch (e: Exception) { Color(0xFF1A1A1A) }
    }

    val gradientBrush = remember(invitation.backgroundGradient) {
        if (invitation.backgroundGradient.isNotEmpty()) {
            val hexColors = invitation.backgroundGradient.split(",")
            val colorsList = hexColors.map {
                try { Color(android.graphics.Color.parseColor(it.trim())) } catch (e: Exception) { Color(0xFF1A1A1A) }
            }
            if (colorsList.size >= 2) {
                Brush.verticalGradient(colorsList)
            } else null
        } else null
    }

    val modifierWithBackground = if (gradientBrush != null) {
        Modifier.background(gradientBrush)
    } else {
        Modifier.background(parsedColor)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .then(modifierWithBackground)
            .onGloballyPositioned { previewSize = it.size }
    ) {
        // Sparkle / Floating element animation if animated is enabled
        if (invitation.animated) {
            FloatingBalloonsAnimation()
        }

        // DRAW DESIGN BORDERS
        BorderOverlay(borderType = invitation.borderType)

        // MAIN CONTENT COMPILER
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Category Icon / Emoji top
            Text(
                text = getEventEmoji(invitation.eventType),
                fontSize = 28.sp,
                modifier = Modifier.padding(top = 8.dp)
            )

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                // Event Title heading
                Text(
                    text = invitation.eventName,
                    fontSize = invitation.fontSize.sp,
                    fontFamily = customFont,
                    fontStyle = customFontStyle,
                    fontWeight = customFontWeight,
                    color = try { Color(android.graphics.Color.parseColor(invitation.textColor)) } catch (e: Exception) { Color.White },
                    textAlign = TextAlign.Center,
                    lineHeight = (invitation.fontSize + 6).sp
                )

                // Host sub-heading
                Text(
                    text = if (language == "bn") "আমন্ত্রণকারী: ${invitation.hostName}" 
                           else if (language == "ar") "الداعي الكريم: ${invitation.hostName}"
                           else "Hosted by: ${invitation.hostName}",
                    fontSize = 11.sp,
                    color = try { Color(android.graphics.Color.parseColor(invitation.textColor)).copy(alpha = 0.8f) } catch (e: Exception) { Color.LightGray },
                    textAlign = TextAlign.Center,
                    fontStyle = FontStyle.Italic
                )
            }

            // Message verse body text
            Text(
                text = invitation.specialMessage,
                fontSize = 12.sp,
                fontFamily = customFont,
                color = try { Color(android.graphics.Color.parseColor(invitation.textColor)).copy(alpha = 0.9f) } catch (e: Exception) { Color.LightGray },
                textAlign = TextAlign.Center,
                lineHeight = 18.sp,
                maxLines = 8,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 10.dp)
            )

            // Date, Time & Venue
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "📅 ${invitation.date}",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = try { Color(android.graphics.Color.parseColor(invitation.textColor)) } catch (e: Exception) { Color.White }
                )
                Text(
                    text = "🕒 ${invitation.time}",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = try { Color(android.graphics.Color.parseColor(invitation.textColor)) } catch (e: Exception) { Color.White }
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "📍 ${invitation.location}",
                    fontSize = 10.sp,
                    color = try { Color(android.graphics.Color.parseColor(invitation.textColor)).copy(alpha = 0.85f) } catch (e: Exception) { Color.LightGray },
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )
            }

            // QR Code or RSVP block bottom
            if (invitation.qrCodeType != "None") {
                Box(
                    modifier = Modifier
                        .size(60.dp)
                        .background(Color.White, RoundedCornerShape(8.dp))
                        .padding(4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        // Draw simulated QR code vector grid
                        val qrWidth = size.width
                        val qrHeight = size.height
                        val rows = 6
                        val cols = 6
                        val stepX = qrWidth / cols
                        val stepY = qrHeight / rows
                        for (r in 0 until rows) {
                            for (c in 0 until cols) {
                                if ((r + c) % 2 == 0 || (r == 0 && c == 0) || (r == rows-1 && c == 0) || (r == 0 && c == cols-1)) {
                                    drawRect(
                                        color = Color.Black,
                                        topLeft = Offset(c * stepX, r * stepY),
                                        size = androidx.compose.ui.geometry.Size(stepX * 0.85f, stepY * 0.85f)
                                    )
                                }
                            }
                        }
                    }
                }
            } else if (invitation.rsvpNumber.isNotEmpty()) {
                Text(
                    text = if (language == "bn") "উত্তরদানে (RSVP): ${invitation.rsvpNumber}" 
                           else if (language == "ar") "لتأكيد الحضور: ${invitation.rsvpNumber}"
                           else "RSVP: ${invitation.rsvpNumber}",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = try { Color(android.graphics.Color.parseColor(invitation.textColor)) } catch (e: Exception) { Color.White }
                )
            }
        }

        // FLOATING STICKERS LAYER (Allows dragging and repositioning directly on preview!)
        stickers.forEachIndexed { index, sticker ->
            val sizePx = 40.dp
            val initialX = if (previewSize.width > 0) (sticker.x * previewSize.width) else 100f
            val initialY = if (previewSize.height > 0) (sticker.y * previewSize.height) else 250f

            var offsetX by remember(sticker.x) { mutableStateOf(initialX) }
            var offsetY by remember(sticker.y) { mutableStateOf(initialY) }

            Box(
                modifier = Modifier
                    .offset(
                        x = (offsetX / (previewSize.width.takeIf { it > 0 } ?: 1)).coerceIn(0f, 0.9f).dp * 280,
                        y = (offsetY / (previewSize.height.takeIf { it > 0 } ?: 1)).coerceIn(0f, 0.9f).dp * 500
                    )
                    .pointerInput(previewSize) {
                        detectDragGestures { change, dragAmount ->
                            change.consume()
                            offsetX += dragAmount.x
                            offsetY += dragAmount.y

                            // Update coordinates in the list
                            if (previewSize.width > 0 && previewSize.height > 0) {
                                val normX = (offsetX / previewSize.width).coerceIn(0f, 1f)
                                val normY = (offsetY / previewSize.height).coerceIn(0f, 1f)
                                val updated = stickers.toMutableList()
                                updated[index] = sticker.copy(x = normX, y = normY)
                                onStickersChange(updated)
                            }
                        }
                    }
                    .size(sizePx)
                    .background(Color(0x33FFFFFF), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(text = getStickerEmoji(sticker.name), fontSize = 24.sp)
            }
        }
    }
}

// Border Overlay Component
@Composable
fun BorderOverlay(borderType: String) {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        when (borderType) {
            "Solid" -> {
                drawRect(
                    color = Color.White.copy(alpha = 0.6f),
                    topLeft = Offset(12.dp.toPx(), 12.dp.toPx()),
                    size = androidx.compose.ui.geometry.Size(w - 24.dp.toPx(), h - 24.dp.toPx()),
                    style = Stroke(width = 2.dp.toPx())
                )
            }
            "Gold Filigree" -> {
                // Thick Gold outer border
                drawRect(
                    color = Color(0xFFD4AF37),
                    topLeft = Offset(10.dp.toPx(), 10.dp.toPx()),
                    size = androidx.compose.ui.geometry.Size(w - 20.dp.toPx(), h - 20.dp.toPx()),
                    style = Stroke(width = 3.dp.toPx())
                )
                // Thin Gold inner line
                drawRect(
                    color = Color(0xFFD4AF37).copy(alpha = 0.6f),
                    topLeft = Offset(14.dp.toPx(), 14.dp.toPx()),
                    size = androidx.compose.ui.geometry.Size(w - 28.dp.toPx(), h - 28.dp.toPx()),
                    style = Stroke(width = 1.dp.toPx())
                )
            }
            "Modern Border" -> {
                drawRect(
                    color = Color(0xFFD4AF37),
                    topLeft = Offset(12.dp.toPx(), 12.dp.toPx()),
                    size = androidx.compose.ui.geometry.Size(w - 24.dp.toPx(), h - 24.dp.toPx()),
                    style = Stroke(
                        width = 1.5.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(15f, 15f), 0f)
                    )
                )
            }
            "Floral Corner" -> {
                // We'll draw nice gold corner brackets
                val cornerSize = 30.dp.toPx()
                val offset = 14.dp.toPx()
                // Top Left
                drawLine(Color(0xFFD4AF37), Offset(offset, offset), Offset(offset + cornerSize, offset), strokeWidth = 2.dp.toPx())
                drawLine(Color(0xFFD4AF37), Offset(offset, offset), Offset(offset, offset + cornerSize), strokeWidth = 2.dp.toPx())
                // Top Right
                drawLine(Color(0xFFD4AF37), Offset(w - offset, offset), Offset(w - offset - cornerSize, offset), strokeWidth = 2.dp.toPx())
                drawLine(Color(0xFFD4AF37), Offset(w - offset, offset), Offset(w - offset, offset + cornerSize), strokeWidth = 2.dp.toPx())
                // Bottom Left
                drawLine(Color(0xFFD4AF37), Offset(offset, h - offset), Offset(offset + cornerSize, h - offset), strokeWidth = 2.dp.toPx())
                drawLine(Color(0xFFD4AF37), Offset(offset, h - offset), Offset(offset, h - offset - cornerSize), strokeWidth = 2.dp.toPx())
                // Bottom Right
                drawLine(Color(0xFFD4AF37), Offset(w - offset, h - offset), Offset(w - offset - cornerSize, h - offset), strokeWidth = 2.dp.toPx())
                drawLine(Color(0xFFD4AF37), Offset(w - offset, h - offset), Offset(w - offset, h - offset - cornerSize), strokeWidth = 2.dp.toPx())
            }
        }
    }
}

// Floating Balloons Animation Overlay
@Composable
fun FloatingBalloonsAnimation() {
    val infiniteTransition = rememberInfiniteTransition(label = "BalloonsAnimation")
    val floatY by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = -1f,
        animationSpec = infiniteRepeatable(
            animation = tween(6000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "BalloonFloatY"
    )

    Canvas(modifier = Modifier.fillMaxSize()) {
        val width = size.width
        val height = size.height
        val pxOffset = floatY * height

        // Draw 3 floating balloons or gold stars
        drawCircle(
            color = Color(0x33FF007F),
            radius = 16.dp.toPx(),
            center = Offset(width * 0.2f, height + pxOffset)
        )
        drawCircle(
            color = Color(0x3300C9FF),
            radius = 20.dp.toPx(),
            center = Offset(width * 0.5f, height + 100 + pxOffset)
        )
        drawCircle(
            color = Color(0x33FFD700),
            radius = 14.dp.toPx(),
            center = Offset(width * 0.8f, height + 200 + pxOffset)
        )
    }
}

// --- TAB CONTROLLERS CONTENT ---

// Tab 0: Info Editor Form with Gemini integration
@Composable
fun InfoEditorTab(
    viewModel: InvitationViewModel,
    invitation: Invitation,
    aiGenerating: Boolean,
    language: String
) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (language == "bn") "📝 নিমন্ত্রণপত্রের মূল বিবরণ" else "📝 Edit Card Details",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            // AI Writer Button
            Button(
                onClick = { viewModel.generateAiInvitationText() },
                enabled = !aiGenerating,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFD4AF37),
                    disabledContainerColor = Color(0x33D4AF37)
                ),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.testTag("ai_generate_button")
            ) {
                if (aiGenerating) {
                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = Color.White)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(getTranslation("ai_generating", language), fontSize = 11.sp, color = Color.White)
                } else {
                    Icon(Icons.Default.AutoAwesome, contentDescription = "AI Assist", tint = Color(0xFF131024), modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(getTranslation("ai_assist", language), fontSize = 11.sp, color = Color(0xFF131024), fontWeight = FontWeight.Bold)
                }
            }
        }

        OutlinedTextField(
            value = invitation.eventName,
            onValueChange = { newValue -> viewModel.updateEditingInvitation { it.copy(eventName = newValue) } },
            label = { Text(if (language == "bn") "অনুষ্ঠানের নাম" else "Event Name") },
            modifier = Modifier.fillMaxWidth().testTag("editor_event_name_input"),
            colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedBorderColor = Color(0xFFD4AF37))
        )

        OutlinedTextField(
            value = invitation.hostName,
            onValueChange = { newValue -> viewModel.updateEditingInvitation { it.copy(hostName = newValue) } },
            label = { Text(if (language == "bn") "আয়োজকের নাম" else "Host Name") },
            modifier = Modifier.fillMaxWidth().testTag("editor_host_name_input"),
            colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedBorderColor = Color(0xFFD4AF37))
        )

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedTextField(
                value = invitation.date,
                onValueChange = { newValue -> viewModel.updateEditingInvitation { it.copy(date = newValue) } },
                label = { Text(if (language == "bn") "তারিখ" else "Date") },
                modifier = Modifier.weight(1f),
                colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedBorderColor = Color(0xFFD4AF37))
            )
            OutlinedTextField(
                value = invitation.time,
                onValueChange = { newValue -> viewModel.updateEditingInvitation { it.copy(time = newValue) } },
                label = { Text(if (language == "bn") "সময়" else "Time") },
                modifier = Modifier.weight(1f),
                colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedBorderColor = Color(0xFFD4AF37))
            )
        }

        OutlinedTextField(
            value = invitation.location,
            onValueChange = { newValue -> viewModel.updateEditingInvitation { it.copy(location = newValue) } },
            label = { Text(if (language == "bn") "স্থান / ভেন্যু" else "Location / Venue") },
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedBorderColor = Color(0xFFD4AF37))
        )

        OutlinedTextField(
            value = invitation.rsvpNumber,
            onValueChange = { newValue -> viewModel.updateEditingInvitation { it.copy(rsvpNumber = newValue) } },
            label = { Text(if (language == "bn") "আরএসভিপি (RSVP) নম্বর" else "RSVP Phone Number") },
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedBorderColor = Color(0xFFD4AF37))
        )

        OutlinedTextField(
            value = invitation.specialMessage,
            onValueChange = { newValue -> viewModel.updateEditingInvitation { it.copy(specialMessage = newValue) } },
            label = { Text(if (language == "bn") "বিশেষ আমন্ত্রণ বার্তা / ছন্দ" else "Special Invitation Message") },
            modifier = Modifier.fillMaxWidth().height(120.dp),
            maxLines = 5,
            colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedBorderColor = Color(0xFFD4AF37))
        )
    }
}

// Tab 1: Design Editor Tab
@Composable
fun DesignEditorTab(
    viewModel: InvitationViewModel,
    invitation: Invitation,
    language: String
) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text(
            text = if (language == "bn") "🎨 ডিজাইন কাস্টমাইজেশন" else "🎨 Card Theme Customizer",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )

        // Text Fonts selector
        Text(text = if (language == "bn") "ফন্ট স্টাইল" else "Typography Font", fontSize = 13.sp, color = Color.White, fontWeight = FontWeight.SemiBold)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf("SansSerif" to "Modern", "Serif" to "Classic", "Monospace" to "Retro", "Cursive" to "Cursive", "Calligraphy" to "Luxury").forEach { (fontKey, label) ->
                Button(
                    onClick = { viewModel.updateEditingInvitation { it.copy(textFont = fontKey) } },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (invitation.textFont == fontKey) Color(0xFFD4AF37) else Color(0x1AFFFFFF)
                    ),
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 2.dp)
                ) {
                    Text(text = label, fontSize = 11.sp, color = if (invitation.textFont == fontKey) Color(0xFF131024) else Color.White)
                }
            }
        }

        // Text Size
        Text(text = "${if (language == "bn") "ফন্ট সাইজ" else "Text Font Size"}: ${invitation.fontSize}sp", fontSize = 13.sp, color = Color.White, fontWeight = FontWeight.SemiBold)
        Slider(
            value = invitation.fontSize.toFloat(),
            onValueChange = { viewModel.updateEditingInvitation { card -> card.copy(fontSize = it.toInt()) } },
            valueRange = 14f..32f,
            colors = SliderDefaults.colors(thumbColor = Color(0xFFD4AF37), activeTrackColor = Color(0xFFD4AF37))
        )

        // Text color picker (preset selection)
        Text(text = if (language == "bn") "লেখার রং" else "Font Color Accent", fontSize = 13.sp, color = Color.White, fontWeight = FontWeight.SemiBold)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            listOf("#FFFFFF", "#FFD700", "#FF4D6D", "#00F5D4", "#FFFF00").forEach { hex ->
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(Color(android.graphics.Color.parseColor(hex)))
                        .border(
                            width = if (invitation.textColor == hex) 3.dp else 0.dp,
                            color = Color.White,
                            shape = CircleShape
                        )
                        .clickable { viewModel.updateEditingInvitation { it.copy(textColor = hex) } }
                )
            }
        }

        // Background presets (solid vs gradients)
        Text(text = if (language == "bn") "ব্যাকগ্রাউন্ড থিম" else "Background Palette", fontSize = 13.sp, color = Color.White, fontWeight = FontWeight.SemiBold)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(
                "#1A1A1A" to "", // Solid Dark
                "#2E0814" to "#80052D,#2E0814", // Luxury Royal Maroon
                "#002B1D" to "#004B23,#001A0F", // Emerald Islamic
                "#0D1B2A" to "#FF007F,#7F00FF", // Neon Festive
                "#FAF4EC" to "#FFFDF9,#FAF4EC"  // Floral White
            ).forEach { (solidHex, gradHex) ->
                val backgroundRepr = if (gradHex.isNotEmpty()) {
                    val split = gradHex.split(",")
                    Brush.verticalGradient(listOf(Color(android.graphics.Color.parseColor(split[0])), Color(android.graphics.Color.parseColor(split[1]))))
                } else {
                    Brush.verticalGradient(listOf(Color(android.graphics.Color.parseColor(solidHex)), Color(android.graphics.Color.parseColor(solidHex))))
                }

                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(backgroundRepr)
                        .border(
                            width = if (invitation.backgroundColor == solidHex && invitation.backgroundGradient == gradHex) 3.dp else 0.dp,
                            color = Color(0xFFD4AF37),
                            shape = RoundedCornerShape(8.dp)
                        )
                        .clickable {
                            viewModel.updateEditingInvitation { it.copy(backgroundColor = solidHex, backgroundGradient = gradHex) }
                        }
                )
            }
        }

        // Border Design Overlays selection
        Text(text = if (language == "bn") "বর্ডার বা সীমানা ডিজাইন" else "Border Design Overlays", fontSize = 13.sp, color = Color.White, fontWeight = FontWeight.SemiBold)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("None" to "None", "Solid" to "Solid", "Gold Filigree" to "Royal Gold", "Modern Border" to "Dotted", "Floral Corner" to "Corners").forEach { (borderId, label) ->
                Button(
                    onClick = { viewModel.updateEditingInvitation { it.copy(borderType = borderId) } },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (invitation.borderType == borderId) Color(0xFFD4AF37) else Color(0x1AFFFFFF)
                    ),
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 2.dp)
                ) {
                    Text(text = label, fontSize = 11.sp, color = if (invitation.borderType == borderId) Color(0xFF131024) else Color.White, maxLines = 1)
                }
            }
        }
    }
}

// Tab 2: Stickers & Decor tab
@Composable
fun DecorEditorTab(
    language: String,
    activeStickers: List<StickerInstance>,
    onAddSticker: (String) -> Unit,
    onClearAll: () -> Unit,
    onRemoveSticker: (Int) -> Unit
) {
    val presetStickers = listOf(
        "balloon" to "🎈", "flower" to "🌸", "wedding_ring" to "💍",
        "gift" to "🎁", "sparkles" to "✨", "cake" to "🎂",
        "crescent" to "🌙", "heart" to "❤️", "candle" to "🕯️"
    )

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (language == "bn") "🌸 ডেকোরেশন স্টিকার যোগ করুন" else "🌸 Add Vector Stickers",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            if (activeStickers.isNotEmpty()) {
                TextButton(onClick = onClearAll) {
                    Text(if (language == "bn") "সব মুছুন" else "Clear All", color = Color.Red, fontSize = 12.sp)
                }
            }
        }

        // Available Stickers to Add Grid
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            presetStickers.take(5).forEach { (id, emoji) ->
                Box(
                    modifier = Modifier
                        .size(50.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0x1AFFFFFF))
                        .clickable { onAddSticker(id) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = emoji, fontSize = 28.sp)
                }
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            presetStickers.drop(5).forEach { (id, emoji) ->
                Box(
                    modifier = Modifier
                        .size(50.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0x1AFFFFFF))
                        .clickable { onAddSticker(id) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = emoji, fontSize = 28.sp)
                }
            }
        }

        // List of Active/Added stickers to delete or coordinate
        if (activeStickers.isNotEmpty()) {
            Text(text = if (language == "bn") "যুক্ত করা সজ্জা সমূহ (রিমুভ করতে ক্লিক করুন):" else "Added Elements (Click to remove):", fontSize = 13.sp, color = Color.White, fontWeight = FontWeight.SemiBold)
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                activeStickers.forEachIndexed { index, sticker ->
                    SuggestionChip(
                        onClick = { onRemoveSticker(index) },
                        label = { Text("${getStickerEmoji(sticker.name)} x:${"%.1f".format(sticker.x)} y:${"%.1f".format(sticker.y)}") },
                        colors = SuggestionChipDefaults.suggestionChipColors(
                            labelColor = Color.White,
                            containerColor = Color(0xFF1E1A3C)
                        )
                    )
                }
            }
        }
    }
}

// Tab 3: QR and Music Tab
@Composable
fun QrMusicEditorTab(
    viewModel: InvitationViewModel,
    invitation: Invitation,
    language: String
) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text(
            text = "🔗 " + getTranslation("qr_code", language) + " & " + getTranslation("bg_music", language),
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )

        // QR Code config
        Text(text = if (language == "bn") "কিউআর কোড উইজেট" else "QR Code Widget", fontSize = 13.sp, color = Color.White, fontWeight = FontWeight.SemiBold)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("None" to "None", "Location" to "Maps Location", "RSVP" to "RSVP Form", "Website" to "Website URL").forEach { (qrId, label) ->
                Button(
                    onClick = { viewModel.updateEditingInvitation { it.copy(qrCodeType = qrId) } },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (invitation.qrCodeType == qrId) Color(0xFFD4AF37) else Color(0x1AFFFFFF)
                    ),
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 2.dp)
                ) {
                    Text(text = label, fontSize = 11.sp, color = if (invitation.qrCodeType == qrId) Color(0xFF131024) else Color.White, maxLines = 1)
                }
            }
        }

        if (invitation.qrCodeType != "None") {
            OutlinedTextField(
                value = invitation.qrCodeData,
                onValueChange = { newValue -> viewModel.updateEditingInvitation { it.copy(qrCodeData = newValue) } },
                label = { Text(if (invitation.qrCodeType == "Location") "Google Maps Link" else "Link or text for QR Code") },
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedBorderColor = Color(0xFFD4AF37))
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Background Music selector
        Text(text = getTranslation("bg_music", language), fontSize = 13.sp, color = Color.White, fontWeight = FontWeight.SemiBold)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf("None" to "None", "Wedding March" to "Wedding", "Happy Birthday" to "Birthday", "Festive Beats" to "Beats", "Soft Piano" to "Piano").forEach { (musicId, label) ->
                Button(
                    onClick = { viewModel.updateEditingInvitation { it.copy(bgMusicTrack = musicId) } },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (invitation.bgMusicTrack == musicId) Color(0xFFD4AF37) else Color(0x1AFFFFFF)
                    ),
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 2.dp)
                ) {
                    Text(text = label, fontSize = 11.sp, color = if (invitation.bgMusicTrack == musicId) Color(0xFF131024) else Color.White, maxLines = 1)
                }
            }
        }
    }
}

// Tab 4: Advanced config (Language & Countdown, own image frame)
@Composable
fun AdvancedEditorTab(
    viewModel: InvitationViewModel,
    invitation: Invitation,
    language: String
) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text(
            text = "⏳ " + getTranslation("countdown", language) + " & " + if (language == "bn") "অ্যানিমেশন" else "Animations",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )

        // Animated Toggle
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = getTranslation("animated", language), fontSize = 14.sp, color = Color.White, fontWeight = FontWeight.SemiBold)
                Text(text = if (language == "bn") "কার্ড প্রিভিউতে চমৎকার পার্টিকেল ও ফ্লোটিং অ্যানিমেশন চালু করুন" else "Enable soft particle & floating effects in the background", fontSize = 11.sp, color = Color(0xFFB3B3C6))
            }
            Switch(
                checked = invitation.animated,
                onCheckedChange = { newValue -> viewModel.updateEditingInvitation { it.copy(animated = newValue) } },
                colors = SwitchDefaults.colors(checkedThumbColor = Color(0xFFD4AF37), checkedTrackColor = Color(0x66D4AF37))
            )
        }

        Divider(color = Color(0x1AFFFFFF), modifier = Modifier.padding(vertical = 8.dp))

        // Language config
        Text(text = if (language == "bn") "নিমন্ত্রণপত্রের লেখার ভাষা" else "Invitation Written Language", fontSize = 14.sp, color = Color.White, fontWeight = FontWeight.SemiBold)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            listOf("bn" to "বাংলা", "en" to "English", "ar" to "العربية").forEach { (code, label) ->
                Button(
                    onClick = { viewModel.updateEditingInvitation { it.copy(language = code) } },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (invitation.language == code) Color(0xFFD4AF37) else Color(0x1AFFFFFF)
                    ),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(text = label, color = if (invitation.language == code) Color(0xFF131024) else Color.White)
                }
            }
        }

        Divider(color = Color(0x1AFFFFFF), modifier = Modifier.padding(vertical = 8.dp))

        // Countdown Target
        Text(text = if (language == "bn") "অনুষ্ঠানের কাউন্টডাউন শেষ সময়" else "Countdown Target Time", fontSize = 14.sp, color = Color.White, fontWeight = FontWeight.SemiBold)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(
                "1 Day" to (24 * 60 * 60 * 1000L),
                "3 Days" to (3 * 24 * 60 * 60 * 1000L),
                "1 Week" to (7 * 24 * 60 * 60 * 1000L),
                "2 Weeks" to (14 * 24 * 60 * 60 * 1000L)
            ).forEach { (label, duration) ->
                val targetMillis = System.currentTimeMillis() + duration
                Button(
                    onClick = { viewModel.updateEditingInvitation { it.copy(countdownTarget = targetMillis) } },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (invitation.countdownTarget > 0 && Math.abs(invitation.countdownTarget - targetMillis) < 60000) Color(0xFFD4AF37) else Color(0x1AFFFFFF)
                    ),
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 2.dp)
                ) {
                    Text(text = label, fontSize = 11.sp, color = if (invitation.countdownTarget > 0 && Math.abs(invitation.countdownTarget - targetMillis) < 60000) Color(0xFF131024) else Color.White)
                }
            }
        }
    }
}

// Helper to map category to emojis
fun getEventEmoji(eventType: String): String {
    return when (eventType) {
        "Wedding" -> "💍"
        "Birthday" -> "🎂"
        "Eid" -> "🕌"
        "Ramadan Iftar" -> "🌙"
        "Baby Shower" -> "👶"
        "Aqiqah" -> "🍼"
        "Graduation" -> "🎓"
        "Business Event" -> "🏢"
        "House Warming" -> "🏠"
        "Anniversary" -> "🎉"
        "School Function" -> "📚"
        "Christmas" -> "🎄"
        "New Year" -> "🎊"
        else -> "✨"
    }
}

// Helper to map sticker id to emojis
fun getStickerEmoji(stickerName: String): String {
    return when (stickerName) {
        "balloon" -> "🎈"
        "flower" -> "🌸"
        "wedding_ring" -> "💍"
        "gift" -> "🎁"
        "sparkles" -> "✨"
        "cake" -> "🎂"
        "crescent" -> "🌙"
        "heart" -> "❤️"
        "candle" -> "🕯️"
        else -> "🌸"
    }
}

// Sticker serializer helpers
fun parseStickers(json: String): List<StickerInstance> {
    val list = mutableListOf<StickerInstance>()
    if (json.isEmpty() || json == "[]") return list
    try {
        val array = JSONArray(json)
        for (i in 0 until array.length()) {
            val obj = array.getJSONObject(i)
            list.add(StickerInstance(
                obj.getString("name"),
                obj.getDouble("x").toFloat(),
                obj.getDouble("y").toFloat(),
                obj.getDouble("scale").toFloat()
            ))
        }
    } catch (e: Exception) {}
    return list
}

fun serializeStickers(list: List<StickerInstance>): String {
    val array = JSONArray()
    for (item in list) {
        val obj = JSONObject().apply {
            put("name", item.name)
            put("x", item.x)
            put("y", item.y)
            put("scale", item.scale)
        }
        array.put(obj)
    }
    return array.toString()
}

// Custom simple FlowRow mapping for backwards compatibility on compile systems
@Composable
fun FlowRow(
    modifier: Modifier = Modifier,
    horizontalArrangement: Arrangement.Horizontal = Arrangement.Start,
    verticalArrangement: Arrangement.Vertical = Arrangement.Top,
    content: @Composable () -> Unit
) {
    // Basic wrapper to layout chips in rows cleanly
    Box(modifier = modifier) {
        Row(
            horizontalArrangement = horizontalArrangement,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            content()
        }
    }
}
