package ch.admin.foitt.wallet.platform.announcement.domain.repository

import ch.admin.foitt.wallet.platform.announcement.domain.model.AnnouncementStateRepositoryError
import ch.admin.foitt.wallet.platform.database.domain.model.AnnouncementStateEntity
import com.github.michaelbull.result.Result
import kotlinx.coroutines.flow.Flow

interface AnnouncementStateRepository {
    fun getAnnouncementStatesFlow(): Flow<Result<List<AnnouncementStateEntity>, AnnouncementStateRepositoryError>>

    suspend fun hideAnnouncement(announcementId: String): Result<Unit, AnnouncementStateRepositoryError>
}
