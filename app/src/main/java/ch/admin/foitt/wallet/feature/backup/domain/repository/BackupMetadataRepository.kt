package ch.admin.foitt.wallet.feature.backup.domain.repository

import ch.admin.foitt.wallet.feature.backup.domain.model.BackupMetadataRepositoryError
import com.github.michaelbull.result.Result
import kotlinx.coroutines.flow.Flow

interface BackupMetadataRepository {
    suspend fun saveRecoveryKey(recoveryKey: String): Result<Unit, BackupMetadataRepositoryError>

    suspend fun getRecoveryKey(): Result<String?, BackupMetadataRepositoryError>

    suspend fun updateLastCreatedAt(): Result<Unit, BackupMetadataRepositoryError>

    fun getLastCreatedAtFlow(): Flow<Result<Long?, BackupMetadataRepositoryError>>
}
