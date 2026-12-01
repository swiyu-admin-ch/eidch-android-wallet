@file:Suppress("TooManyFunctions")

package ch.admin.foitt.openid4vc.domain.model.presentationRequest

import ch.admin.foitt.errorhandling.domain.model.AppError
import ch.admin.foitt.errorhandling.domain.model.ErrorCode
import ch.admin.foitt.errorhandling.domain.model.ErrorCodes
import ch.admin.foitt.errorhandling.domain.model.ErrorOccurrence
import ch.admin.foitt.errorhandling.domain.model.LogLevel
import ch.admin.foitt.errorhandling.domain.model.mapTo
import ch.admin.foitt.openid4vc.domain.model.jwe.CreateJWEError
import ch.admin.foitt.openid4vc.domain.model.jwe.JWEError
import ch.admin.foitt.openid4vc.domain.model.keyBinding.GetKeyPairForKeyBindingError
import ch.admin.foitt.openid4vc.domain.model.keyBinding.KeyBindingError
import ch.admin.foitt.openid4vc.utils.JsonError
import ch.admin.foitt.openid4vc.utils.JsonParsingError

interface PresentationRequestError : AppError {
    data class NetworkError(override val errorOccurrence: ErrorOccurrence) :
        FetchPresentationRequestError,
        SubmitAnyCredentialPresentationError,
        DeclinePresentationError

    data class InvalidCredentialError(override val errorOccurrence: ErrorOccurrence) : SubmitAnyCredentialPresentationError
    data class InvalidKeyPairError(override val errorOccurrence: ErrorOccurrence) : CreateVcSdJwtVerifiablePresentationError

    data class ValidationError(override val errorOccurrence: ErrorOccurrence) :
        CreateAnyVerifiablePresentationError,
        CreateVcSdJwtVerifiablePresentationError,
        DeclinePresentationError,
        GetAuthorizationResponseConfigError

    data class General(override val errorOccurrence: ErrorOccurrence) :
        FetchPresentationRequestError,
        SubmitAnyCredentialPresentationError,
        CreateAnyVerifiablePresentationError,
        CreateVcSdJwtVerifiablePresentationError,
        DeclinePresentationError,
        GetAuthorizationResponseConfigError

    companion object {
        fun createNetworkError(throwable: Throwable) = NetworkError(
            errorOccurrence = ErrorOccurrence(
                errorCode = ErrorCodes.OIDPresentationRequest.networkError(),
                logLevel = LogLevel.DYNATRACE,
                throwable = throwable,
            )
        )

        fun createMissingResponseUrlError() = validationError(ErrorCodes.OIDPresentationRequest.missingResponseUrlError())

        fun createMissingDcqlQueryIdError() = validationError(ErrorCodes.OIDPresentationRequest.missingDcqlQueryIdError())

        fun createUnsupportedResponseModeError() = validationError(ErrorCodes.OIDPresentationRequest.unsupportedResponseModeError())

        fun createMissingEncryptionJwkError() = validationError(ErrorCodes.OIDPresentationRequest.missingEncryptionJwkError())

        fun createUnsupportedResponseEncryptionError() = validationError(
            errorCode = ErrorCodes.OIDPresentationRequest.unsupportedResponseEncryptionError(),
        )

        fun createMissingCnfJwkError() = validationError(ErrorCodes.OIDPresentationRequest.missingCnfJwkError())

        fun createUnsupportedCredentialFormatError() = validationError(ErrorCodes.OIDPresentationRequest.unsupportedCredentialFormatError())

        fun createGeneralError(throwable: Throwable) = General(
            errorOccurrence = ErrorOccurrence(
                errorCode = ErrorCodes.OIDPresentationRequest.generalError(),
                logLevel = LogLevel.DYNATRACE,
                throwable = throwable,
            )
        )

        private fun validationError(errorCode: ErrorCode) = ValidationError(
            ErrorOccurrence(
                errorCode = errorCode,
                logLevel = LogLevel.DYNATRACE,
            )
        )
    }
}

sealed interface FetchPresentationRequestError : PresentationRequestError
sealed interface SubmitAnyCredentialPresentationError : PresentationRequestError
internal sealed interface CreateAnyVerifiablePresentationError : PresentationRequestError
internal sealed interface CreateVcSdJwtVerifiablePresentationError : PresentationRequestError
sealed interface DeclinePresentationError : PresentationRequestError

sealed interface GetAuthorizationResponseConfigError : PresentationRequestError

internal fun CreateVcSdJwtVerifiablePresentationError.toCreateAnyVerifiablePresentationError(): CreateAnyVerifiablePresentationError =
    when (this) {
        is PresentationRequestError.InvalidKeyPairError,
        is PresentationRequestError.General -> this.mapTo(PresentationRequestError::General)
        is PresentationRequestError.ValidationError -> this.mapTo(PresentationRequestError::ValidationError)
    }

internal fun GetKeyPairForKeyBindingError.toCreateVcSdJwtVerifiablePresentationError(): CreateVcSdJwtVerifiablePresentationError =
    when (this) {
        is KeyBindingError.SoftwareKeyNotFound -> this.mapTo(PresentationRequestError::InvalidKeyPairError)
        is KeyBindingError.HardwareKeyNotFound,
        is KeyBindingError.General -> this.mapTo(PresentationRequestError::General)
    }

internal fun Throwable.toSubmitAnyCredentialPresentationError(): SubmitAnyCredentialPresentationError {
    return PresentationRequestError.createGeneralError(this)
}

internal fun Throwable.toCreateVcSdJwtVerifiablePresentationError(): CreateVcSdJwtVerifiablePresentationError {
    return PresentationRequestError.createGeneralError(this)
}

internal fun JsonParsingError.toCreateVcSdJwtVerifiablePresentationError(): CreateVcSdJwtVerifiablePresentationError = when (this) {
    is JsonError.General -> this.mapTo(PresentationRequestError::General)
}

internal fun JsonParsingError.toGetPresentationRequestConfigError(): GetAuthorizationResponseConfigError = when (this) {
    is JsonError.General -> this.mapTo(PresentationRequestError::General)
}

internal fun CreateJWEError.toGetPresentationRequestConfigError(): GetAuthorizationResponseConfigError = when (this) {
    is JWEError.General -> this.mapTo(PresentationRequestError::General)
}

internal fun CreateAnyVerifiablePresentationError.toGetAuthorizationResponseConfigError(): GetAuthorizationResponseConfigError =
    when (this) {
        is PresentationRequestError.General -> this.mapTo(PresentationRequestError::General)
        is PresentationRequestError.ValidationError -> this.mapTo(PresentationRequestError::ValidationError)
    }

internal fun JsonParsingError.toSubmitAnyCredentialPresentationError(): SubmitAnyCredentialPresentationError = when (this) {
    is JsonError.General -> this.mapTo(PresentationRequestError::General)
}

internal fun Throwable.toFetchPresentationRequestError(): FetchPresentationRequestError {
    return PresentationRequestError.createGeneralError(this)
}
