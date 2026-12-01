package ch.admin.foitt.wallet.platform.activityList.data.repository

import ch.admin.foitt.wallet.platform.activityList.domain.model.ImageRepositoryError
import ch.admin.foitt.wallet.platform.activityList.domain.model.toImageRepositoryError
import ch.admin.foitt.wallet.platform.activityList.domain.repository.ImageRepository
import ch.admin.foitt.wallet.platform.database.data.dao.DaoProvider
import ch.admin.foitt.wallet.platform.database.data.dao.ImageEntityDao
import ch.admin.foitt.wallet.platform.database.domain.model.ImageEntity
import ch.admin.foitt.wallet.platform.di.IoDispatcher
import ch.admin.foitt.wallet.platform.utils.suspendUntilNonNull
import com.github.michaelbull.result.Result
import com.github.michaelbull.result.coroutines.runSuspendCatching
import com.github.michaelbull.result.mapError
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import javax.inject.Inject

class ImageRepositoryImpl @Inject constructor(
    daoProvider: DaoProvider,
    @param:IoDispatcher private val ioDispatcher: CoroutineDispatcher
) : ImageRepository {

    override suspend fun insert(imageEntity: ImageEntity): Result<Long, ImageRepositoryError> = runSuspendCatching {
        withContext(ioDispatcher) {
            dao().insert(imageEntity)
        }
    }.mapError(Throwable::toImageRepositoryError)

    override suspend fun getByHash(hash: String): Result<ImageEntity, ImageRepositoryError> = runSuspendCatching {
        withContext(ioDispatcher) {
            dao().getByHash(hash)
        }
    }.mapError(Throwable::toImageRepositoryError)

    private suspend fun dao(): ImageEntityDao = suspendUntilNonNull { daoFlow.value }
    private val daoFlow = daoProvider.imageEntityDao
}
