package ch.admin.foitt.wallet.platform.credential.domain.usecase

import ch.admin.foitt.errorhandling.domain.model.AppError

interface RefreshDeferredCredentials {
    /**
     * Refreshes all deferred credentials that need a refresh.
     *
     * @return The errors of the failed refreshes. List is empty if all refreshes succeeded
     */
    suspend operator fun invoke(): List<AppError>
}
