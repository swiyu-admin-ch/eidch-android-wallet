@file:Suppress("TooManyFunctions")

package ch.admin.foitt.wallet.platform.versionEnforcement.domain.model

import ch.admin.foitt.errorhandling.domain.model.AppError
import ch.admin.foitt.errorhandling.domain.model.ErrorCode
import ch.admin.foitt.errorhandling.domain.model.ErrorCodes
import ch.admin.foitt.errorhandling.domain.model.ErrorOccurrence
import ch.admin.foitt.errorhandling.domain.model.LogLevel
import ch.admin.foitt.errorhandling.domain.model.mapTo
import ch.admin.foitt.openid4vc.domain.model.jwt.JwtError
import ch.admin.foitt.openid4vc.domain.model.jwt.ResolvePublicKeyError
import ch.admin.foitt.openid4vc.domain.model.jwt.VerifyJwtSignatureError
import ch.admin.foitt.wallet.platform.utils.JsonError
import ch.admin.foitt.wallet.platform.utils.JsonParsingError
import java.io.IOException

interface VersionEnforcementError : AppError {
    data class NetworkError(override val errorOccurrence: ErrorOccurrence) : FetchVersionEnforcementError
    data class General(override val errorOccurrence: ErrorOccurrence) : FetchVersionEnforcementError
    data class SignatureValidationError(override val errorOccurrence: ErrorOccurrence) : FetchVersionEnforcementError
    data class NoSwissProfileInfo(override val errorOccurrence: ErrorOccurrence) : GetSwissProfileError

    companion object {
        fun createNetworkError(throwable: Throwable?) = NetworkError(
            ErrorOccurrence(
                errorCode = ErrorCodes.VersionEnforcement.networkError(),
                logLevel = LogLevel.DYNATRACE,
                throwable = throwable,
            )
        )

        fun createGeneralError(throwable: Throwable?) = General(
            ErrorOccurrence(
                errorCode = ErrorCodes.VersionEnforcement.generalError(),
                logLevel = LogLevel.DYNATRACE,
                throwable = throwable,
            )
        )

        fun createMissingDetachedJwsError() = signatureValidationError(ErrorCodes.VersionEnforcement.missingDetachedJwsError())

        fun createJwsNotDetachedError() = signatureValidationError(ErrorCodes.VersionEnforcement.jwsNotDetachedError())

        fun createInvalidJwsError(throwable: Throwable?) = signatureValidationError(
            errorCode = ErrorCodes.VersionEnforcement.invalidJwsError(),
            throwable = throwable,
        )

        fun createInvalidB64HeaderError() = signatureValidationError(ErrorCodes.VersionEnforcement.invalidB64HeaderError())

        fun createMissingB64CritHeaderError() = signatureValidationError(ErrorCodes.VersionEnforcement.missingB64CritHeaderError())

        fun createUnsupportedAlgorithmError() = signatureValidationError(ErrorCodes.VersionEnforcement.unsupportedAlgorithmError())

        fun createMissingKeyIdError() = signatureValidationError(ErrorCodes.VersionEnforcement.missingKeyIdError())

        fun createInvalidKeyIdError(throwable: Throwable?) = signatureValidationError(
            errorCode = ErrorCodes.VersionEnforcement.invalidKeyIdError(),
            throwable = throwable,
        )

        fun createUntrustedDidError() = signatureValidationError(ErrorCodes.VersionEnforcement.untrustedDidError())

        fun createNoSwissProfileInfoError() = NoSwissProfileInfo(
            ErrorOccurrence(
                errorCode = ErrorCodes.VersionEnforcement.noSwissProfileInfoError(),
                logLevel = LogLevel.DYNATRACE,
            )
        )

        private fun signatureValidationError(errorCode: ErrorCode, throwable: Throwable? = null) = SignatureValidationError(
            ErrorOccurrence(
                errorCode = errorCode,
                logLevel = LogLevel.DYNATRACE,
                throwable = throwable,
            )
        )
    }
}

sealed interface FetchVersionEnforcementError : VersionEnforcementError
sealed interface GetSwissProfileError : VersionEnforcementError

fun ResolvePublicKeyError.toFetchVersionEnforcementError(): FetchVersionEnforcementError = when (this) {
    is JwtError.InvalidDid,
    is JwtError.InvalidJwt,
    is JwtError.DidDocumentDeactivated,
    is JwtError.IssuerValidationFailed,
    is JwtError.NetworkError,
    is JwtError.General -> mapTo(VersionEnforcementError::SignatureValidationError)
}

fun VerifyJwtSignatureError.toFetchVersionEnforcementError(): FetchVersionEnforcementError = when (this) {
    is JwtError.InvalidJwt,
    is JwtError.General -> mapTo(VersionEnforcementError::SignatureValidationError)
}

fun JsonParsingError.toFetchVersionEnforcementError(): FetchVersionEnforcementError = when (this) {
    is JsonError.General -> mapTo(VersionEnforcementError::General)
}

internal fun Throwable.toFetchVersionEnforcementError(): FetchVersionEnforcementError {
    return when (this) {
        is IOException -> VersionEnforcementError.createNetworkError(this)
        else -> VersionEnforcementError.createGeneralError(this)
    }
}
