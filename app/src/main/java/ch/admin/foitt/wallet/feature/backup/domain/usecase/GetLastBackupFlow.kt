package ch.admin.foitt.wallet.feature.backup.domain.usecase

import ch.admin.foitt.wallet.feature.backup.domain.model.GetLastBackupError
import com.github.michaelbull.result.Result
import kotlinx.coroutines.flow.Flow

interface GetLastBackupFlow {
    operator fun invoke(): Flow<Result<Long?, GetLastBackupError>>
}
