package ch.admin.foitt.wallet.platform.credentialStatus.domain.usecase

import ch.admin.foitt.errorhandling.domain.model.AppError

interface UpdateAllCredentialStatuses {
    /**
     * Updates the status of all credentials.
     *
     * @return The errors of the failed updates. List is empty if all succeeded.
     */
    suspend operator fun invoke(): List<AppError>
}
