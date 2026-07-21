package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.example.data.model.Guest
import com.example.viewmodel.InvitationViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GuestListScreen(
    viewModel: InvitationViewModel,
    invitationId: Int,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val language by viewModel.appLanguage.collectAsState()

    // Observe guests for this active card
    val guests by viewModel.activeGuests.collectAsState()
    val editingInvitation by viewModel.editingInvitation.collectAsState()

    var showAddDialog by remember { mutableStateOf(false) }
    var filterStatus by remember { mutableStateOf("All") } // "All", "Attending", "Declined", "Tentative"

    val filteredGuests = remember(guests, filterStatus) {
        if (filterStatus == "All") guests else guests.filter { it.rsvpStatus == filterStatus }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(getTranslation("guest_list", language), fontWeight = FontWeight.Bold, color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.primary)
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = Color.White,
                modifier = Modifier.testTag("add_guest_fab")
            ) {
                Icon(Icons.Default.PersonAdd, contentDescription = "Add Guest")
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Summary Info cards
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SummaryBox(
                    label = if (language == "bn") "মোট" else "Total",
                    count = guests.size,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
                SummaryBox(
                    label = if (language == "bn") "আসবে" else "Going",
                    count = guests.count { it.rsvpStatus == "Attending" },
                    color = Color(0xFF2E7D32),
                    modifier = Modifier.weight(1f)
                )
                SummaryBox(
                    label = if (language == "bn") "আসবে না" else "No",
                    count = guests.count { it.rsvpStatus == "Declined" },
                    color = Color(0xFFC62828),
                    modifier = Modifier.weight(1f)
                )
                SummaryBox(
                    label = if (language == "bn") "হতে পারে" else "Maybe",
                    count = guests.count { it.rsvpStatus == "Tentative" },
                    color = Color(0xFFEF6C00),
                    modifier = Modifier.weight(1f)
                )
            }

            // Segmented Filters bar
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                listOf(
                    "All" to getTranslation("all", language),
                    "Attending" to getTranslation("attending", language),
                    "Declined" to getTranslation("declined", language),
                    "Tentative" to getTranslation("tentative", language)
                ).forEach { (status, label) ->
                    Button(
                        onClick = { filterStatus = status },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (filterStatus == status) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.15f)
                        ),
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(horizontal = 2.dp),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = label,
                            color = if (filterStatus == status) Color.White else MaterialTheme.colorScheme.onSurface,
                            fontSize = 11.sp,
                            maxLines = 1,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Guests list
            if (filteredGuests.isEmpty()) {
                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.PeopleOutline, contentDescription = "Empty", tint = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f), modifier = Modifier.size(64.dp))
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = if (language == "bn") "কোনো অতিথি খুঁজে পাওয়া যায়নি" else "No guests found",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 16.sp
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f).testTag("guests_lazy_column"),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filteredGuests) { guest ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().border(
                                1.dp,
                                MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                                RoundedCornerShape(12.dp)
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(text = guest.name, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                                    Text(text = guest.phone, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    
                                    // Status tag indicator
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        listOf("Attending", "Declined", "Tentative").forEach { status ->
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(6.dp))
                                                    .background(
                                                        if (guest.rsvpStatus == status) getStatusColor(status) else MaterialTheme.colorScheme.outline.copy(alpha = 0.15f)
                                                    )
                                                    .clickable { viewModel.updateGuestStatus(guest, status) }
                                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                                            ) {
                                                Text(
                                                    text = getStatusLabel(status, language),
                                                    fontSize = 10.sp,
                                                    color = if (guest.rsvpStatus == status) Color.White else MaterialTheme.colorScheme.onSurface,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    }
                                }

                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    // Direct Dial button
                                    IconButton(
                                        onClick = {
                                            val dialIntent = Intent(Intent.ACTION_DIAL).apply {
                                                data = Uri.parse("tel:${guest.phone}")
                                            }
                                            context.startActivity(dialIntent)
                                        },
                                        modifier = Modifier.background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f), CircleShape).size(36.dp)
                                    ) {
                                        Icon(Icons.Default.Call, contentDescription = "Call", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                                    }

                                    // SMS Share quick message
                                    IconButton(
                                        onClick = {
                                            if (editingInvitation != null) {
                                                sendSmsInvitation(context, guest, editingInvitation!!, language)
                                            }
                                        },
                                        modifier = Modifier.background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.1f), CircleShape).size(36.dp)
                                    ) {
                                        Icon(Icons.Default.Sms, contentDescription = "SMS", tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(16.dp))
                                    }

                                    // Remove Guest
                                    IconButton(
                                        onClick = {
                                            viewModel.removeGuest(guest)
                                            Toast.makeText(context, if (language == "bn") "অতিথি অপসারিত" else "Guest removed", Toast.LENGTH_SHORT).show()
                                        },
                                        modifier = Modifier.background(Color(0xFFC62828).copy(alpha = 0.1f), CircleShape).size(36.dp)
                                    ) {
                                        Icon(Icons.Default.PersonRemove, contentDescription = "Remove", tint = Color(0xFFC62828), modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Add Guest Dialog Form
        if (showAddDialog) {
            var nameInput by remember { mutableStateOf("") }
            var phoneInput by remember { mutableStateOf("") }
            var rsvpInput by remember { mutableStateOf("Attending") }

            AlertDialog(
                onDismissRequest = { showAddDialog = false },
                title = { Text(getTranslation("add_guest", language), color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedTextField(
                            value = nameInput,
                            onValueChange = { nameInput = it },
                            label = { Text(getTranslation("guest_name", language)) },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = MaterialTheme.colorScheme.onSurface,
                                unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outline
                            ),
                            modifier = Modifier.testTag("add_guest_name_input")
                        )
                        OutlinedTextField(
                            value = phoneInput,
                            onValueChange = { phoneInput = it },
                            label = { Text(getTranslation("phone", language)) },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = MaterialTheme.colorScheme.onSurface,
                                unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outline
                            ),
                            modifier = Modifier.testTag("add_guest_phone_input")
                        )

                        Text(text = if (language == "bn") "আরআরএসভিপি (RSVP) স্ট্যাটাস" else "RSVP Response", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf("Attending", "Declined", "Tentative").forEach { status ->
                                Button(
                                    onClick = { rsvpInput = status },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (rsvpInput == status) getStatusColor(status) else MaterialTheme.colorScheme.outline.copy(alpha = 0.15f)
                                    ),
                                    modifier = Modifier.weight(1f),
                                    contentPadding = PaddingValues(horizontal = 2.dp)
                                ) {
                                    Text(
                                        text = getStatusLabel(status, language),
                                        color = if (rsvpInput == status) Color.White else MaterialTheme.colorScheme.onSurface,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if (nameInput.isEmpty() || phoneInput.isEmpty()) {
                                Toast.makeText(context, if (language == "bn") "দয়া করে সব ফিল্ড পূরণ করুন!" else "Please fill all fields!", Toast.LENGTH_SHORT).show()
                            } else {
                                viewModel.addGuest(nameInput, phoneInput, rsvpInput)
                                showAddDialog = false
                                Toast.makeText(context, if (language == "bn") "অতিথি যুক্ত হয়েছে!" else "Guest Added!", Toast.LENGTH_SHORT).show()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary, contentColor = Color.White),
                        modifier = Modifier.testTag("add_guest_confirm_button")
                    ) {
                        Text(getTranslation("save", language), color = Color.White, fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showAddDialog = false }) {
                        Text(if (language == "bn") "বাতিল" else "Cancel", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                    }
                },
                containerColor = MaterialTheme.colorScheme.surface
            )
        }
    }
}

@Composable
fun SummaryBox(label: String, count: Int, color: Color, modifier: Modifier) {
    Card(
        modifier = modifier.border(
            1.dp,
            MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
            RoundedCornerShape(12.dp)
        ),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(
            modifier = Modifier.padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = label, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, fontWeight = FontWeight.Bold)
            Text(text = count.toString(), fontSize = 18.sp, fontWeight = FontWeight.Bold, color = color)
        }
    }
}

fun getStatusColor(status: String): Color {
    return when (status) {
        "Attending" -> Color(0xFF2E7D32)
        "Declined" -> Color(0xFFC62828)
        else -> Color(0xFFEF6C00)
    }
}

fun getStatusLabel(status: String, lang: String): String {
    return when (lang) {
        "bn" -> when (status) {
            "Attending" -> "আসবে"
            "Declined" -> "আসবে না"
            else -> "হতে পারে"
        }
        "ar" -> when (status) {
            "Attending" -> "سيحضر"
            "Declined" -> "لن يحضر"
            else -> "ربما"
        }
        else -> status
    }
}

fun sendSmsInvitation(context: android.content.Context, guest: Guest, invitation: com.example.data.model.Invitation, lang: String) {
    val smsText = when (lang) {
        "bn" -> "প্রিয় ${guest.name}, আপনি সবিনয়ে আমন্ত্রিত আমাদের '${invitation.eventName}' অনুষ্ঠানে। তারিখ: ${invitation.date}, স্থান: ${invitation.location}. আমন্ত্রণকারী: ${invitation.hostName}।"
        "ar" -> "عزيزي ${guest.name}، نتشرف بدعوتكم لحضور '${invitation.eventName}' في ${invitation.date}، الموقع: ${invitation.location}. الداعي: ${invitation.hostName}."
        else -> "Dear ${guest.name}, you are cordially invited to our '${invitation.eventName}' ceremony. Date: ${invitation.date}, Venue: ${invitation.location}. Hosted by: ${invitation.hostName}."
    }
    val smsUri = Uri.parse("smsto:${guest.phone}")
    val smsIntent = Intent(Intent.ACTION_SENDTO, smsUri).apply {
        putExtra("sms_body", smsText)
    }
    context.startActivity(smsIntent)
}
