package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.inset
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.viewmodel.InvitationViewModel
import kotlinx.coroutines.delay

@Composable
fun SplashWelcomeScreen(
    viewModel: InvitationViewModel,
    onNavigateToHome: () -> Unit
) {
    val context = LocalContext.current
    val language by viewModel.appLanguage.collectAsState()
    
    var showSplash by remember { mutableStateOf(true) }
    var showProfileSetup by remember { mutableStateOf(false) }

    // Splash Timer
    LaunchedEffect(Unit) {
        delay(2500)
        showSplash = false
    }

    // Dynamic Localization
    val title = getTranslation("app_title", language)
    val welcomeMsg = getTranslation("welcome_msg", language)
    val getStarted = getTranslation("get_started", language)
    val setupTitle = getTranslation("setup_profile", language)
    val nameLabel = getTranslation("name", language)
    val phoneLabel = getTranslation("phone", language)
    val emailLabel = getTranslation("email", language)
    val addressLabel = getTranslation("address", language)
    val saveBtn = getTranslation("save", language)
    val skipBtn = getTranslation("skip", language)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFFFEF7FF), Color(0xFFF3EDF7), Color(0xFFEADDFF))
                )
            )
    ) {
        // Sparkle background effect
        SparklingBackground()

        if (showSplash) {
            // Splash Animation
            SplashAnimationContent(title)
        } else if (!showProfileSetup) {
            // Welcome screen
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .systemBarsPadding()
                    .padding(24.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(40.dp))
                
                // Welcome Hero illustration with golden corner trims
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(240.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(Color(0x1A6750A4))
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_welcome_hero),
                        contentDescription = "Welcome Hero Banner",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                }

                Spacer(modifier = Modifier.height(48.dp))

                Text(
                    text = title,
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF6750A4), // Deep Purple
                    textAlign = TextAlign.Center,
                    letterSpacing = 1.sp
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = welcomeMsg,
                    fontSize = 18.sp,
                    color = Color(0xFF49454F),
                    textAlign = TextAlign.Center,
                    lineHeight = 26.sp,
                    modifier = Modifier.padding(horizontal = 12.dp)
                )

                Spacer(modifier = Modifier.weight(1f))
                Spacer(modifier = Modifier.height(32.dp))

                Button(
                    onClick = { showProfileSetup = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .testTag("get_started_button"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF6750A4),
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text(
                        text = getStarted,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(20.dp))
            }
        } else {
            // Optional Profile Setup Wizard
            var name by remember { mutableStateOf("") }
            var phone by remember { mutableStateOf("") }
            var email by remember { mutableStateOf("") }
            var address by remember { mutableStateOf("") }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .systemBarsPadding()
                    .padding(24.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(20.dp))
                
                Text(
                    text = setupTitle,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF6750A4),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = if (language == "bn") "আপনার নিমন্ত্রণপত্রগুলোতে স্বয়ংক্রিয়ভাবে আয়োজক হিসেবে এই তথ্যগুলো যুক্ত হবে।" 
                           else if (language == "ar") "سيتم تعبئة تفاصيل الداعي تلقائياً في دعواتك القادمة."
                           else "These details will automatically populate host fields in your future cards.",
                    fontSize = 14.sp,
                    color = Color(0xFF49454F),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )

                Spacer(modifier = Modifier.height(32.dp))

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(nameLabel) },
                    leadingIcon = { Icon(Icons.Default.Person, contentDescription = "Name", tint = Color(0xFF6750A4)) },
                    modifier = Modifier.fillMaxWidth().testTag("profile_name_input"),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color(0xFF1D1B20),
                        unfocusedTextColor = Color(0xFF1D1B20),
                        focusedBorderColor = Color(0xFF6750A4),
                        unfocusedBorderColor = Color(0xFFCAC4D0),
                        focusedLabelColor = Color(0xFF6750A4),
                        unfocusedLabelColor = Color(0xFF49454F)
                    )
                )

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text(phoneLabel) },
                    leadingIcon = { Icon(Icons.Default.Phone, contentDescription = "Phone", tint = Color(0xFF6750A4)) },
                    modifier = Modifier.fillMaxWidth().testTag("profile_phone_input"),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color(0xFF1D1B20),
                        unfocusedTextColor = Color(0xFF1D1B20),
                        focusedBorderColor = Color(0xFF6750A4),
                        unfocusedBorderColor = Color(0xFFCAC4D0),
                        focusedLabelColor = Color(0xFF6750A4),
                        unfocusedLabelColor = Color(0xFF49454F)
                    )
                )

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text(emailLabel) },
                    leadingIcon = { Icon(Icons.Default.Email, contentDescription = "Email", tint = Color(0xFF6750A4)) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color(0xFF1D1B20),
                        unfocusedTextColor = Color(0xFF1D1B20),
                        focusedBorderColor = Color(0xFF6750A4),
                        unfocusedBorderColor = Color(0xFFCAC4D0),
                        focusedLabelColor = Color(0xFF6750A4),
                        unfocusedLabelColor = Color(0xFF49454F)
                    )
                )

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = address,
                    onValueChange = { address = it },
                    label = { Text(addressLabel) },
                    leadingIcon = { Icon(Icons.Default.Home, contentDescription = "Address", tint = Color(0xFF6750A4)) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color(0xFF1D1B20),
                        unfocusedTextColor = Color(0xFF1D1B20),
                        focusedBorderColor = Color(0xFF6750A4),
                        unfocusedBorderColor = Color(0xFFCAC4D0),
                        focusedLabelColor = Color(0xFF6750A4),
                        unfocusedLabelColor = Color(0xFF49454F)
                    )
                )

                Spacer(modifier = Modifier.weight(1f))
                Spacer(modifier = Modifier.height(32.dp))

                Button(
                    onClick = {
                        viewModel.saveUserProfile(name, phone, email, address, "")
                        onNavigateToHome()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .testTag("save_profile_button"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF6750A4),
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text(
                        text = saveBtn,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                TextButton(
                    onClick = {
                        viewModel.completeOnboarding()
                        onNavigateToHome()
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = skipBtn,
                        fontSize = 16.sp,
                        color = Color(0xFF6750A4)
                    )
                }
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }
}

@Composable
fun SplashAnimationContent(title: String) {
    val infiniteTransition = rememberInfiniteTransition(label = "SplashScale")
    val scale by infiniteTransition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = LinearOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "LogoScale"
    )

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Styled envelope logo representing app custom theme
        Box(
            modifier = Modifier
                .size(140.dp)
                .scale(scale)
                .clip(RoundedCornerShape(32.dp))
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color(0xFF381E72), Color(0xFF6750A4))
                    )
                )
                .padding(4.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(28.dp))
                    .background(Color(0xFFEADDFF)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.MailOutline,
                    contentDescription = "App Logo Envelope",
                    tint = Color(0xFF381E72),
                    modifier = Modifier.size(72.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        Text(
            text = title,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF6750A4),
            letterSpacing = 2.sp,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Infinity invitation Card Maker",
            fontSize = 14.sp,
            color = Color(0xFF49454F).copy(alpha = 0.7f),
            textAlign = TextAlign.Center,
            letterSpacing = 1.sp
        )
    }
}

@Composable
fun SparklingBackground() {
    val infiniteTransition = rememberInfiniteTransition(label = "Sparkles")
    val animState = infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(8000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "MovingSparkles"
    )

    Canvas(modifier = Modifier.fillMaxSize()) {
        val width = size.width
        val height = size.height
        val progress = animState.value

        // Draw 30 light golden sparkling bubbles floating gently
        for (i in 0..25) {
            val randomX = (width * ((i * 17 + progress * width) % width) / width)
            val randomY = (height * ((i * 31 + progress * -height / 2) % height) / height)
            val sizeRadius = (6 + (i % 8)) * (0.5f + 0.5f * kotlin.math.sin((progress * 2 * 3.14159f) + i.toFloat()))
            
            drawCircle(
                color = Color(0xFF6750A4).copy(alpha = 0.12f * (0.2f + 0.8f * kotlin.math.sin((progress * 3.14159f) + i.toFloat()))),
                radius = sizeRadius.dp.toPx(),
                center = androidx.compose.ui.geometry.Offset(randomX, randomY)
            )
        }
    }
}

// Translations helper used throughout screens
fun getTranslation(key: String, lang: String): String {
    return when (lang) {
        "bn" -> when (key) {
            "app_title" -> "ইনফিনিটি নিমন্ত্রণপত্র"
            "welcome_msg" -> "আপনার বিশেষ দিনের জন্য সুন্দর নিমন্ত্রণপত্র তৈরি করুন মাত্র কয়েক মিনিটে।"
            "get_started" -> "শুরু করুন"
            "setup_profile" -> "প্রোফাইল সেটআপ"
            "name" -> "নাম"
            "phone" -> "ফোন নম্বর"
            "email" -> "ইমেইল"
            "address" -> "ঠিকানা"
            "save" -> "সংরক্ষণ করুন"
            "skip" -> "এড়িয়ে যান"
            "create_invitation" -> "নিমন্ত্রণপত্র তৈরি"
            "my_invitations" -> "আমার নিমন্ত্রণসমূহ"
            "templates" -> "ডিজাইন টেমপ্লেট"
            "premium_designs" -> "প্রিমিয়াম ডিজাইন"
            "favorites" -> "প্রিয় তালিকা"
            "settings" -> "সেটিংস"
            "select_category" -> "অনুষ্ঠানের ধরন নির্বাচন করুন"
            "ai_assist" -> "স্মার্ট মেসেজ রাইটার"
            "ai_generating" -> "তৈরি হচ্ছে..."
            "live_preview" -> "লাইভ প্রিভিউ"
            "edit" -> "সম্পাদনা"
            "duplicate" -> "অনুলিপি"
            "rename" -> "নাম পরিবর্তন"
            "delete" -> "মুছে ফেলুন"
            "share" -> "শেয়ার করুন"
            "export" -> "রপ্তানি করুন"
            "guest_list" -> "অতিথি তালিকা"
            "countdown" -> "কাউন্টডাউন"
            "smart_theme" -> "স্মার্ট থিম"
            "bg_music" -> "ব্যাকগ্রাউন্ড মিউজিক"
            "animated" -> "অ্যানিমেটেড কার্ড"
            "stickers" -> "স্টিকার ও সজ্জা"
            "qr_code" -> "কিউআর কোড"
            "language" -> "অ্যাপের ভাষা"
            "theme" -> "থিম"
            "dark_mode" -> "ডার্ক থিম"
            "light_mode" -> "লাইট থিম"
            "system_mode" -> "সিস্টেম থিম"
            "all" -> "সব অতিথি"
            "attending" -> "আসবে"
            "declined" -> "আসবে না"
            "tentative" -> "হতে পারে"
            "add_guest" -> "অতিথি যোগ করুন"
            "guest_name" -> "অতিথির নাম"
            "premium_features" -> "প্রিমিয়াম ফিচারসমূহ"
            "premium_locked" -> "প্রিমিয়াম সংস্করণ আনলক করুন"
            "premium_desc" -> "২০০০+ প্রিমিয়াম টেমপ্লেট, এক্সক্লুসিভ ফন্ট, ওয়াটারমার্ক ছাড়া রপ্তানি এবং ক্লাউড ব্যাকআপ আনলক করুন!"
            "unlock_now" -> "এখনই আনলক করুন"
            else -> key
        }
        "ar" -> when (key) {
            "app_title" -> "إنفينيتي لدعوات الزفاف"
            "welcome_msg" -> "صمم بطاقات دعوة رقمية مذهلة لكافة المناسبات الخاصة بك في دقائق معدودة."
            "get_started" -> "ابدأ الآن"
            "setup_profile" -> "إعداد الملف الشخصي"
            "name" -> "الاسم الكامل"
            "phone" -> "رقم الهاتف"
            "email" -> "البريد الإلكتروني"
            "address" -> "العنوان الفعلي"
            "save" -> "حفظ التفاصيل"
            "skip" -> "تخطي الخطوة"
            "create_invitation" -> "إنشاء بطاقة دعوة"
            "my_invitations" -> "قائمة دعواتي"
            "templates" -> "قوالب التصميم"
            "premium_designs" -> "تصاميم بريميوم"
            "favorites" -> "المفضلة"
            "settings" -> "الإعدادات العامة"
            "select_category" -> "اختر نوع المناسبة الخاصة"
            "ai_assist" -> "الكتابة التلقائية"
            "ai_generating" -> "جاري صياغة النص..."
            "live_preview" -> "المعاينة الحية"
            "edit" -> "تعديل الدعوة"
            "duplicate" -> "مضاعفة الدعوة"
            "rename" -> "إعادة التسمية"
            "delete" -> "حذف"
            "share" -> "مشاركة سريعة"
            "export" -> "تصدير وحفظ"
            "guest_list" -> "قائمة المدعوين"
            "countdown" -> "العد التنازلي"
            "smart_theme" -> "السمة الذكية"
            "bg_music" -> "الموسيقى الخلفية"
            "animated" -> "تأثيرات متحركة"
            "stickers" -> "الملصقات والزينة"
            "qr_code" -> "رمز الـ QR"
            "language" -> "لغة التطبيق"
            "theme" -> "مظهر التطبيق"
            "dark_mode" -> "الوضع الداكن"
            "light_mode" -> "الوضع الفاتح"
            "system_mode" -> "تلقائي حسب النظام"
            "all" -> "جميع الضيوف"
            "attending" -> "سأحضر"
            "declined" -> "أعتذر عن الحضور"
            "tentative" -> "غير مؤكد"
            "add_guest" -> "إضافة ضيف جديد"
            "guest_name" -> "اسم الضيف الكريم"
            "premium_features" -> "الميزات الاحترافية الفاخرة"
            "premium_locked" -> "ترقية إلى النسخة الفاخرة"
            "premium_desc" -> "احصل على أكثر من ٢٠٠٠ قالب فاخر، وتصدير فوري بدون علامة مائية، ونسخ سحابي آمن!"
            "unlock_now" -> "الترقية الفورية"
            else -> key
        }
        else -> when (key) {
            "app_title" -> "Infinity Invitation"
            "welcome_msg" -> "Create beautiful digital invitation cards for your special days in minutes."
            "get_started" -> "Get Started"
            "setup_profile" -> "Profile Setup"
            "name" -> "Full Name"
            "phone" -> "Phone Number"
            "email" -> "Email Address"
            "address" -> "Address"
            "save" -> "Save Details"
            "skip" -> "Skip Setup"
            "create_invitation" -> "Create Invitation"
            "my_invitations" -> "My Invitations"
            "templates" -> "Design Templates"
            "premium_designs" -> "Premium Designs"
            "favorites" -> "Favorites"
            "settings" -> "Settings"
            "select_category" -> "Select Category"
            "ai_assist" -> "Auto Writer"
            "ai_generating" -> "Writing..."
            "live_preview" -> "Live Preview"
            "edit" -> "Edit"
            "duplicate" -> "Duplicate"
            "rename" -> "Rename"
            "delete" -> "Delete"
            "share" -> "Share"
            "export" -> "Export"
            "guest_list" -> "Guests"
            "countdown" -> "Countdown"
            "smart_theme" -> "Smart Theme"
            "bg_music" -> "Background Music"
            "animated" -> "Animated Effects"
            "stickers" -> "Stickers & Decor"
            "qr_code" -> "QR Code"
            "language" -> "App Language"
            "theme" -> "App Theme"
            "dark_mode" -> "Dark Mode"
            "light_mode" -> "Light Mode"
            "system_mode" -> "System Default"
            "all" -> "All"
            "attending" -> "Attending"
            "declined" -> "Declined"
            "tentative" -> "Tentative"
            "add_guest" -> "Add Guest"
            "guest_name" -> "Guest Name"
            "premium_features" -> "Premium Suite"
            "premium_locked" -> "Unlock Premium Edition"
            "premium_desc" -> "Unlock 2000+ premium templates, exclusive calligraphy fonts, export without watermark, and secure cloud backups!"
            "unlock_now" -> "Upgrade Now"
            else -> key
        }
    }
}
