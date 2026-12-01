package ch.admin.foitt.wallet.feature.credentialOffer.domain.model

import ch.admin.foitt.errorhandling.domain.model.AppError
import ch.admin.foitt.errorhandling.domain.model.ErrorCodes
import ch.admin.foitt.errorhandling.domain.model.ErrorOccurrence
import ch.admin.foitt.errorhandling.domain.model.LogLevel
import ch.admin.foitt.errorhandling.domain.model.mapTo
import ch.admin.foitt.wallet.platform.credential.domain.model.CredentialError
import ch.admin.foitt.wallet.platform.credential.domain.model.MapToCredentialDisplayDataError
import ch.admin.foitt.wallet.platform.ssi.domain.model.CredentialWithDisplaysRepositoryError
import ch.admin.foitt.wallet.platform.ssi.domain.model.SsiError
import ch.admin.foitt.wallet.platform.ssi.domain.model.VerifiableCredentialRepositoryError

interface CredentialOfferError : AppError {
    data class General(override val errorOccurrence: ErrorOccurrence) :
        GetCredentialOfferFlowError,
        AcceptCredentialError

    companion object {
        fun createGeneralError(throwable: Throwable?) = General(
            ErrorOccurrence(
                errorCode = ErrorCodes.CredentialOffer.generalError(),
                logLevel = LogLevel.DYNATRACE,
                throwable = throwable,
            )
        )
    }
}

sealed interface GetCredentialOfferFlowError : CredentialOfferError
sealed interface AcceptCredentialError : CredentialOfferError

internal fun CredentialWithDisplaysRepositoryError.toGetCredentialOfferFlowError(): GetCredentialOfferFlowError =
    when (this) {
        is SsiError.General -> mapTo(CredentialOfferError::General)
    }

internal fun MapToCredentialDisplayDataError.toGetCredentialOfferFlowError(): GetCredentialOfferFlowError = when (this) {
    is CredentialError.General -> mapTo(CredentialOfferError::General)
}

internal fun VerifiableCredentialRepositoryError.toAcceptCredentialError(): AcceptCredentialError = when (this) {
    is SsiError.General -> mapTo(CredentialOfferError::General)
}
