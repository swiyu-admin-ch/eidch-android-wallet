package ch.admin.foitt.wallet.feature.backup.domain.usecase.implementation

import ch.admin.foitt.wallet.feature.backup.domain.model.BackupMetadataRepositoryError
import ch.admin.foitt.wallet.feature.backup.domain.model.CreateRecoveryKeyError
import ch.admin.foitt.wallet.feature.backup.domain.model.toCreateRecoveryKeyError
import ch.admin.foitt.wallet.feature.backup.domain.repository.BackupMetadataRepository
import ch.admin.foitt.wallet.feature.backup.domain.usecase.CreateRecoveryKey
import com.github.michaelbull.result.Result
import com.github.michaelbull.result.coroutines.coroutineBinding
import com.github.michaelbull.result.mapError
import javax.inject.Inject

class CreateRecoveryKeyImpl @Inject constructor(
    private val backupMetadataRepository: BackupMetadataRepository,
) : CreateRecoveryKey {
    override suspend fun invoke(): Result<String, CreateRecoveryKeyError> = coroutineBinding {
        val newKey = "mockKey123456789"
        backupMetadataRepository.saveRecoveryKey(newKey)
            .mapError(BackupMetadataRepositoryError::toCreateRecoveryKeyError).bind()

        newKey
    }
}
