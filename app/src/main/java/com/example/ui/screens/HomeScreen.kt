package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Invitation
import com.example.viewmodel.InvitationViewModel

@Composable
fun HomeScreen(
    viewModel: InvitationViewModel,
    onNavigateToEditor: (Int?) -> Unit,
    onNavigateToDetails: (Int) -> Unit,
    onNavigateToGuests: (Int) -> Unit
) {
    var selectedTab by remember { mutableStateOf(0) }
    val language by viewModel.appLanguage.collectAsState()

    val context = LocalContext.current

    // Dialog trigger states
    var showRenameDialog by remember { mutableStateOf<Invitation?>(null) }
    var showDeleteDialog by remember { mutableStateOf<Invitation?>(null) }
    var showPremiumUnlockDialog by remember { mutableStateOf(false) }

    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                tonalElevation = 8.dp
            ) {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(if (selectedTab == 0) Icons.Default.AddCircle else Icons.Outlined.AddCircle, contentDescription = "Create") },
                    label = { Text(getTranslation("create_invitation", language), fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.primary,
                        selectedTextColor = MaterialTheme.colorScheme.primary,
                        indicatorColor = MaterialTheme.colorScheme.secondaryContainer,
                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                    )
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Icon(if (selectedTab == 1) Icons.Default.Folder else Icons.Outlined.FolderOpen, contentDescription = "My Cards") },
                    label = { Text(getTranslation("my_invitations", language), fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.primary,
                        selectedTextColor = MaterialTheme.colorScheme.primary,
                        indicatorColor = MaterialTheme.colorScheme.secondaryContainer,
                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                    )
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = { Icon(if (selectedTab == 2) Icons.Default.Favorite else Icons.Outlined.FavoriteBorder, contentDescription = "Favorites") },
                    label = { Text(getTranslation("favorites", language), fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.primary,
                        selectedTextColor = MaterialTheme.colorScheme.primary,
                        indicatorColor = MaterialTheme.colorScheme.secondaryContainer,
                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                    )
                )
                NavigationBarItem(
                    selected = selectedTab == 3,
                    onClick = { selectedTab = 3 },
                    icon = { Icon(if (selectedTab == 3) Icons.Default.Star else Icons.Outlined.StarBorder, contentDescription = "Premium") },
                    label = { Text(if (language == "bn") "প্রিমিয়াম" else if (language == "ar") "المميز" else "Premium", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.primary,
                        selectedTextColor = MaterialTheme.colorScheme.primary,
                        indicatorColor = MaterialTheme.colorScheme.secondaryContainer,
                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                    )
                )
                NavigationBarItem(
                    selected = selectedTab == 4,
                    onClick = { selectedTab = 4 },
                    icon = { Icon(if (selectedTab == 4) Icons.Default.Settings else Icons.Outlined.Settings, contentDescription = "Settings") },
                    label = { Text(getTranslation("settings", language), fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.primary,
                        selectedTextColor = MaterialTheme.colorScheme.primary,
                        indicatorColor = MaterialTheme.colorScheme.secondaryContainer,
                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                    )
                )
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (selectedTab) {
                0 -> CreateInvitationTab(language = language, onCategoryClick = { category ->
                    viewModel.startNewInvitation(category)
                    onNavigateToEditor(null)
                })
                1 -> MyCardsTab(
                    viewModel = viewModel,
                    isFavoriteOnly = false,
                    onEdit = { onNavigateToEditor(it.id) },
                    onView = { onNavigateToDetails(it.id) },
                    onGuests = { onNavigateToGuests(it.id) },
                    onRename = { showRenameDialog = it },
                    onDelete = { showDeleteDialog = it }
                )
                2 -> MyCardsTab(
                    viewModel = viewModel,
                    isFavoriteOnly = true,
                    onEdit = { onNavigateToEditor(it.id) },
                    onView = { onNavigateToDetails(it.id) },
                    onGuests = { onNavigateToGuests(it.id) },
                    onRename = { showRenameDialog = it },
                    onDelete = { showDeleteDialog = it }
                )
                3 -> PremiumSuiteTab(language = language, onUnlockClick = { showPremiumUnlockDialog = true })
                4 -> SettingsTab(viewModel = viewModel, language = language)
            }

            // Dialogs
            showRenameDialog?.let { invitation ->
                var textValue by remember { mutableStateOf(invitation.eventName) }
                AlertDialog(
                    onDismissRequest = { showRenameDialog = null },
                    title = { Text(getTranslation("rename", language), color = Color.White) },
                    text = {
                        OutlinedTextField(
                            value = textValue,
                            onValueChange = { textValue = it },
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                focusedBorderColor = Color(0xFFD4AF37)
                            )
                        )
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                viewModel.editingInvitation.value = invitation.copy(eventName = textValue)
                                viewModel.updateEditingInvitation { it.copy(eventName = textValue) }
                                viewModel.saveCurrentInvitation {}
                                viewModel.clearEditor()
                                showRenameDialog = null
                                Toast.makeText(context, if (language == "bn") "নাম পরিবর্তন সফল" else "Renamed successfully", Toast.LENGTH_SHORT).show()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD4AF37))
                        ) {
                            Text(getTranslation("save", language), color = Color(0xFF131024))
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showRenameDialog = null }) {
                            Text(getTranslation("skip", language), color = Color.White)
                        }
                    },
                    containerColor = Color(0xFF1E1A3A)
                )
            }

            showDeleteDialog?.let { invitation ->
                AlertDialog(
                    onDismissRequest = { showDeleteDialog = null },
                    title = { Text(getTranslation("delete", language), color = Color.White) },
                    text = { Text(if (language == "bn") "আপনি কি নিশ্চিতভাবে এই নিমন্ত্রণপত্রটি মুছে ফেলতে চান?" else if (language == "ar") "هل أنت متأكد من رغبتك في حذف هذه الدعوة؟" else "Are you sure you want to delete this invitation card?", color = Color.LightGray) },
                    confirmButton = {
                        Button(
                            onClick = {
                                viewModel.deleteInvitation(invitation)
                                showDeleteDialog = null
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
                        ) {
                            Text(getTranslation("delete", language), color = Color.White)
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showDeleteDialog = null }) {
                            Text(if (language == "bn") "বাতিল" else "Cancel", color = Color.White)
                        }
                    },
                    containerColor = Color(0xFF1E1A3A)
                )
            }

            if (showPremiumUnlockDialog) {
                AlertDialog(
                    onDismissRequest = { showPremiumUnlockDialog = false },
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Star, contentDescription = "Premium", tint = Color(0xFFD4AF37))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(getTranslation("premium_locked", language), color = Color(0xFFD4AF37), fontWeight = FontWeight.Bold)
                        }
                    },
                    text = {
                        Text(getTranslation("premium_desc", language), color = Color.White, lineHeight = 22.sp)
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                showPremiumUnlockDialog = false
                                Toast.makeText(context, if (language == "bn") "ইনফিনিটি প্রিমিয়াম সংস্করণ আনলক করা হয়েছে (Mock)!" else "Infinity Premium Unlocked Successfully!", Toast.LENGTH_LONG).show()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD4AF37))
                        ) {
                            Text(getTranslation("unlock_now", language), color = Color(0xFF131024), fontWeight = FontWeight.Bold)
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showPremiumUnlockDialog = false }) {
                            Text(if (language == "bn") "পরে করব" else "Maybe Later", color = Color.White)
                        }
                    },
                    containerColor = Color(0xFF1F1A3A)
                )
            }
        }
    }
}

// Tab 0: Create Invitation Tab
@Composable
fun CreateInvitationTab(language: String, onCategoryClick: (String) -> Unit) {
    val categories = listOf(
        CategoryItem("Wedding", Icons.Default.Favorite, "💍", Color(0xFFFF4D6D)),
        CategoryItem("Birthday", Icons.Default.Cake, "🎂", Color(0xFF4CC9F0)),
        CategoryItem("Eid", Icons.Default.Mosque, "🕌", Color(0xFF06D6A0)),
        CategoryItem("Ramadan Iftar", Icons.Default.Bedtime, "🌙", Color(0xFF7209B7)),
        CategoryItem("Baby Shower", Icons.Default.ChildCare, "👶", Color(0xFFF72585)),
        CategoryItem("Aqiqah", Icons.Default.ChildFriendly, "🍼", Color(0xFF3A0CA3)),
        CategoryItem("Graduation", Icons.Default.School, "🎓", Color(0xFFFFB703)),
        CategoryItem("Business Event", Icons.Default.BusinessCenter, "🏢", Color(0xFF3F37C9)),
        CategoryItem("House Warming", Icons.Default.Home, "🏠", Color(0xFFFB8500)),
        CategoryItem("Anniversary", Icons.Default.Star, "🎉", Color(0xFFE63946)),
        CategoryItem("School Function", Icons.Default.MenuBook, "📚", Color(0xFF457B9D)),
        CategoryItem("Christmas", Icons.Default.AcUnit, "🎄", Color(0xFF2A9D8F)),
        CategoryItem("New Year", Icons.Default.Celebration, "🎊", Color(0xFFE76F51)),
        CategoryItem("Custom Event", Icons.Default.Settings, "✨", Color(0xFF8338EC))
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = getTranslation("select_category", language),
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            textAlign = TextAlign.Center
        )
        Text(
            text = if (language == "bn") "যেকোনো একটি ক্যাটাগরি বেছে নিয়ে সুন্দর নিমন্ত্রণপত্র ডিজাইন করুন" else "Pick an event type and start creating customized cards",
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f),
            modifier = Modifier.padding(top = 4.dp, bottom = 16.dp),
            textAlign = TextAlign.Center
        )

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize().testTag("category_grid")
        ) {
            items(categories) { category ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(110.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .clickable { onCategoryClick(category.id) }
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(text = category.emoji, fontSize = 28.sp)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = getLocalizedCategoryName(category.id, language),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

// Helper to translate event types
fun getLocalizedCategoryName(id: String, lang: String): String {
    return when (lang) {
        "bn" -> when (id) {
            "Wedding" -> "বিয়ে"
            "Birthday" -> "জন্মদিন"
            "Eid" -> "ঈদ উৎসব"
            "Ramadan Iftar" -> "ইফতার মাহফিল"
            "Baby Shower" -> "বেবি শাওয়ার"
            "Aqiqah" -> "আকিকা"
            "Graduation" -> "গ্র্যাজুয়েশন"
            "Business Event" -> "ব্যবসায়িক ইভেন্ট"
            "House Warming" -> "গৃহপ্রবেশ"
            "Anniversary" -> "বিবাহ বার্ষিকী"
            "School Function" -> "স্কুল ফাংশন"
            "Christmas" -> "ক্রিসমাস"
            "New Year" -> "নতুন বছর"
            else -> "কাস্টম ইভেন্ট"
        }
        "ar" -> when (id) {
            "Wedding" -> "زفاف ميمون"
            "Birthday" -> "عيد ميلاد"
            "Eid" -> "عيد الفطر"
            "Ramadan Iftar" -> "إفطار رمضان"
            "Baby Shower" -> "بيبي شاور"
            "Aqiqah" -> "عقيقة مباركة"
            "Graduation" -> "تخرج مميز"
            "Business Event" -> "اجتماع عمل"
            "House Warming" -> "منزل جديد"
            "Anniversary" -> "ذكرى زواج"
            "School Function" -> "حفل مدرسي"
            "Christmas" -> "عيد الميلاد"
            "New Year" -> "راس السنة"
            else -> "مناسبة مخصصة"
        }
        else -> id
    }
}

data class CategoryItem(val id: String, val icon: ImageVector, val emoji: String, val color: Color)

// Tab 1 & 2: My Cards Tab & Favorites Tab
@Composable
fun MyCardsTab(
    viewModel: InvitationViewModel,
    isFavoriteOnly: Boolean,
    onEdit: (Invitation) -> Unit,
    onView: (Invitation) -> Unit,
    onGuests: (Invitation) -> Unit,
    onRename: (Invitation) -> Unit,
    onDelete: (Invitation) -> Unit
) {
    val invitations by viewModel.allInvitations.collectAsState()
    val language by viewModel.appLanguage.collectAsState()

    val filteredList = if (isFavoriteOnly) {
        invitations.filter { it.favorite }
    } else {
        invitations
    }

    if (filteredList.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(24.dp)) {
                Icon(
                    imageVector = if (isFavoriteOnly) Icons.Default.FavoriteBorder else Icons.Default.FolderOpen,
                    contentDescription = "Empty State",
                    tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.3f),
                    modifier = Modifier.size(80.dp)
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = if (isFavoriteOnly) {
                        if (language == "bn") "কোনো প্রিয় কার্ড নেই" else "No favorite cards found"
                    } else {
                        if (language == "bn") "কোনো নিমন্ত্রণপত্র তৈরি করা হয়নি" else "No invitation cards created yet"
                    },
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = if (language == "bn") "নতুন একটি কার্ড তৈরি করতে নিচের '+' ট্যাবে যান।" else "Navigate to 'Create' tab to customize your first beautiful card.",
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
        }
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(16.dp).testTag("invitation_list"),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(filteredList) { card ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(20.dp))
                        .clickable { onView(card) },
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = card.eventName,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${getLocalizedCategoryName(card.eventType, language)} • ${card.templateStyle}",
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Row {
                                IconButton(onClick = { viewModel.toggleFavorite(card) }) {
                                    Icon(
                                        imageVector = if (card.favorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                        contentDescription = "Fav",
                                        tint = if (card.favorite) Color(0xFFFF2E93) else MaterialTheme.colorScheme.primary
                                    )
                                }
                                IconButton(onClick = { viewModel.duplicateInvitation(card) }) {
                                    Icon(
                                        imageVector = Icons.Default.ContentCopy,
                                        contentDescription = "Duplicate",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }

                        Divider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f), modifier = Modifier.padding(vertical = 12.dp))

                        Text(
                            text = "📅 ${card.date} • 🕒 ${card.time}",
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "📍 ${card.location}",
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Button(
                                onClick = { onEdit(card) },
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary, contentColor = Color.White),
                                modifier = Modifier.weight(1f).padding(end = 6.dp)
                            ) {
                                Icon(Icons.Default.Edit, contentDescription = "Edit", modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(getTranslation("edit", language), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }

                            OutlinedButton(
                                onClick = { onGuests(card) },
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.primary),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                                modifier = Modifier.weight(1f).padding(horizontal = 6.dp)
                            ) {
                                Icon(Icons.Default.People, contentDescription = "Guests", modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(getTranslation("guest_list", language), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }

                            IconButton(
                                onClick = { onDelete(card) },
                                modifier = Modifier.background(Color(0x1AFF0000), CircleShape)
                            ) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.Red)
                            }
                        }
                    }
                }
            }
        }
    }
}

// Tab 3: Premium Suite Tab
@Composable
fun PremiumSuiteTab(language: String, onUnlockClick: () -> Unit) {
    val items = listOf(
        PremiumFeature("2000+ Premium Templates", "👑", "Exclusive layouts for wedding, corporate and kids birthday parties"),
        PremiumFeature("Zero Watermark", "✨", "Export invitation cards as high quality files with pristine borders"),
        PremiumFeature("Calligraphy Callout Fonts", "✒️", "Dazzling custom Bengali and Arabic calligraphy font integrations"),
        PremiumFeature("Premium Graphic Decor", "🌸", "Stickers and decorations including premium animations and sounds"),
        PremiumFeature("Cloud Backup Integration", "☁️", "Automatic online card database saving and instant restoration"),
        PremiumFeature("No Advertisements", "🚫", "Focus completely on crafting invitation cards without annoying disturbances")
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Infinity Premium Suite",
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = if (language == "bn") "এক নজরে প্রিমিয়াম সংস্করণের সব সুযোগ-সুবিধা" else "Elevate your creativity with our premium invitation assets",
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f),
            modifier = Modifier.padding(top = 4.dp, bottom = 24.dp),
            textAlign = TextAlign.Center
        )

        items.forEach { feature ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp)),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(text = feature.emoji, fontSize = 28.sp)
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text(text = feature.title, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                        Text(text = feature.desc, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = onUnlockClick,
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary, contentColor = Color.White),
            modifier = Modifier.fillMaxWidth().height(56.dp).testTag("premium_upgrade_button"),
            shape = RoundedCornerShape(16.dp)
        ) {
            Text(getTranslation("unlock_now", language), fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.height(24.dp))
    }
}

data class PremiumFeature(val title: String, val emoji: String, val desc: String)

// Tab 4: Settings Tab
@Composable
fun SettingsTab(viewModel: InvitationViewModel, language: String) {
    val context = LocalContext.current
    var name by remember { mutableStateOf(viewModel.userName.value) }
    var phone by remember { mutableStateOf(viewModel.userPhone.value) }
    var email by remember { mutableStateOf(viewModel.userEmail.value) }
    var address by remember { mutableStateOf(viewModel.userAddress.value) }

    var selectedLang by remember { mutableStateOf(viewModel.appLanguage.value) }
    var selectedTheme by remember { mutableStateOf(viewModel.appThemeSetting.value) }
    var selectedCardSize by remember { mutableStateOf(viewModel.defaultCardSize.value) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .testTag("settings_tab_content"),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Localized Settings Header
        item {
            Text(
                text = getTranslation("settings", language),
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Divider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f), modifier = Modifier.padding(top = 8.dp))
        }

        // Host Profile Settings
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = if (language == "bn") "👤 আয়োজকের ডিফল্ট তথ্য" else "👤 Default Host Profile",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text(getTranslation("name", language)) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = MaterialTheme.colorScheme.onSurface,
                            unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline
                        )
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = phone,
                        onValueChange = { phone = it },
                        label = { Text(getTranslation("phone", language)) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = MaterialTheme.colorScheme.onSurface,
                            unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline
                        )
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text(getTranslation("email", language)) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = MaterialTheme.colorScheme.onSurface,
                            unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline
                        )
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = address,
                        onValueChange = { address = it },
                        label = { Text(getTranslation("address", language)) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = MaterialTheme.colorScheme.onSurface,
                            unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline
                        )
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = {
                            viewModel.saveUserProfile(name, phone, email, address, "")
                            Toast.makeText(context, if (language == "bn") "প্রোফাইল আপডেট সফল!" else "Profile Updated Successfully!", Toast.LENGTH_SHORT).show()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary, contentColor = Color.White),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(getTranslation("save", language), fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // App Configurations
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "⚙️ " + getTranslation("settings", language),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    // Language config
                    Text(text = getTranslation("language", language), fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("bn" to "বাংলা", "en" to "English", "ar" to "العربية").forEach { (code, label) ->
                            Button(
                                onClick = {
                                    selectedLang = code
                                    viewModel.setLanguage(code)
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (selectedLang == code) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.15f)
                                ),
                                modifier = Modifier.weight(1f),
                                contentPadding = PaddingValues(horizontal = 4.dp)
                            ) {
                                Text(
                                    text = label,
                                    color = if (selectedLang == code) Color.White else MaterialTheme.colorScheme.onSurface,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // App Theme config
                    Text(text = getTranslation("theme", language), fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("Light" to getTranslation("light_mode", language), "Dark" to getTranslation("dark_mode", language), "System" to getTranslation("system_mode", language)).forEach { (themeCode, themeLabel) ->
                            Button(
                                onClick = {
                                    selectedTheme = themeCode
                                    viewModel.setAppTheme(themeCode)
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (selectedTheme == themeCode) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.15f)
                                ),
                                modifier = Modifier.weight(1f),
                                contentPadding = PaddingValues(horizontal = 2.dp)
                            ) {
                                Text(
                                    text = themeLabel,
                                    color = if (selectedTheme == themeCode) Color.White else MaterialTheme.colorScheme.onSurface,
                                    fontSize = 11.sp,
                                    maxLines = 1,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Size Config
                    Text(text = if (language == "bn") "ডিফল্ট রপ্তানি সাইজ" else "Default Export Ratio", fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("1080x1920" to "Portrait 9:16", "1080x1080" to "Square 1:1").forEach { (sizeCode, sizeLabel) ->
                            Button(
                                onClick = {
                                    selectedCardSize = sizeCode
                                    viewModel.setCardSize(sizeCode)
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (selectedCardSize == sizeCode) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.15f)
                                ),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = sizeLabel,
                                    color = if (selectedCardSize == sizeCode) Color.White else MaterialTheme.colorScheme.onSurface,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }

        // Cloud backups
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = if (language == "bn") "☁️ অনলাইন ব্যাকআপ ও পুনরুদ্ধার" else "☁️ Cloud Database Sync",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        var backingUp by remember { mutableStateOf(false) }
                        var restoring by remember { mutableStateOf(false) }

                        Button(
                            onClick = {
                                backingUp = true
                                viewModel.backupToCloud { success ->
                                    backingUp = false
                                    if (success) {
                                        Toast.makeText(context, if (language == "bn") "ক্লাউড ব্যাকআপ সম্পন্ন হয়েছে!" else "Cloud backup successful!", Toast.LENGTH_SHORT).show()
                                    }
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                                contentColor = MaterialTheme.colorScheme.primary
                            ),
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                text = if (backingUp) "..." else if (language == "bn") "ব্যাকআপ" else "Backup",
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        Button(
                            onClick = {
                                restoring = true
                                viewModel.restoreFromCloud { success ->
                                    restoring = false
                                    if (success) {
                                        Toast.makeText(context, if (language == "bn") "ক্লাউড থেকে ডেটা পুনরুদ্ধার করা হয়েছে!" else "Database restored successfully!", Toast.LENGTH_SHORT).show()
                                    }
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                                contentColor = MaterialTheme.colorScheme.primary
                            ),
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                text = if (restoring) "..." else if (language == "bn") "পুনরুদ্ধার" else "Restore",
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }

        // About Developer
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = if (language == "bn") "👨‍💻 ডেভেলপার পরিচিতি" else "👨‍💻 About Developer",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    Text(
                        text = "Prince AR Abdur Rahman",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = if (language == "bn") "স্বাধীন অ্যাপ ডেভেলপার" else "Independent App Developer",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Independent App Developer passionate about building modern Android applications, productivity tools, AI-powered experiences, media players, educational apps, and next-generation digital products.",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        lineHeight = 18.sp
                    )
                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = if (language == "bn") "যোগাযোগ ও সোশ্যাল মিডিয়া" else "Contact & Social Media",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    // Contact numbers
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/8801707424006"))
                                context.startActivity(intent)
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                                contentColor = MaterialTheme.colorScheme.primary
                            ),
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 6.dp)
                        ) {
                            Icon(Icons.Default.Call, contentDescription = "WhatsApp 1", modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("WhatsApp 1", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                        Button(
                            onClick = {
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/8801796951709"))
                                context.startActivity(intent)
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                                contentColor = MaterialTheme.colorScheme.primary
                            ),
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 6.dp)
                        ) {
                            Icon(Icons.Default.Call, contentDescription = "WhatsApp 2", modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("WhatsApp 2", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.facebook.com/share/1BNn32qoJo/"))
                                context.startActivity(intent)
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                                contentColor = MaterialTheme.colorScheme.primary
                            ),
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 6.dp)
                        ) {
                            Icon(Icons.Default.Share, contentDescription = "Facebook", modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Facebook", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                        Button(
                            onClick = {
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.instagram.com/ur___abdur____rahman__2008"))
                                context.startActivity(intent)
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                                contentColor = MaterialTheme.colorScheme.primary
                            ),
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 6.dp)
                        ) {
                            Icon(Icons.Default.Share, contentDescription = "Instagram", modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Instagram", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // About Company
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = if (language == "bn") "🏢 কোম্পানি পরিচিতি" else "🏢 About Company",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    Text(
                        text = "NexVora Lab's Ofc",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "NexVora Lab's Ofc focuses on creating innovative Android applications designed to improve productivity, entertainment, learning, and digital experiences.",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        lineHeight = 18.sp
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = if (language == "bn") "লক্ষ্য ও উদ্দেশ্য:" else "Mission:",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Build fast, beautiful, privacy-friendly, and user-focused applications accessible to everyone.",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        lineHeight = 18.sp
                    )
                }
            }
        }

        // Technical Info & Credits
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = if (language == "bn") "ℹ️ কারিগরি তথ্য ও কৃতিত্ব" else "ℹ️ Technical Info & Credits",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = if (language == "bn") "সংস্করণ" else "Version", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Bold)
                        Text(text = "1.0.0", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.ExtraBold)
                    }
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    Text(text = if (language == "bn") "কৃতিত্ব:" else "Credits:", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Developed by Prince AR Abdur Rahman\nPublished by NexVora Lab's Ofc",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        lineHeight = 18.sp
                    )
                    
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "© 2026 NexVora Lab's Ofc. All Rights Reserved.",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}
