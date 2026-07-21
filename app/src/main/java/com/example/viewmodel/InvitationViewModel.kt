package com.example.viewmodel

import android.app.Application
import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.db.AppDatabase
import com.example.data.model.Guest
import com.example.data.model.Invitation
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.*

class InvitationViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    private val repository = com.example.data.repository.InvitationRepository(db.invitationDao(), db.guestDao())
    private val sharedPrefs: SharedPreferences = application.getSharedPreferences("invitation_card_maker_prefs", Context.MODE_PRIVATE)

    // --- User Profile State ---
    val userName = MutableStateFlow(sharedPrefs.getString("profile_name", "") ?: "")
    val userPhone = MutableStateFlow(sharedPrefs.getString("profile_phone", "") ?: "")
    val userEmail = MutableStateFlow(sharedPrefs.getString("profile_email", "") ?: "")
    val userAddress = MutableStateFlow(sharedPrefs.getString("profile_address", "") ?: "")
    val userLogoSig = MutableStateFlow(sharedPrefs.getString("profile_logo_sig", "") ?: "")
    val isFirstTimeUser = MutableStateFlow(sharedPrefs.getBoolean("first_time_user", true))

    // --- App Settings State ---
    val appThemeSetting = MutableStateFlow(sharedPrefs.getString("app_theme", "System") ?: "System")
    val appLanguage = MutableStateFlow(sharedPrefs.getString("app_language", "bn") ?: "bn") // "bn", "en", "ar"
    val defaultCardSize = MutableStateFlow(sharedPrefs.getString("default_card_size", "1080x1920") ?: "1080x1920")

    // --- Database Flows ---
    val allInvitations: StateFlow<List<Invitation>> = repository.allInvitations
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- Editor States ---
    val editingInvitation = MutableStateFlow<Invitation?>(null)
    val aiGeneratingText = MutableStateFlow(false)

    // --- Active Guest List ---
    private val _activeInvitationId = MutableStateFlow<Int?>(null)
    val activeGuests: StateFlow<List<Guest>> = _activeInvitationId
        .flatMapLatest { id ->
            if (id != null) {
                repository.getGuestsForInvitation(id)
            } else {
                flowOf(emptyList())
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        // Automatically save changes to prefs
        viewModelScope.launch {
            appLanguage.collect { lang ->
                sharedPrefs.edit().putString("app_language", lang).apply()
            }
        }
        viewModelScope.launch {
            appThemeSetting.collect { theme ->
                sharedPrefs.edit().putString("app_theme", theme).apply()
            }
        }
    }

    // --- User Profile Functions ---
    fun saveUserProfile(name: String, phone: String, email: String, address: String, logoSig: String) {
        userName.value = name
        userPhone.value = phone
        userEmail.value = email
        userAddress.value = address
        userLogoSig.value = logoSig
        isFirstTimeUser.value = false

        sharedPrefs.edit().apply {
            putString("profile_name", name)
            putString("profile_phone", phone)
            putString("profile_email", email)
            putString("profile_address", address)
            putString("profile_logo_sig", logoSig)
            putBoolean("first_time_user", false)
            apply()
        }
    }

    fun completeOnboarding() {
        isFirstTimeUser.value = false
        sharedPrefs.edit().putBoolean("first_time_user", false).apply()
    }

    // --- Theme & Settings Functions ---
    fun setLanguage(lang: String) {
        appLanguage.value = lang
    }

    fun setAppTheme(theme: String) {
        appThemeSetting.value = theme
    }

    fun setCardSize(size: String) {
        defaultCardSize.value = size
        sharedPrefs.edit().putString("default_card_size", size).apply()
    }

    // --- Database Invitation Management ---
    fun selectInvitation(id: Int) {
        _activeInvitationId.value = id
        viewModelScope.launch {
            repository.getInvitation(id).collect { invitation ->
                editingInvitation.value = invitation
            }
        }
    }

    fun clearEditor() {
        editingInvitation.value = null
        _activeInvitationId.value = null
    }

    fun startNewInvitation(eventType: String) {
        val initialPreset = getSmartPresetForEvent(eventType, appLanguage.value)
        editingInvitation.value = initialPreset
    }

    fun updateEditingInvitation(updater: (Invitation) -> Invitation) {
        editingInvitation.value?.let {
            editingInvitation.value = updater(it)
        }
    }

    fun saveCurrentInvitation(onSaved: (Int) -> Unit) {
        val current = editingInvitation.value ?: return
        viewModelScope.launch {
            val id = repository.insertInvitation(current)
            val savedInvitation = current.copy(id = id.toInt())
            editingInvitation.value = savedInvitation
            _activeInvitationId.value = id.toInt()
            withContext(Dispatchers.Main) {
                onSaved(id.toInt())
            }
        }
    }

    fun duplicateInvitation(invitation: Invitation) {
        viewModelScope.launch {
            val copy = invitation.copy(
                id = 0,
                eventName = "${invitation.eventName} (Copy)",
                createdAt = System.currentTimeMillis()
            )
            val newId = repository.insertInvitation(copy)
            // also duplicate guests if any
            repository.getGuestsForInvitation(invitation.id).firstOrNull()?.forEach { guest ->
                repository.insertGuest(guest.copy(id = 0, invitationId = newId.toInt()))
            }
        }
    }

    fun toggleFavorite(invitation: Invitation) {
        viewModelScope.launch {
            repository.updateFavorite(invitation.id, !invitation.favorite)
        }
    }

    fun deleteInvitation(invitation: Invitation) {
        viewModelScope.launch {
            repository.deleteInvitation(invitation)
            repository.deleteGuestsForInvitation(invitation.id)
            if (_activeInvitationId.value == invitation.id) {
                clearEditor()
            }
        }
    }

    // --- Guest List Management ---
    fun addGuest(name: String, phone: String, status: String) {
        val invitationId = _activeInvitationId.value ?: return
        viewModelScope.launch {
            repository.insertGuest(Guest(invitationId = invitationId, name = name, phone = phone, rsvpStatus = status))
        }
    }

    fun updateGuestStatus(guest: Guest, newStatus: String) {
        viewModelScope.launch {
            repository.updateGuest(guest.copy(rsvpStatus = newStatus))
        }
    }

    fun removeGuest(guest: Guest) {
        viewModelScope.launch {
            repository.deleteGuest(guest)
        }
    }

// --- Auto Message Generation ---
    fun generateAiInvitationText() {
        val current = editingInvitation.value ?: return
        viewModelScope.launch {
            aiGeneratingText.value = true
            try {
                // Generate pre-filled template message locally (Offline-first, no API key required)
                val eventName = current.eventName.ifEmpty { if (current.language == "bn") "বিশেষ অনুষ্ঠান" else "Special Event" }
                val hostName = current.hostName.ifEmpty { if (current.language == "bn") "আয়োজক" else "Host" }
                val date = current.date.ifEmpty { if (current.language == "bn") "শীঘ্রই জানানো হবে" else "TBD" }
                val time = current.time.ifEmpty { if (current.language == "bn") "শীঘ্রই জানানো হবে" else "TBD" }
                val location = current.location.ifEmpty { if (current.language == "bn") "শীঘ্রই জানানো হবে" else "TBD" }
                val language = current.language

                val generated = when (language) {
                    "bn" -> """
                        সবিনয় আমন্ত্রণ
                        
                        প্রিয় সুধী,
                        অত্যন্ত আনন্দের সাথে জানাচ্ছি যে, আমাদের প্রিয় '$eventName' অনুষ্ঠানটি আগামী $date তারিখে অনুষ্ঠিত হতে যাচ্ছে।
                        
                        সময়: $time
                        স্থান: $location
                        
                        আমাদের এই আনন্দের মুহূর্তে আপনার সপরিবার উপস্থিতি ও আন্তরিক সান্নিধ্য কামনা করছি।
                        
                        বিনীত,
                        $hostName
                    """.trimIndent()
                    
                    "ar" -> """
                        دعوة عامة
                        
                        يسعدنا ويشرفنا دعوتكم لحضور '$eventName'
                        وذلك يوم $date 
                        
                        في تمام الساعة: $time
                        الموقع: $location
                        
                        حضوركم يسرنا ويبهج قلوبنا.
                        
                        الداعي:
                        $hostName
                    """.trimIndent()

                    else -> """
                        Cordial Invitation
                        
                        Dear Friends & Family,
                        We are delighted to invite you to celebrate the joyous occasion of '$eventName'.
                        
                        Date: $date
                        Time: $time
                        Venue: $location
                        
                        Your esteemed presence and blessings will make this day truly memorable for us.
                        
                        Warm regards,
                        $hostName
                    """.trimIndent()
                }
                updateEditingInvitation { it.copy(specialMessage = generated) }
            } catch (e: Exception) {
                Log.e("InvitationViewModel", "Generation Failed", e)
            } finally {
                aiGeneratingText.value = false
            }
        }
    }

    // --- Backup & Restore (Simulated/Mock Cloud backup and Restore) ---
    fun backupToCloud(onComplete: (Boolean) -> Unit) {
        viewModelScope.launch {
            // Simulate networking delay
            kotlinx.coroutines.delay(1500)
            onComplete(true)
        }
    }

    fun restoreFromCloud(onComplete: (Boolean) -> Unit) {
        viewModelScope.launch {
            kotlinx.coroutines.delay(1500)
            onComplete(true)
        }
    }

    // --- Smart Presets and Automatic Category Theme Mapping ---
    private fun getSmartPresetForEvent(eventType: String, lang: String): Invitation {
        val calendar = Calendar.getInstance()
        val sdfDate = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
        val sdfTime = SimpleDateFormat("hh:mm a", Locale.getDefault())
        val dateStr = sdfDate.format(calendar.time)
        val timeStr = sdfTime.format(calendar.time)

        // Map Category to colors, fonts, default message, and gradients
        val backgroundColor: String
        val backgroundGradient: String
        val textColor: String
        val textFont: String
        val templateStyle: String
        val eventName: String
        val specialMessage: String

        when (eventType) {
            "Wedding" -> {
                backgroundColor = "#2E0814" // Deep maroon / magenta
                backgroundGradient = "#80052D,#2E0814"
                textColor = "#FFD700" // Luxury gold
                textFont = "Calligraphy"
                templateStyle = "Luxury"
                eventName = if (lang == "bn") "শুভ বিবাহ উৎসব" else if (lang == "ar") "حفل زفاف ميمون" else "Royal Wedding Ceremony"
                specialMessage = when (lang) {
                    "bn" -> "মঙ্গলাচরণ পূর্বক আমাদের পরম আদরের সন্তানের শুভ পরিণয় উৎসবে আপনার গৌরবময় উপস্থিতি একান্ত কাম্য।"
                    "ar" -> "نصنع ذكريات لا تُنسى ونأمل حضوركم لمشاركتنا فرحة العمر في ليلة زفافنا السعيدة."
                    else -> "With hearts full of love, we invite you to join us as we pledge our vows and embark on a beautiful journey together."
                }
            }
            "Birthday" -> {
                backgroundColor = "#0D1B2A"
                backgroundGradient = "#FF007F,#7F00FF" // Festive neon magenta/purple
                textColor = "#FFFFF0"
                textFont = "Cursive"
                templateStyle = "Kids"
                eventName = if (lang == "bn") "জন্মদিন উদযাপন" else if (lang == "ar") "حفل عيد ميلاد" else "Birthday Celebration Party"
                specialMessage = when (lang) {
                    "bn" -> "আমাদের ছোট সোনামণির শুভ জন্মদিনের কেক কাটা ও আনন্দ উৎসবে সপরিবারে আমন্ত্রিত।"
                    "ar" -> "أهلاً وسهلاً بكم في حفل عيد الميلاد السعيد لمشاركتنا البهجة والسرور والحلويات الساحرة."
                    else -> "Balloons, cake, and loads of fun! Please join us to celebrate another wonderful year of laughter and smiles."
                }
            }
            "Eid" -> {
                backgroundColor = "#002B1D" // Islamic deep emerald green
                backgroundGradient = "#004B23,#001A0F"
                textColor = "#D4AF37" // Sand gold
                textFont = "Calligraphy"
                templateStyle = "Islamic"
                eventName = if (lang == "bn") "পবিত্র ঈদুল ফিতর মিলনমেলা" else if (lang == "ar") "تهنئة عيد الفطر المبارك" else "Eid Mubarak Reunion"
                specialMessage = when (lang) {
                    "bn" -> "পবিত্র ঈদুল ফিতর উপলক্ষে আমাদের বাসভবনে ঈদ আনন্দ ভাগাভাগি ও দুপুরের সৌহার্দ্যভোজে আপনার আমন্ত্রণ।"
                    "ar" -> "بمناسبة حلول عيد الفطر المبارك، يسعدنا دعوتكم لمشاركتنا بهجة العيد والتهاني الطيبة."
                    else -> "Let us share the joy of Eid, strengthen our bonds, and relish delicious food together in our festive reunion."
                }
            }
            "Ramadan Iftar" -> {
                backgroundColor = "#1A1A24"
                backgroundGradient = "#2E1C47,#0C0C10"
                textColor = "#FFCC00"
                textFont = "Calligraphy"
                templateStyle = "Islamic"
                eventName = if (lang == "bn") "রমজান ইফতার মাহফিল" else if (lang == "ar") "مأدبة إفطار رمضان" else "Ramadan Iftar Gathering"
                specialMessage = when (lang) {
                    "bn" -> "পবিত্র মাহে রমজান উপলক্ষে আমাদের আয়োজিত ইফতার মাহফিল ও দোয়ায় অংশ নিয়ে ধন্য করতে সবিনয় অনুরোধ।"
                    "ar" -> "يسعدنا دعوتكم لتناول وجبة الإفطار الرمضاني المبارك معاً والتقرب بالدعاء الطيب والاستغفار."
                    else -> "Join us as we break our fast together during the blessed month of Ramadan, sharing food, faith, and fellowship."
                }
            }
            "Baby Shower" -> {
                backgroundColor = "#FFF2F5"
                backgroundGradient = "#F3E7FC,#FFF2F5"
                textColor = "#8E44AD"
                textFont = "Cursive"
                templateStyle = "Kids"
                eventName = if (lang == "bn") "বেবি শাওয়ার উদযাপন" else if (lang == "ar") "حفل بيبي شاور" else "A Little Miracle Baby Shower"
                specialMessage = when (lang) {
                    "bn" -> "আমাদের নতুন অতিথির আগমনের আনন্দ উদযাপনে আয়োজিত বেবি শাওয়ার বা সাধভক্ষণ অনুষ্ঠানে আপনি সাদরে আমন্ত্রিত।"
                    "ar" -> "ندعوكم لمشاركتنا بهجة حفل استقبال مولودنا المنتظر وننثر الفرح والأمنيات الطيبة."
                    else -> "A sweet little bundle is on the way! Join us in showering the parents-to-be with love, laughter, and blessings."
                }
            }
            "Aqiqah" -> {
                backgroundColor = "#FAF0E6"
                backgroundGradient = "#E0F2FE,#FAF0E6"
                textColor = "#2C3E50"
                textFont = "Serif"
                templateStyle = "Islamic"
                eventName = if (lang == "bn") "সন্তানের আকিকা অনুষ্ঠান" else if (lang == "ar") "حفل عقيقة مباركة" else "Blessed Aqiqah Ceremony"
                specialMessage = when (lang) {
                    "bn" -> "মহান আল্লাহর অশেষ রহমতে আমাদের নবজাতকের সুস্থতা ও বরকতময় জীবনের কামনায় আকিকা উপলক্ষে আয়োজিত মধ্যাহ্নভোজে সবিনয় আমন্ত্রণ।"
                    "ar" -> "ندعوكم لحضور عقيقة ابنتنا/ابننا العزيز لمشاركتنا شكر نعم الله وإقامة السنن الطيبة والدعاء."
                    else -> "In gratitude to Allah, we invite you to bless our newborn during their sacred Aqiqah ceremony and feast with us."
                }
            }
            "Graduation" -> {
                backgroundColor = "#000814"
                backgroundGradient = "#001D3D,#000814"
                textColor = "#D4AF37"
                textFont = "SansSerif"
                templateStyle = "Modern"
                eventName = if (lang == "bn") "গ্র্যাজুয়েশন উৎসব" else if (lang == "ar") "حفل تخرج مميز" else "The Grand Graduation Gala"
                specialMessage = when (lang) {
                    "bn" -> "বহু বছরের কঠোর পরিশ্রম ও সফলতার মাইলফলক ছোঁয়ার এই আনন্দঘন গ্র্যাজুয়েশন উদযাপনে আপনার সান্নিধ্য কাম্য।"
                    "ar" -> "يسرنا دعوتكم لمشاركتنا فرحة النجاح والتخرج وبداية عهد جديد من الطموح والعطاء الفاخر."
                    else -> "Years of hard work have led to this milestone! Join us as we celebrate graduation and toast to a bright, promising future."
                }
            }
            "Business Event" -> {
                backgroundColor = "#1A1A1A"
                backgroundGradient = "#2D3748,#1A1A1A"
                textColor = "#FFFFFF"
                textFont = "SansSerif"
                templateStyle = "Minimal"
                eventName = if (lang == "bn") "ব্যবসায়িক সম্মেলন" else if (lang == "ar") "منتدى رجال الأعمال" else "Corporate Launch & Networking"
                specialMessage = when (lang) {
                    "bn" -> "আমাদের নতুন প্রাতিষ্ঠানিক উদ্যোগের উদ্বোধনী অনুষ্ঠান এবং নেটওয়ার্কিং সন্ধ্যায় আপনার উপস্থিতি পরম সম্মানের।"
                    "ar" -> "نتشرف بدعوتكم لحضور افتتاح فرعنا الجديد وحفل الاستقبال والتعارف مع كبار رواد الأعمال."
                    else -> "We are pleased to invite you to join us for our annual presentation followed by an evening of cocktails and corporate networking."
                }
            }
            "House Warming" -> {
                backgroundColor = "#FAF4EC"
                backgroundGradient = "#FFFDF9,#FAF4EC"
                textColor = "#4A5568"
                textFont = "Serif"
                templateStyle = "Floral"
                eventName = if (lang == "bn") "গৃহপ্রবেশ মিলাদ ও আপ্যায়ন" else if (lang == "ar") "حفل مباركة منزلنا الجديد" else "New Nest Housewarming"
                specialMessage = when (lang) {
                    "bn" -> "আমাদের নতুন নীড়ে পরম করুণাময়ের অশেষ দয়ায় গৃহপ্রবেশ মিলাদ মাহফিল ও প্রীতিভোজে আপনার উপস্থিতি আন্তরিকভাবে কামনা করি।"
                    "ar" -> "نسعد بلقائكم لمباركتنا في منزلنا الجديد ونستقبلكم بفيض الحب والترحيب والطعام الطيب."
                    else -> "We have moved! Our new house wouldn't feel like a true home without the warmth of our closest friends. Please join our housewarming."
                }
            }
            "Anniversary" -> {
                backgroundColor = "#3A1C1C"
                backgroundGradient = "#6B2D2D,#3A1C1C"
                textColor = "#E2C391"
                textFont = "Cursive"
                templateStyle = "Elegant"
                eventName = if (lang == "bn") "বিবাহের রজতজয়ন্তী উৎসব" else if (lang == "ar") "حفل ذكرى زواج ميمون" else "Golden Anniversary Celebration"
                specialMessage = when (lang) {
                    "bn" -> "দীর্ঘ সুখময় দাম্পত্য জীবনের পথচলার সুবর্ণ জয়ন্তী উপলক্ষে আয়োজিত নৈশভোজ ও স্মৃতিচারণ সন্ধ্যায় আপনার উপস্থিতি কাম্য।"
                    "ar" -> "ندعوكم لمشاركتنا فرحة مرور سنوات من المحبة والمودة في ذكرى زواجنا السعيد لنجدد العهد بحضوركم الغالي."
                    else -> "True love endures and blooms! Join us as we celebrate years of shared love, laughter, and unbreakable vows."
                }
            }
            else -> {
                backgroundColor = "#1E1E24"
                backgroundGradient = "#2B2B3A,#1E1E24"
                textColor = "#E6C15C"
                textFont = "SansSerif"
                templateStyle = "Classic"
                eventName = if (lang == "bn") "বিশেষ গেট-টুগেদার পার্টি" else if (lang == "ar") "حفل خاص ومميز" else "Exclusive Celebration Gala"
                specialMessage = when (lang) {
                    "bn" -> "আমাদের গেট-টুগেদার এবং আনন্দঘন মিলনমেলায় অংশ নেওয়ার জন্য আপনাকে সবিনয় আমন্ত্রণ জানাচ্ছি।"
                    "ar" -> "يسرنا دعوتكم لحضور أمسيتنا المميزة لقضاء أوقات سعيدة مليئة بالفرح والصحبة الدافئة."
                    else -> "Good friends, great music, and unforgettable memories! We warmly invite you to join us at this special event."
                }
            }
        }

        return Invitation(
            eventType = eventType,
            templateStyle = templateStyle,
            eventName = eventName,
            hostName = userName.value.ifEmpty { if (lang == "bn") "পরিবার" else "Family" },
            date = dateStr,
            time = timeStr,
            location = userAddress.value.ifEmpty { if (lang == "bn") "আমাদের বাসভবন" else "Our Residence" },
            mapsLink = "https://maps.google.com",
            rsvpNumber = userPhone.value.ifEmpty { "+88012345678" },
            specialMessage = specialMessage,
            textColor = textColor,
            textFont = textFont,
            backgroundColor = backgroundColor,
            backgroundGradient = backgroundGradient,
            language = lang,
            countdownTarget = System.currentTimeMillis() + (7 * 24 * 60 * 60 * 1000) // 1 week from now
        )
    }
}
