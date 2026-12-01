package ch.admin.foitt.wallet.platform.ssi.data.repository

import ch.admin.foitt.wallet.platform.database.data.dao.BundleItemEntityDao
import ch.admin.foitt.wallet.platform.database.data.dao.DaoProvider
import ch.admin.foitt.wallet.platform.database.domain.model.BundleItemEntity
import ch.admin.foitt.wallet.platform.database.domain.model.CredentialStatus
import ch.admin.foitt.wallet.platform.di.IoDispatcher
import ch.admin.foitt.wallet.platform.ssi.domain.model.BundleItemRepositoryError
import ch.admin.foitt.wallet.platform.ssi.domain.model.SsiError
import ch.admin.foitt.wallet.platform.ssi.domain.repository.BundleItemRepository
import ch.admin.foitt.wallet.platform.utils.suspendUntilNonNull
import com.github.michaelbull.result.Result
import com.github.michaelbull.result.coroutines.runSuspendCatching
import com.github.michaelbull.result.mapError
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import javax.inject.Inject

class BundleItemRepositoryImpl @Inject constructor(
    daoProvider: DaoProvider,
    @param:IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : BundleItemRepository {
    override suspend fun deleteByIds(bundleItemIds: List<Long>): Result<Int, BundleItemRepositoryError> =
        runSuspendCatching {
            withContext(ioDispatcher) {
                bundleItemDao().deleteByIds(bundleItemIds)
            }
        }.mapError { throwable ->
            SsiError.createGeneralError(
                throwable = throwable,
                details = "Failed to delete bundle items",
            )
        }

    override suspend fun getAllByCredentialId(credentialId: Long): Result<List<BundleItemEntity>, BundleItemRepositoryError> =
        runSuspendCatching {
            withContext(ioDispatcher) {
                bundleItemDao().getAllByCredentialId(credentialId)
            }
        }.mapError { throwable ->
            SsiError.createGeneralError(
                throwable = throwable,
                details = "Failed to get all verifiable credentials",
            )
        }

    override suspend fun getNeverPresentedCount(credentialId: Long): Result<Int, BundleItemRepositoryError> =
        runSuspendCatching {
            withContext(ioDispatcher) {
                bundleItemDao().getNeverPresentedCountByCredentialId(credentialId)
            }
        }.mapError { throwable ->
            SsiError.createGeneralError(
                throwable = throwable,
                details = "Failed to get never presented bundle item count",
            )
        }

    override suspend fun updateStatusByCredentialId(
        credentialId: Long,
        status: CredentialStatus,
    ): Result<Int, BundleItemRepositoryError> = runSuspendCatching {
        withContext(ioDispatcher) {
            bundleItemDao().updateStatusByCredentialId(
                id = credentialId,
                status = status,
            )
        }
    }.mapError { throwable -> SsiError.createGeneralError(throwable) }

    override suspend fun onPresented(
        credentialId: Long,
        bundleItemId: Long,
    ): Result<Long, BundleItemRepositoryError> = runSuspendCatching {
        withContext(ioDispatcher) {
            bundleItemDao().onPresented(bundleItemId)
            bundleItemDao().getNextBundleItemIdToPresent(credentialId)
        }
    }.mapError { throwable -> SsiError.createGeneralError(throwable) }

    private suspend fun bundleItemDao(): BundleItemEntityDao = suspendUntilNonNull {
        bundleItemDaoFlow.value
    }

    private val bundleItemDaoFlow = daoProvider.bundleItemEntityDaoFlow
}
