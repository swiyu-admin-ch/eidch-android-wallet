package ch.admin.foitt.wallet.platform.announcement.data.repository

import ch.admin.foitt.wallet.platform.announcement.domain.model.AnnouncementStateRepositoryError
import ch.admin.foitt.wallet.platform.announcement.domain.model.toAnnouncementStateRepositoryError
import ch.admin.foitt.wallet.platform.announcement.domain.repository.AnnouncementStateRepository
import ch.admin.foitt.wallet.platform.database.data.dao.AnnouncementStateDao
import ch.admin.foitt.wallet.platform.database.data.dao.DaoProvider
import ch.admin.foitt.wallet.platform.database.domain.model.AnnouncementStateEntity
import ch.admin.foitt.wallet.platform.di.IoDispatcher
import ch.admin.foitt.wallet.platform.utils.catchAndMap
import ch.admin.foitt.wallet.platform.utils.suspendUntilNonNull
import com.github.michaelbull.result.Result
import com.github.michaelbull.result.coroutines.runSuspendCatching
import com.github.michaelbull.result.mapError
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.withContext
import javax.inject.Inject

class AnnouncementStateRepositoryImpl @Inject constructor(
    @param:IoDispatcher private val ioDispatcher: CoroutineDispatcher,
    daoProvider: DaoProvider,
) : AnnouncementStateRepository {

    @OptIn(ExperimentalCoroutinesApi::class)
    override fun getAnnouncementStatesFlow(): Flow<Result<List<AnnouncementStateEntity>, AnnouncementStateRepositoryError>> =
        daoFlow.flatMapLatest { dao ->
            dao?.getAllFlow()
                ?.catchAndMap { throwable ->
                    throwable.toAnnouncementStateRepositoryError("getAnnouncementStatesFlow error")
                } ?: emptyFlow()
        }

    override suspend fun hideAnnouncement(announcementId: String): Result<Unit, AnnouncementStateRepositoryError> = runSuspendCatching {
        withContext(ioDispatcher) {
            dao().insert(AnnouncementStateEntity(announcementId = announcementId, show = false))
        }
    }.mapError { throwable -> throwable.toAnnouncementStateRepositoryError("hideAnnouncement error") }

    private suspend fun dao(): AnnouncementStateDao = suspendUntilNonNull { daoFlow.value }
    private val daoFlow = daoProvider.announcementStateDaoFlow
}
