package ch.admin.foitt.openid4vc.domain.model.jwt

import ch.admin.foitt.errorhandling.domain.model.AppError
import ch.admin.foitt.errorhandling.domain.model.ErrorCode
import ch.admin.foitt.errorhandling.domain.model.ErrorCodes
import ch.admin.foitt.errorhandling.domain.model.ErrorOccurrence
import ch.admin.foitt.errorhandling.domain.model.LogLevel
import ch.admin.foitt.errorhandling.domain.model.mapTo
import ch.admin.foitt.openid4vc.domain.model.ResolveDidError

interface JwtError : AppError {
    data class InvalidDid(override val errorOccurrence: ErrorOccurrence) :
        ValidateJwtError,
        VerifyJwtSignatureFromDidError,
        ResolvePublicKeyError

    data class InvalidJwt(override val errorOccurrence: ErrorOccurrence) :
        ValidateJwtError,
        VerifyJwtSignatureError,
        VerifyJwtSignatureFromDidError,
        ResolvePublicKeyError

    data class DidDocumentDeactivated(override val errorOccurrence: ErrorOccurrence) :
        ValidateJwtError,
        VerifyJwtSignatureFromDidError,
        ResolvePublicKeyError

    data class IssuerValidationFailed(override val errorOccurrence: ErrorOccurrence) :
        ValidateJwtError,
        VerifyJwtSignatureFromDidError,
        ResolvePublicKeyError

    data class NetworkError(override val errorOccurrence: ErrorOccurrence) :
        ValidateJwtError,
        VerifyJwtSignatureFromDidError,
        ResolvePublicKeyError

    data class General(override val errorOccurrence: ErrorOccurrence) :
        ValidateJwtError,
        VerifyJwtSignatureError,
        VerifyJwtSignatureFromDidError,
        ResolvePublicKeyError

    companion object {
        fun createInvalidDidError(throwable: Throwable?) = InvalidDid(
            ErrorOccurrence(
                errorCode = ErrorCodes.OIDJwt.invalidDidError(),
                logLevel = LogLevel.DYNATRACE,
                throwable = throwable,
            )
        )
        fun createNotYetValidError() = invalidJwtError(ErrorCodes.OIDJwt.notYetValidError())

        fun createExpiredError() = invalidJwtError(ErrorCodes.OIDJwt.expiredError())

        fun createIssuedInFutureError() = invalidJwtError(ErrorCodes.OIDJwt.issuedInFutureError())

        fun createMissingKeyIdError() = invalidJwtError(ErrorCodes.OIDJwt.missingKeyIdError())

        fun createInvalidPublicKeyError(throwable: Throwable?) = invalidJwtError(
            errorCode = ErrorCodes.OIDJwt.invalidPublicKeyError(),
            throwable = throwable,
        )

        fun createInvalidSignatureError() = invalidJwtError(ErrorCodes.OIDJwt.invalidSignatureError())

        fun createDidDocumentDeactivatedError() = DidDocumentDeactivated(
            ErrorOccurrence(
                errorCode = ErrorCodes.OIDJwt.didDocumentDeactivatedError(),
                logLevel = LogLevel.DYNATRACE,
            )
        )

        fun createGeneralError(throwable: Throwable? = null) = General(
            ErrorOccurrence(
                errorCode = ErrorCodes.OIDJwt.generalError(),
                logLevel = LogLevel.DYNATRACE,
                throwable = throwable,
            )
        )

        private fun invalidJwtError(errorCode: ErrorCode, throwable: Throwable? = null) = InvalidJwt(
            ErrorOccurrence(
                errorCode = errorCode,
                logLevel = LogLevel.DYNATRACE,
                throwable = throwable,
            )
        )
    }
}

sealed interface ValidateJwtError : JwtError
sealed interface VerifyJwtSignatureError : JwtError
sealed interface VerifyJwtSignatureFromDidError : JwtError
sealed interface ResolvePublicKeyError : JwtError

internal fun Throwable.toVerifyJwtSignatureError(): VerifyJwtSignatureError = JwtError.createGeneralError(this)

internal fun ResolvePublicKeyError.toVerifyJwtSignatureFromDidError(): VerifyJwtSignatureFromDidError = when (this) {
    is JwtError.InvalidDid -> this.mapTo(JwtError::InvalidDid)
    is JwtError.InvalidJwt -> this.mapTo(JwtError::InvalidJwt)
    is JwtError.NetworkError -> this.mapTo(JwtError::NetworkError)
    is JwtError.DidDocumentDeactivated -> this.mapTo(JwtError::DidDocumentDeactivated)
    is JwtError.IssuerValidationFailed -> this.mapTo(JwtError::IssuerValidationFailed)
    is JwtError.General -> this.mapTo(JwtError::General)
}

internal fun VerifyJwtSignatureError.toVerifyJwtSignatureFromDidError(): VerifyJwtSignatureFromDidError = when (this) {
    is JwtError.InvalidJwt -> this.mapTo(JwtError::InvalidJwt)
    is JwtError.General -> this.mapTo(JwtError::General)
}

internal fun VerifyJwtSignatureFromDidError.toValidateJwtError(): ValidateJwtError = when (this) {
    is JwtError.InvalidDid -> this.mapTo(JwtError::InvalidDid)
    is JwtError.DidDocumentDeactivated -> this.mapTo(JwtError::DidDocumentDeactivated)
    is JwtError.NetworkError -> this.mapTo(JwtError::NetworkError)
    is JwtError.General -> this.mapTo(JwtError::General)
    is JwtError.InvalidJwt -> this.mapTo(JwtError::InvalidJwt)
    is JwtError.IssuerValidationFailed -> this.mapTo(JwtError::IssuerValidationFailed)
}

internal fun ResolveDidError.toResolvePublicKeyError(): ResolvePublicKeyError = when (this) {
    is ResolveDidError.ValidationError -> this.mapTo(JwtError::IssuerValidationFailed)
    is ResolveDidError.NetworkError -> this.mapTo(JwtError::NetworkError)
    is ResolveDidError.General -> this.mapTo(JwtError::General)
}
