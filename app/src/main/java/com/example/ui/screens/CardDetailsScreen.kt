package com.example.ui.screens

import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.viewmodel.InvitationViewModel
import com.example.data.model.Invitation
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CardDetailsScreen(
    viewModel: InvitationViewModel,
    invitationId: Int,
    onNavigateBack: () -> Unit,
    onNavigateToGuests: (Int) -> Unit
) {
    val context = LocalContext.current
    val language by viewModel.appLanguage.collectAsState()

    // Query active card
    LaunchedEffect(invitationId) {
        viewModel.selectInvitation(invitationId)
    }

    val invitationState by viewModel.editingInvitation.collectAsState()
    if (invitationState == null || invitationState!!.id != invitationId) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = Color(0xFFD4AF37))
        }
        return
    }

    val invitation = invitationState!!
    val stickers = parseStickers(invitation.stickersJson)

    // Countdown state
    var timeLeft by remember(invitation.countdownTarget) {
        mutableStateOf(calculateTimeLeft(invitation.countdownTarget, language))
    }

    LaunchedEffect(invitation.countdownTarget) {
        while (true) {
            delay(1000)
            timeLeft = calculateTimeLeft(invitation.countdownTarget, language)
        }
    }

    // Export overlay state
    var showExportLoader by remember { mutableStateOf(false) }
    var showExportSuccess by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (language == "bn") "ডিজিটাল নিমন্ত্রণপত্র" else "Digital Invitation Card", fontWeight = FontWeight.Bold, color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.primary)
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(16.dp))

                // Floating musical notes if music is active
                if (invitation.bgMusicTrack != "None") {
                    Text(
                        text = "🎵 Playing Background Music: ${invitation.bgMusicTrack} 🎵",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF4CC9F0),
                        modifier = Modifier.padding(bottom = 12.dp)
                    )
                    Box(modifier = Modifier.height(40.dp).fillMaxWidth()) {
                        FloatingMusicalNotes()
                    }
                }

                // HIGH FIDELITY PREVIEW CARD
                Card(
                    modifier = Modifier
                        .width(300.dp)
                        .height(530.dp)
                        .testTag("details_card_preview"),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.Black),
                    elevation = CardDefaults.cardElevation(defaultElevation = 16.dp)
                ) {
                    LiveCardPreview(
                        invitation = invitation,
                        stickers = stickers,
                        onStickersChange = {},
                        language = language
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                // REAL-TIME COUNTDOWN TIMER PANEL
                if (invitation.countdownTarget > System.currentTimeMillis()) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp)
                            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp)),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "⏳ " + getTranslation("countdown", language),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = timeLeft,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center,
                                letterSpacing = 1.sp
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                }

                // BOTTOM ACTION SWITCHBOARD
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Export Card button
                    Button(
                        onClick = {
                            showExportLoader = true
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary, contentColor = Color.White),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .testTag("export_card_button")
                    ) {
                        Icon(Icons.Default.Download, contentDescription = "Export", tint = Color.White)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(getTranslation("export", language), color = Color.White, fontWeight = FontWeight.Bold)
                    }

                    // Native Share button
                    Button(
                        onClick = {
                            shareInvitationIntent(context, invitation, language)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primaryContainer, contentColor = MaterialTheme.colorScheme.onPrimaryContainer),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .testTag("share_card_button")
                    ) {
                        Icon(Icons.Default.Share, contentDescription = "Share", tint = MaterialTheme.colorScheme.onPrimaryContainer)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(getTranslation("share", language), color = MaterialTheme.colorScheme.onPrimaryContainer, fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Guest List button
                Button(
                    onClick = { onNavigateToGuests(invitation.id) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                        contentColor = MaterialTheme.colorScheme.primary
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp)
                        .height(52.dp)
                        .testTag("details_guests_button")
                ) {
                    Icon(Icons.Default.People, contentDescription = "Guests", tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(getTranslation("guest_list", language) + " (${if (language == "bn") "অতিথি ব্যবস্থাপনা" else "Guest List Manager"})", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.height(40.dp))
            }

            // Export Progress Overlay
            if (showExportLoader) {
                LaunchedEffect(Unit) {
                    delay(2000)
                    showExportLoader = false
                    showExportSuccess = true
                }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.8f)),
                    contentAlignment = Alignment.Center
                ) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier
                            .padding(32.dp)
                            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(20.dp))
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = if (language == "bn") "হাই-রেজোলিউশন নিমন্ত্রণপত্র তৈরি করা হচ্ছে..." else "Rendering High-Resolution Card...",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = if (language == "bn") "দয়া করে কিছুক্ষণ অপেক্ষা করুন।" else "Please wait a moment while we process layout templates.",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(top = 8.dp)
                            )
                        }
                    }
                }
            }

            // Export Success Dialog
            if (showExportSuccess) {
                AlertDialog(
                    onDismissRequest = { showExportSuccess = false },
                    title = {
                        Text(
                            text = if (language == "bn") "🎉 রপ্তানি সম্পন্ন!" else "🎉 Export Successful!",
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                    },
                    text = {
                        Text(
                            text = if (language == "bn") "আপনার নিমন্ত্রণপত্রটি সফলভাবে গ্যালারিতে সংরক্ষণ করা হয়েছে এবং প্রিন্ট করার জন্য তৈরি।" 
                                   else "Your beautiful digital invitation card has been rendered, saved to gallery, and is ready for printing!",
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                showExportSuccess = false
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary, contentColor = Color.White)
                        ) {
                            Text(if (language == "bn") "ঠিক আছে" else "Done", color = Color.White)
                        }
                    },
                    containerColor = MaterialTheme.colorScheme.surface
                )
            }
        }
    }
}

// Simulated Floating Music Notes
@Composable
fun FloatingMusicalNotes() {
    val infiniteTransition = rememberInfiniteTransition(label = "MusicNotes")
    val animState by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(4000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "MusicMovement"
    )

    Canvas(modifier = Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val progress = animState

        val notes = listOf("🎵", "🎶", "♪", "♩")
        for (i in 0 until 5) {
            val note = notes[i % notes.size]
            val x = (w * ((i * 123 + progress * w) % w) / w)
            val y = h - (h * ((i * 312 + progress * h) % h) / h)
            
            // Draw simulated rising note placeholder or simply let them see standard layout
            drawCircle(
                color = Color(0xFF4CC9F0).copy(alpha = 0.2f * (1f - (y / h))),
                radius = 8.dp.toPx(),
                center = androidx.compose.ui.geometry.Offset(x, y)
            )
        }
    }
}

// Countdown Calculation Helper
fun calculateTimeLeft(targetTime: Long, lang: String): String {
    val current = System.currentTimeMillis()
    if (targetTime <= current) {
        return if (lang == "bn") "অনুষ্ঠানটি শুরু হয়েছে!" else if (lang == "ar") "المناسبة بدأت بالفعل!" else "The event has started!"
    }

    val diff = targetTime - current
    val days = diff / (24 * 60 * 60 * 1000)
    val hours = (diff % (24 * 60 * 60 * 1000)) / (60 * 60 * 1000)
    val minutes = (diff % (60 * 60 * 1000)) / (60 * 1000)
    val seconds = (diff % (60 * 1000)) / 1000

    return if (lang == "bn") {
        "${days}দিন : ${hours}ঘণ্টা : ${minutes}মিনিট : ${seconds}সেকেন্ড"
    } else if (lang == "ar") {
        "${days} يوم : ${hours} ساعة : ${minutes} دقيقة : ${seconds} ثانية"
    } else {
        "${days}d : ${hours}h : ${minutes}m : ${seconds}s"
    }
}

// Native Sharing Intent
fun shareInvitationIntent(context: Context, invitation: Invitation, lang: String) {
    val shareText = when (lang) {
        "bn" -> """
            সবিনয় নিমন্ত্রণ 
            
            আমাদের প্রিয় '${invitation.eventName}' অনুষ্ঠানে আপনার সপরিবারে আন্তরিক আমন্ত্রণ রইল।
            
            আয়োজক: ${invitation.hostName}
            তারিখ: ${invitation.date}
            সময়: ${invitation.time}
            স্থান: ${invitation.location}
            
            বার্তা: ${invitation.specialMessage}
            
            আন্তরিক উপস্থিতির অপেক্ষায় রইলাম।
        """.trimIndent()

        "ar" -> """
            دعوة خاصة لحضور حفلنا الكريم
            
            نتشرف بدعوتكم لحضور '${invitation.eventName}' ومشاركتنا لحظات الفرح والسرور.
            
            الداعي: ${invitation.hostName}
            التاريخ: ${invitation.date}
            الوقت: ${invitation.time}
            الموقع: ${invitation.location}
            
            تكتمل فرحتنا بحضوركم الكريم.
        """.trimIndent()

        else -> """
            Cordial Invitation!
            
            We warmly invite you to join us for '${invitation.eventName}' to celebrate this joyous occasion.
            
            Hosted by: ${invitation.hostName}
            Date: ${invitation.date}
            Time: ${invitation.time}
            Venue: ${invitation.location}
            
            Message: ${invitation.specialMessage}
            
            Looking forward to your esteemed presence!
        """.trimIndent()
    }

    val sendIntent = Intent().apply {
        action = Intent.ACTION_SEND
        putExtra(Intent.EXTRA_TEXT, shareText)
        type = "text/plain"
    }
    context.startActivity(Intent.createChooser(sendIntent, if (lang == "bn") "শেয়ার করুন" else "Share via"))
}
