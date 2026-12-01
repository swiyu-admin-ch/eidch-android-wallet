package ch.admin.foitt.wallet.platform.credential.domain.usecase.implementation

import ch.admin.foitt.errorhandling.domain.model.AppError
import ch.admin.foitt.wallet.platform.credential.domain.usecase.FetchAndUpdateDeferredCredential
import ch.admin.foitt.wallet.platform.credential.domain.usecase.RefreshDeferredCredentials
import ch.admin.foitt.wallet.platform.database.domain.model.DeferredCredentialEntity
import ch.admin.foitt.wallet.platform.database.domain.model.DeferredProgressionState
import ch.admin.foitt.wallet.platform.ssi.domain.repository.DeferredCredentialRepository
import com.github.michaelbull.result.getOrElse
import com.github.michaelbull.result.onErr
import timber.log.Timber
import java.time.Instant
import javax.inject.Inject

class RefreshDeferredCredentialsImpl @Inject constructor(
    private val deferredCredentialRepository: DeferredCredentialRepository,
    private val fetchAndUpdateDeferredCredential: FetchAndUpdateDeferredCredential,
) : RefreshDeferredCredentials {
    override suspend fun invoke(): List<AppError> = buildList {
        Timber.d("Deferred refresh: starting refresh for all entries")

        val deferredCredentials = deferredCredentialRepository.getAll()
            .getOrElse { error -> return listOf(error) }

        deferredCredentials.forEach { deferredCredential ->
            val deferredEntity = deferredCredential.deferredCredential
            if (!deferredEntity.shouldRefresh) {
                Timber.d("Deferred refresh: no refresh for ${deferredEntity.credentialId}, pollinterval ${deferredEntity.pollInterval}")
                return@forEach
            }
            // update flow has silent errors -> no nav to gov error screen, just log
            fetchAndUpdateDeferredCredential(deferredCredential).onErr { error -> add(error) }
        }
    }

    private val DeferredCredentialEntity.shouldRefresh: Boolean
        get() = progressionState == DeferredProgressionState.IN_PROGRESS &&
            (polledAt ?: 0L) + pollInterval.toLong() <= Instant.now().epochSecond
}
