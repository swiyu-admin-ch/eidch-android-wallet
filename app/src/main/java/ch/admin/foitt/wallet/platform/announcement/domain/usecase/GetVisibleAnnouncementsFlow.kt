package ch.admin.foitt.wallet.platform.announcement.domain.usecase

import ch.admin.foitt.wallet.platform.announcement.domain.model.Announcement
import ch.admin.foitt.wallet.platform.announcement.domain.model.GetVisibleAnnouncementsError
import com.github.michaelbull.result.Result
import kotlinx.coroutines.flow.Flow

interface GetVisibleAnnouncementsFlow {
    operator fun invoke(): Flow<Result<List<Announcement>, GetVisibleAnnouncementsError>>
}
