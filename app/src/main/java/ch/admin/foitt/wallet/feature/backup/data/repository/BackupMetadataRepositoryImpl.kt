package ch.admin.foitt.wallet.feature.backup.data.repository

import ch.admin.foitt.wallet.feature.backup.domain.model.BackupMetadataRepositoryError
import ch.admin.foitt.wallet.feature.backup.domain.model.toBackupMetadataRepositoryError
import ch.admin.foitt.wallet.feature.backup.domain.repository.BackupMetadataRepository
import ch.admin.foitt.wallet.platform.database.data.dao.BackupMetadataDao
import ch.admin.foitt.wallet.platform.database.data.dao.DaoProvider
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
import java.time.Instant
import javax.inject.Inject

class BackupMetadataRepositoryImpl @Inject constructor(
    @param:IoDispatcher private val ioDispatcher: CoroutineDispatcher,
    daoProvider: DaoProvider,
) : BackupMetadataRepository {

    override suspend fun saveRecoveryKey(recoveryKey: String): Result<Unit, BackupMetadataRepositoryError> = runSuspendCatching {
        withContext(ioDispatcher) {
            val dao = dao()
            dao.insertIfMissing()
            dao.updateRecoveryKey(recoveryKey)
            Unit
        }
    }.mapError { throwable -> throwable.toBackupMetadataRepositoryError() }

    override suspend fun getRecoveryKey(): Result<String?, BackupMetadataRepositoryError> = runSuspendCatching {
        withContext(ioDispatcher) {
            dao().get()?.recoveryKey
        }
    }.mapError { throwable -> throwable.toBackupMetadataRepositoryError() }

    override suspend fun updateLastCreatedAt(): Result<Unit, BackupMetadataRepositoryError> = runSuspendCatching {
        withContext(ioDispatcher) {
            val dao = dao()
            dao.insertIfMissing()
            dao.updateLastCreatedAt(Instant.now().epochSecond)
            Unit
        }
    }.mapError { throwable -> throwable.toBackupMetadataRepositoryError() }

    @OptIn(ExperimentalCoroutinesApi::class)
    override fun getLastCreatedAtFlow(): Flow<Result<Long?, BackupMetadataRepositoryError>> = daoFlow.flatMapLatest { dao ->
        dao?.getLastCreatedAtFlow()
            ?.catchAndMap(Throwable::toBackupMetadataRepositoryError) ?: emptyFlow()
    }

    private suspend fun dao(): BackupMetadataDao = suspendUntilNonNull { daoFlow.value }
    private val daoFlow = daoProvider.backupMetadataDaoFlow
}
