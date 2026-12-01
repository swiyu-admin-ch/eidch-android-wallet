package ch.admin.foitt.wallet.feature.credentialDetail.domain.model

import ch.admin.foitt.errorhandling.domain.model.AppError
import ch.admin.foitt.errorhandling.domain.model.ErrorCodes
import ch.admin.foitt.errorhandling.domain.model.ErrorOccurrence
import ch.admin.foitt.errorhandling.domain.model.LogLevel
import ch.admin.foitt.errorhandling.domain.model.mapTo
import ch.admin.foitt.wallet.platform.credentialRefresh.domain.model.CredentialRefreshDataError

internal interface CredentialDetailError {
    data class General(override val errorOccurrence: ErrorOccurrence) :
        GetCredentialIssuanceTypeError

    companion object {
        fun createGeneralError(throwable: Throwable?) = General(
            ErrorOccurrence(
                errorCode = ErrorCodes.CredentialDetail.generalError(),
                logLevel = LogLevel.DYNATRACE,
                throwable = throwable,
            )
        )
    }
}

sealed interface GetCredentialIssuanceTypeError : AppError

fun CredentialRefreshDataError.toGetCredentialIssuanceTypeError(): GetCredentialIssuanceTypeError = when (this) {
    is CredentialRefreshDataError.General -> mapTo(CredentialDetailError::General)
}
