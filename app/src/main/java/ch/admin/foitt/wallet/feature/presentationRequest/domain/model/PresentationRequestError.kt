@file:Suppress("TooManyFunctions")

package ch.admin.foitt.wallet.feature.presentationRequest.domain.model

import ch.admin.foitt.errorhandling.domain.model.AppError
import ch.admin.foitt.errorhandling.domain.model.ErrorCodes
import ch.admin.foitt.errorhandling.domain.model.ErrorOccurrence
import ch.admin.foitt.errorhandling.domain.model.LogLevel
import ch.admin.foitt.errorhandling.domain.model.mapTo
import ch.admin.foitt.openid4vc.domain.model.presentationRequest.GetAuthorizationResponseConfigError
import ch.admin.foitt.openid4vc.domain.model.presentationRequest.SubmitAnyCredentialPresentationError
import ch.admin.foitt.wallet.platform.credential.domain.model.AnyCredentialError
import ch.admin.foitt.wallet.platform.credential.domain.model.CredentialError
import ch.admin.foitt.wallet.platform.credential.domain.model.MapToCredentialDisplayDataError
import ch.admin.foitt.wallet.platform.credentialPresentation.domain.model.ProximitySubmissionError
import ch.admin.foitt.wallet.platform.ssi.domain.model.BundleItemRepositoryError
import ch.admin.foitt.wallet.platform.ssi.domain.model.CredentialWithDisplaysRepositoryError
import ch.admin.foitt.wallet.platform.ssi.domain.model.CredentialWithKeyBindingRepositoryError
import ch.admin.foitt.wallet.platform.ssi.domain.model.GetCredentialDisplayError
import ch.admin.foitt.wallet.platform.ssi.domain.model.GetCredentialsWithDetailsFlowError
import ch.admin.foitt.wallet.platform.ssi.domain.model.SsiError
import ch.admin.foitt.wallet.platform.ssi.domain.model.VerifiableCredentialRepositoryError
import ch.admin.foitt.openid4vc.domain.model.presentationRequest.PresentationRequestError as OpenIdPresentationRequestError

interface PresentationRequestError : AppError {
    data class InvalidCredentialError(override val errorOccurrence: ErrorOccurrence) : SubmitPresentationError
    data class InvalidUrl(override val errorOccurrence: ErrorOccurrence) : SubmitPresentationError
    data class NetworkError(override val errorOccurrence: ErrorOccurrence) : SubmitPresentationError
    data class General(override val errorOccurrence: ErrorOccurrence) :
        SubmitPresentationError,
        GetPresentationRequestFlowError,
        GetPresentationRequestCredentialListFlowError

    companion object {
        fun createGeneralError(throwable: Throwable?) = General(
            errorOccurrence = ErrorOccurrence(
                errorCode = ErrorCodes.OIDPresentationRequest.generalError(),
                logLevel = LogLevel.DYNATRACE,
                throwable = throwable,
            )
        )

        fun createGeneralError(message: String?) = General(
            errorOccurrence = ErrorOccurrence(
                errorCode = ErrorCodes.OIDPresentationRequest.generalError(),
                logLevel = LogLevel.DYNATRACE,
                details = message,
            )
        )
    }
}

sealed interface SubmitPresentationError : PresentationRequestError
sealed interface GetPresentationRequestFlowError : PresentationRequestError
sealed interface GetPresentationRequestCredentialListFlowError : PresentationRequestError

fun SubmitAnyCredentialPresentationError.toSubmitPresentationError(): SubmitPresentationError = when (this) {
    is OpenIdPresentationRequestError.NetworkError -> mapTo(PresentationRequestError::NetworkError)
    is OpenIdPresentationRequestError.InvalidCredentialError -> mapTo(PresentationRequestError::InvalidCredentialError)
    is OpenIdPresentationRequestError.General -> mapTo(PresentationRequestError::General)
}

fun ProximitySubmissionError.toSubmitPresentationError(): SubmitPresentationError = when (this) {
    is ProximitySubmissionError.Failed,
    is ProximitySubmissionError.UnexpectedTermination -> mapTo(PresentationRequestError::General)
}

fun CredentialWithDisplaysRepositoryError.toGetPresentationRequestFlowError():
    GetPresentationRequestFlowError = when (this) {
    is SsiError.General -> mapTo(PresentationRequestError::General)
}

fun GetCredentialDisplayError.toGetPresentationRequestFlowError(): GetPresentationRequestFlowError = when (this) {
    is SsiError.General -> mapTo(PresentationRequestError::General)
}

fun GetCredentialsWithDetailsFlowError.toGetPresentationRequestCredentialListFlowError():
    GetPresentationRequestCredentialListFlowError = when (this) {
    is SsiError.General -> mapTo(PresentationRequestError::General)
}

fun MapToCredentialDisplayDataError.toGetPresentationRequestFlowError(): GetPresentationRequestFlowError = when (this) {
    is CredentialError.General -> mapTo(PresentationRequestError::General)
}

internal fun GetAuthorizationResponseConfigError.toSubmitPresentationError(): SubmitPresentationError = when (this) {
    is OpenIdPresentationRequestError.General,
    is OpenIdPresentationRequestError.ValidationError -> mapTo(PresentationRequestError::General)
}

fun AnyCredentialError.toSubmitPresentationError(): SubmitPresentationError = when (this) {
    is CredentialError.General -> mapTo(PresentationRequestError::General)
}

fun BundleItemRepositoryError.toSubmitPresentationError(): SubmitPresentationError = when (this) {
    is SsiError.General -> mapTo(PresentationRequestError::General)
}

fun CredentialWithKeyBindingRepositoryError.toSubmitPresentationError(): SubmitPresentationError = when (this) {
    is SsiError.General -> mapTo(PresentationRequestError::General)
}

fun VerifiableCredentialRepositoryError.toSubmitPresentationError(): SubmitPresentationError = when (this) {
    is SsiError.General -> mapTo(PresentationRequestError::General)
}
