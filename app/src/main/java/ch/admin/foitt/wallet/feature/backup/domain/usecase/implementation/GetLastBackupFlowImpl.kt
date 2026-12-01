package ch.admin.foitt.wallet.feature.backup.domain.usecase.implementation

import ch.admin.foitt.wallet.feature.backup.domain.model.BackupMetadataRepositoryError
import ch.admin.foitt.wallet.feature.backup.domain.model.GetLastBackupError
import ch.admin.foitt.wallet.feature.backup.domain.model.toGetLastBackupError
import ch.admin.foitt.wallet.feature.backup.domain.repository.BackupMetadataRepository
import ch.admin.foitt.wallet.feature.backup.domain.usecase.GetLastBackupFlow
import ch.admin.foitt.wallet.platform.utils.mapError
import com.github.michaelbull.result.Result
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetLastBackupFlowImpl @Inject constructor(
    private val backupMetadataRepository: BackupMetadataRepository,
) : GetLastBackupFlow {
    override fun invoke(): Flow<Result<Long?, GetLastBackupError>> = backupMetadataRepository.getLastCreatedAtFlow()
        .mapError(BackupMetadataRepositoryError::toGetLastBackupError)
}
