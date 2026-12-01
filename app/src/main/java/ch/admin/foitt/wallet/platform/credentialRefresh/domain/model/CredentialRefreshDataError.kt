package ch.admin.foitt.wallet.platform.credentialRefresh.domain.model

import ch.admin.foitt.errorhandling.domain.model.AppError
import ch.admin.foitt.errorhandling.domain.model.ErrorCodes
import ch.admin.foitt.errorhandling.domain.model.ErrorOccurrence
import ch.admin.foitt.errorhandling.domain.model.LogLevel

sealed interface CredentialRefreshDataError : AppError {
    data class General(override val errorOccurrence: ErrorOccurrence) : CredentialRefreshDataError

    companion object {
        fun createGeneralError(throwable: Throwable?, details: String? = null) = General(
            ErrorOccurrence(
                errorCode = ErrorCodes.CredentialRefresh.generalError(),
                logLevel = LogLevel.DYNATRACE,
                throwable = throwable,
                details = details,
            )
        )
    }
}
