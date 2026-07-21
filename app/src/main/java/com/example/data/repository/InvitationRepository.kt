package com.example.data.repository

import com.example.data.db.GuestDao
import com.example.data.db.InvitationDao
import com.example.data.model.Guest
import com.example.data.model.Invitation
import kotlinx.coroutines.flow.Flow

class InvitationRepository(
    private val invitationDao: InvitationDao,
    private val guestDao: GuestDao
) {
    val allInvitations: Flow<List<Invitation>> = invitationDao.getAllInvitations()

    fun getInvitation(id: Int): Flow<Invitation?> = invitationDao.getInvitationById(id)

    suspend fun insertInvitation(invitation: Invitation): Long {
        return invitationDao.insertInvitation(invitation)
    }

    suspend fun updateInvitation(invitation: Invitation) {
        invitationDao.updateInvitation(invitation)
    }

    suspend fun deleteInvitation(invitation: Invitation) {
        invitationDao.deleteInvitation(invitation)
    }

    suspend fun deleteInvitationById(id: Int) {
        invitationDao.deleteInvitationById(id)
    }

    suspend fun updateFavorite(id: Int, favorite: Boolean) {
        invitationDao.updateFavorite(id, favorite)
    }

    fun getGuestsForInvitation(invitationId: Int): Flow<List<Guest>> {
        return guestDao.getGuestsForInvitation(invitationId)
    }

    suspend fun insertGuest(guest: Guest): Long {
        return guestDao.insertGuest(guest)
    }

    suspend fun updateGuest(guest: Guest) {
        guestDao.updateGuest(guest)
    }

    suspend fun deleteGuest(guest: Guest) {
        guestDao.deleteGuest(guest)
    }

    suspend fun deleteGuestsForInvitation(invitationId: Int) {
        guestDao.deleteGuestsForInvitation(invitationId)
    }
}
