package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "invitations")
data class Invitation(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val eventType: String, // "Birthday", "Wedding", "Eid", "Ramadan Iftar", "Baby Shower", "Aqiqah", "Graduation", "Business Event", "House Warming", "Anniversary", "School Function", "Christmas", "New Year", "Custom Event"
    val templateStyle: String, // "Minimal", "Floral", "Luxury", "Modern", "Islamic", "Kids", "Elegant", "Classic"
    val eventName: String,
    val hostName: String,
    val date: String,
    val time: String,
    val location: String,
    val mapsLink: String = "",
    val rsvpNumber: String = "",
    val specialMessage: String = "",
    val textColor: String = "#FFFFFF",
    val textFont: String = "Serif", // "SansSerif", "Serif", "Monospace", "Cursive", "Calligraphy"
    val fontSize: Int = 20,
    val textAlignment: String = "Center", // "Left", "Center", "Right"
    val backgroundColor: String = "#1A1A1A",
    val backgroundGradient: String = "", // Comma-separated hex values (e.g., "#FF8008,#FFC837")
    val borderType: String = "None", // "None", "Solid", "Gold Filigree", "Floral Corner", "Modern Border"
    val borderSize: Int = 0,
    val stickersJson: String = "[]", // JSON representation of active stickers: [{"name":"balloon","x":120,"y":300,"scale":1.2}]
    val qrCodeType: String = "None", // "None", "Location", "RSVP", "Website", "WhatsApp"
    val qrCodeData: String = "",
    val userImageUri: String? = null,
    val animated: Boolean = false,
    val bgMusicTrack: String = "None", // "Happy Birthday", "Wedding March", "Festive Beats", "Soft Piano", "Arabic Oud", "None"
    val language: String = "bn", // "bn", "en", "ar"
    val favorite: Boolean = false,
    val countdownTarget: Long = 0L, // epoch millis
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "guests")
data class Guest(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val invitationId: Int,
    val name: String,
    val phone: String,
    val rsvpStatus: String // "Attending", "Declined", "Tentative"
)
