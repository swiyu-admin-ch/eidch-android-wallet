package ch.admin.foitt.wallet.platform.database.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import ch.admin.foitt.wallet.platform.database.domain.model.DeferredCredentialEntity
import ch.admin.foitt.wallet.platform.database.domain.model.DeferredCredentialWithAuthenticationAndKeyBinding
import ch.admin.foitt.wallet.platform.database.domain.model.DeferredProgressionState
import kotlinx.coroutines.flow.Flow

@Dao
interface DeferredCredentialDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(deferredCredential: DeferredCredentialEntity): Long

    @Transaction
    @Query("DELETE FROM DeferredCredentialEntity WHERE credentialId = :id")
    suspend fun deleteById(id: Long): Int

    @Transaction
    @Query("SELECT * FROM DeferredCredentialEntity WHERE credentialId = :id")
    suspend fun getById(id: Long): DeferredCredentialWithAuthenticationAndKeyBinding

    @Transaction
    @Query("SELECT * FROM DeferredCredentialEntity")
    suspend fun getAll(): List<DeferredCredentialWithAuthenticationAndKeyBinding>

    @Transaction
    @Query("SELECT * FROM DeferredCredentialEntity WHERE credentialId = :id")
    fun getByIdFlow(id: Long): Flow<DeferredCredentialEntity>

    @Transaction
    @Query("SELECT * FROM DeferredCredentialEntity WHERE credentialId = :id")
    fun getNullableByIdFlow(id: Long): Flow<DeferredCredentialEntity?>

    @Transaction
    @Query("SELECT * FROM DeferredCredentialEntity")
    fun getAllFlow(): Flow<List<DeferredCredentialEntity>>

    @Query("SELECT credentialId FROM DeferredCredentialEntity")
    suspend fun getAllIds(): List<Long>

    @Transaction
    @Query(
        """
            UPDATE DeferredCredentialEntity 
            SET progressionState = :progressionState,
            polledAt = :polledAt, 
            pollInterval = :pollInterval 
            WHERE credentialId = :credentialId
        """
    )
    fun updateStatusByCredentialId(
        credentialId: Long,
        progressionState: DeferredProgressionState,
        polledAt: Long,
        pollInterval: Int,
    ): Int
}
