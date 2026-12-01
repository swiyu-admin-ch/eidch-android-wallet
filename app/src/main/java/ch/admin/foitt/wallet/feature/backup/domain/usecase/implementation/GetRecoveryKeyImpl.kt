package ch.admin.foitt.wallet.feature.backup.domain.usecase.implementation

import ch.admin.foitt.wallet.feature.backup.domain.model.BackupMetadataRepositoryError
import ch.admin.foitt.wallet.feature.backup.domain.model.GetRecoveryKeyError
import ch.admin.foitt.wallet.feature.backup.domain.model.toGetRecoveryKeyError
import ch.admin.foitt.wallet.feature.backup.domain.repository.BackupMetadataRepository
import ch.admin.foitt.wallet.feature.backup.domain.usecase.GetRecoveryKey
import com.github.michaelbull.result.Result
import com.github.michaelbull.result.mapError
import javax.inject.Inject

class GetRecoveryKeyImpl @Inject constructor(
    private val backupMetadataRepository: BackupMetadataRepository,
) : GetRecoveryKey {
    override suspend fun invoke(): Result<String?, GetRecoveryKeyError> = backupMetadataRepository.getRecoveryKey()
        .mapError(BackupMetadataRepositoryError::toGetRecoveryKeyError)
}
