package ch.admin.foitt.wallet.platform.announcement.domain.usecase.implementation

import ch.admin.foitt.wallet.platform.announcement.domain.model.Announcement
import ch.admin.foitt.wallet.platform.announcement.domain.model.AnnouncementStateRepositoryError
import ch.admin.foitt.wallet.platform.announcement.domain.model.GetVisibleAnnouncementsError
import ch.admin.foitt.wallet.platform.announcement.domain.model.toGetVisibleAnnouncementsError
import ch.admin.foitt.wallet.platform.announcement.domain.repository.AnnouncementStateRepository
import ch.admin.foitt.wallet.platform.announcement.domain.usecase.GetVisibleAnnouncementsFlow
import ch.admin.foitt.wallet.platform.database.domain.model.AnnouncementStateEntity
import ch.admin.foitt.wallet.platform.utils.mapError
import ch.admin.foitt.wallet.platform.utils.mapOk
import ch.admin.foitt.wallet.platform.versionEnforcement.domain.usecase.GetAppVersion
import com.github.michaelbull.result.Result
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetVisibleAnnouncementsFlowImpl @Inject constructor(
    private val announcementStateRepository: AnnouncementStateRepository,
    private val getAppVersion: GetAppVersion,
    private val announcements: List<Announcement>,
) : GetVisibleAnnouncementsFlow {
    override fun invoke(): Flow<Result<List<Announcement>, GetVisibleAnnouncementsError>> =
        announcementStateRepository.getAnnouncementStatesFlow()
            .mapOk { announcementStates ->
                getVisibleAnnouncements(announcementStates)
            }
            .mapError(AnnouncementStateRepositoryError::toGetVisibleAnnouncementsError)

    private fun getVisibleAnnouncements(announcementStates: List<AnnouncementStateEntity>): List<Announcement> {
        val currentAppVersion = getAppVersion()
        return announcements
            .filter { it.sinceVersion <= currentAppVersion }
            .filter { announcement ->
                val state = announcementStates.find { it.announcementId == announcement.id }
                state?.show ?: announcement.showIfNoEntry
            }
            .sortedByDescending { it.sinceVersion }
    }
}
