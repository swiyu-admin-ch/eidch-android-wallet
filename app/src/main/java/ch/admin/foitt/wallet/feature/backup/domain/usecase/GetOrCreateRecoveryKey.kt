package ch.admin.foitt.wallet.feature.backup.domain.usecase

import ch.admin.foitt.wallet.feature.backup.domain.model.GetOrCreateRecoveryKeyError
import com.github.michaelbull.result.Result

interface GetOrCreateRecoveryKey {
    suspend operator fun invoke(): Result<String, GetOrCreateRecoveryKeyError>
}
