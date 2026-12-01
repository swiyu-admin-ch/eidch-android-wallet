package ch.admin.foitt.wallet.platform.database.data.dao

import androidx.room.Dao
import androidx.room.Query
import ch.admin.foitt.wallet.platform.database.domain.model.BackupMetadataEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface BackupMetadataDao {
    @Query("INSERT OR IGNORE INTO BackupMetadataEntity (id) VALUES (0)")
    fun insertIfMissing()

    @Query("UPDATE BackupMetadataEntity SET recoveryKey = :recoveryKey WHERE id = 0")
    fun updateRecoveryKey(recoveryKey: String): Int

    @Query("UPDATE BackupMetadataEntity SET lastCreatedAt = :lastCreatedAt WHERE id = 0")
    fun updateLastCreatedAt(lastCreatedAt: Long): Int

    @Query("SELECT * FROM BackupMetadataEntity WHERE id = 0")
    fun get(): BackupMetadataEntity?

    @Query("SELECT lastCreatedAt FROM BackupMetadataEntity WHERE id = 0")
    fun getLastCreatedAtFlow(): Flow<Long?>
}
