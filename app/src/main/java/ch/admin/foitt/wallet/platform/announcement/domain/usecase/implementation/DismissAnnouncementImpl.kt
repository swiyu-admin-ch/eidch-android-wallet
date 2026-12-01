package ch.admin.foitt.wallet.platform.announcement.domain.usecase.implementation

import ch.admin.foitt.wallet.platform.announcement.domain.model.AnnouncementStateRepositoryError
import ch.admin.foitt.wallet.platform.announcement.domain.model.DismissAnnouncementError
import ch.admin.foitt.wallet.platform.announcement.domain.model.toDismissAnnouncementError
import ch.admin.foitt.wallet.platform.announcement.domain.repository.AnnouncementStateRepository
import ch.admin.foitt.wallet.platform.announcement.domain.usecase.DismissAnnouncement
import com.github.michaelbull.result.Result
import com.github.michaelbull.result.mapError
import javax.inject.Inject

class DismissAnnouncementImpl @Inject constructor(
    private val announcementStateRepository: AnnouncementStateRepository,
) : DismissAnnouncement {
    override suspend fun invoke(announcementId: String): Result<Unit, DismissAnnouncementError> =
        announcementStateRepository.hideAnnouncement(announcementId)
            .mapError(AnnouncementStateRepositoryError::toDismissAnnouncementError)
}
