package ch.admin.foitt.wallet.feature.backup.domain.usecase.implementation

import ch.admin.foitt.wallet.feature.backup.domain.model.CreateRecoveryKeyError
import ch.admin.foitt.wallet.feature.backup.domain.model.GetOrCreateRecoveryKeyError
import ch.admin.foitt.wallet.feature.backup.domain.model.GetRecoveryKeyError
import ch.admin.foitt.wallet.feature.backup.domain.model.toGetOrCreateRecoveryKeyError
import ch.admin.foitt.wallet.feature.backup.domain.usecase.CreateRecoveryKey
import ch.admin.foitt.wallet.feature.backup.domain.usecase.GetOrCreateRecoveryKey
import ch.admin.foitt.wallet.feature.backup.domain.usecase.GetRecoveryKey
import com.github.michaelbull.result.Result
import com.github.michaelbull.result.coroutines.coroutineBinding
import com.github.michaelbull.result.mapError
import javax.inject.Inject

class GetOrCreateRecoveryKeyImpl @Inject constructor(
    private val getRecoveryKey: GetRecoveryKey,
    private val createRecoveryKey: CreateRecoveryKey,
) : GetOrCreateRecoveryKey {
    override suspend fun invoke(): Result<String, GetOrCreateRecoveryKeyError> = coroutineBinding {
        val currentRecoveryKey = getRecoveryKey().mapError(GetRecoveryKeyError::toGetOrCreateRecoveryKeyError).bind()

        currentRecoveryKey ?: createRecoveryKey().mapError(CreateRecoveryKeyError::toGetOrCreateRecoveryKeyError).bind()
    }
}
