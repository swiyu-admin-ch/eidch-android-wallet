package ch.admin.foitt.wallet.platform.announcement.domain.usecase

import ch.admin.foitt.wallet.platform.announcement.domain.model.DismissAnnouncementError
import com.github.michaelbull.result.Result

interface DismissAnnouncement {
    suspend operator fun invoke(announcementId: String): Result<Unit, DismissAnnouncementError>
}
