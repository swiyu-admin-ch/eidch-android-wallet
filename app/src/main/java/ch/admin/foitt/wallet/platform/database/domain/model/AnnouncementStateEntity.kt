package ch.admin.foitt.wallet.platform.database.domain.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class AnnouncementStateEntity(
    @PrimaryKey
    val announcementId: String,
    val show: Boolean,
)
