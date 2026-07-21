package com.example.data.db

import android.content.Context
import androidx.room.*
import com.example.data.model.Guest
import com.example.data.model.Invitation
import kotlinx.coroutines.flow.Flow

@Dao
interface InvitationDao {
    @Query("SELECT * FROM invitations ORDER BY createdAt DESC")
    fun getAllInvitations(): Flow<List<Invitation>>

    @Query("SELECT * FROM invitations WHERE id = :id")
    fun getInvitationById(id: Int): Flow<Invitation?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInvitation(invitation: Invitation): Long

    @Update
    suspend fun updateInvitation(invitation: Invitation)

    @Delete
    suspend fun deleteInvitation(invitation: Invitation)

    @Query("DELETE FROM invitations WHERE id = :id")
    suspend fun deleteInvitationById(id: Int)

    @Query("UPDATE invitations SET favorite = :favorite WHERE id = :id")
    suspend fun updateFavorite(id: Int, favorite: Boolean)
}

@Dao
interface GuestDao {
    @Query("SELECT * FROM guests WHERE invitationId = :invitationId ORDER BY name ASC")
    fun getGuestsForInvitation(invitationId: Int): Flow<List<Guest>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGuest(guest: Guest): Long

    @Update
    suspend fun updateGuest(guest: Guest)

    @Delete
    suspend fun deleteGuest(guest: Guest)

    @Query("DELETE FROM guests WHERE invitationId = :invitationId")
    suspend fun deleteGuestsForInvitation(invitationId: Int)
}

@Database(entities = [Invitation::class, Guest::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun invitationDao(): InvitationDao
    abstract fun guestDao(): GuestDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "invitation_card_maker_db"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
