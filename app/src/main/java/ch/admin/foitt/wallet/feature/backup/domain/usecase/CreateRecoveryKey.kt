package ch.admin.foitt.wallet.feature.backup.domain.usecase

import ch.admin.foitt.wallet.feature.backup.domain.model.CreateRecoveryKeyError
import com.github.michaelbull.result.Result

interface CreateRecoveryKey {
    suspend operator fun invoke(): Result<String, CreateRecoveryKeyError>
}
