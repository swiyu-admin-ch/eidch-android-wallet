package ch.admin.foitt.wallet.feature.backup.domain.usecase

import ch.admin.foitt.wallet.feature.backup.domain.model.GetRecoveryKeyError
import com.github.michaelbull.result.Result

interface GetRecoveryKey {
    suspend operator fun invoke(): Result<String?, GetRecoveryKeyError>
}
