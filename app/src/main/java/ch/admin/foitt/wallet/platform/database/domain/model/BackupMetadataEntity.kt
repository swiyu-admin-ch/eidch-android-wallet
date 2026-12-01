package ch.admin.foitt.wallet.platform.database.domain.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class BackupMetadataEntity(
    @PrimaryKey
    val id: Long = 0,
    val recoveryKey: String? = null,
    val lastCreatedAt: Long? = null, // epoch seconds
)
