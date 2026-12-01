@file:Suppress("TooManyFunctions")

package ch.admin.foitt.openid4vc.domain.model.vcSdJwt

import ch.admin.foitt.errorhandling.domain.model.AppError
import ch.admin.foitt.errorhandling.domain.model.ErrorCodes
import ch.admin.foitt.errorhandling.domain.model.ErrorOccurrence
import ch.admin.foitt.errorhandling.domain.model.LogLevel
import ch.admin.foitt.errorhandling.domain.model.mapTo
import ch.admin.foitt.openid4vc.domain.model.jwt.JwtError
import ch.admin.foitt.openid4vc.domain.model.jwt.VerifyJwtSignatureError
import ch.admin.foitt.openid4vc.domain.model.jwt.VerifyJwtSignatureFromDidError
import ch.admin.foitt.openid4vc.utils.JsonError
import ch.admin.foitt.openid4vc.utils.JsonParsingError

interface VcSdJwtError : AppError {
    data class InvalidDid(override val errorOccurrence: ErrorOccurrence) :
        VerifyRequestObjectSignatureError,
        VerifyJwtError,
        VerifyVcSdJwtSignatureError
    data class IssuerValidationFailed(override val errorOccurrence: ErrorOccurrence) :
        VerifyRequestObjectSignatureError,
        VerifyJwtError,
        VerifyVcSdJwtSignatureError

    data class InvalidJwt(override val errorOccurrence: ErrorOccurrence) :
        VerifyRequestObjectSignatureError,
        VerifyJwtError,
        VerifyVcSdJwtSignatureError

    data class DidDocumentDeactivated(override val errorOccurrence: ErrorOccurrence) :
        VerifyRequestObjectSignatureError,
        VerifyJwtError,
        VerifyVcSdJwtSignatureError

    data class NetworkError(override val errorOccurrence: ErrorOccurrence) :
        VerifyRequestObjectSignatureError,
        VerifyJwtError,
        VerifyVcSdJwtSignatureError
    data class InvalidRequestObject(override val errorOccurrence: ErrorOccurrence) : VerifyRequestObjectSignatureError

    data class InvalidVcSdJwt(override val errorOccurrence: ErrorOccurrence) : VerifyVcSdJwtSignatureError

    data class BatchConsistencyValidationFailed(override val errorOccurrence: ErrorOccurrence) : VerifyVcSdJwtBatchConsistencyError

    data class UnverifiedVerifier(override val errorOccurrence: ErrorOccurrence) : VerifyRequestObjectSignatureError

    data class ValidationError(override val errorOccurrence: ErrorOccurrence) : VerifyRequestObjectSignatureError

    data class General(override val errorOccurrence: ErrorOccurrence) :
        VerifyRequestObjectSignatureError,
        VerifyJwtError,
        VerifyVcSdJwtSignatureError

    companion object {
        fun createMissingAttestationJwtError() = InvalidJwt(
            ErrorOccurrence(
                errorCode = ErrorCodes.OIDVcSdJwt.missingAttestationJwtError(),
                logLevel = LogLevel.DYNATRACE,
            )
        )

        fun createMissingConfirmationKeyError(throwable: Throwable?) = InvalidJwt(
            ErrorOccurrence(
                errorCode = ErrorCodes.OIDVcSdJwt.missingConfirmationKeyError(),
                logLevel = LogLevel.DYNATRACE,
                throwable = throwable,
            )
        )

        fun createInvalidRequestObjectError() = InvalidRequestObject(
            ErrorOccurrence(
                errorCode = ErrorCodes.OIDVcSdJwt.invalidRequestObjectError(),
                logLevel = LogLevel.DYNATRACE,
            )
        )

        fun createInvalidVcSdJwtError(throwable: Throwable?) = InvalidVcSdJwt(
            ErrorOccurrence(
                errorCode = ErrorCodes.OIDVcSdJwt.invalidVcSdJwtError(),
                logLevel = LogLevel.DYNATRACE,
                throwable = throwable,
            )
        )

        fun createBatchConsistencyValidationFailedError() = BatchConsistencyValidationFailed(
            ErrorOccurrence(
                errorCode = ErrorCodes.OIDVcSdJwt.batchConsistencyError(),
                logLevel = LogLevel.DYNATRACE,
            )
        )

        fun createUnverifiedVerifierError() = UnverifiedVerifier(
            ErrorOccurrence(
                errorCode = ErrorCodes.OIDVcSdJwt.unverifiedVerifierError(),
                logLevel = LogLevel.DYNATRACE,
            )
        )

        fun createMissingAttestationSubjectError() = ValidationError(
            ErrorOccurrence(
                errorCode = ErrorCodes.OIDVcSdJwt.missingAttestationSubjectError(),
                logLevel = LogLevel.DYNATRACE,
            )
        )

        fun createAttestationSubjectMismatchError() = ValidationError(
            ErrorOccurrence(
                errorCode = ErrorCodes.OIDVcSdJwt.attestationSubjectMismatchError(),
                logLevel = LogLevel.DYNATRACE,
            )
        )

        fun createInvalidAttestationValidityError() = ValidationError(
            ErrorOccurrence(
                errorCode = ErrorCodes.OIDVcSdJwt.invalidAttestationValidityError(),
                logLevel = LogLevel.DYNATRACE,
            )
        )

        fun createInvalidAttestationTypeError() = ValidationError(
            ErrorOccurrence(
                errorCode = ErrorCodes.OIDVcSdJwt.invalidAttestationTypeError(),
                logLevel = LogLevel.DYNATRACE,
            )
        )

        fun createMissingRequestObjectKeyIdError() = ValidationError(
            ErrorOccurrence(
                errorCode = ErrorCodes.OIDVcSdJwt.missingRequestObjectKeyIdError(),
                logLevel = LogLevel.DYNATRACE,
            )
        )

        fun createGeneralError(throwable: Throwable?) = General(
            ErrorOccurrence(
                errorCode = ErrorCodes.OIDVcSdJwt.generalError(),
                logLevel = LogLevel.DYNATRACE,
                throwable = throwable,
            )
        )
    }
}

sealed interface VerifyRequestObjectSignatureError : VcSdJwtError
sealed interface VerifyJwtError : VcSdJwtError
sealed interface VerifyVcSdJwtSignatureError : VcSdJwtError
sealed interface VerifyVcSdJwtBatchConsistencyError : VcSdJwtError

internal fun VerifyJwtSignatureError.toVerifyRequestObjectSignatureError(): VerifyRequestObjectSignatureError = when (this) {
    is JwtError.InvalidJwt -> mapTo(VcSdJwtError::InvalidJwt)
    is JwtError.General -> mapTo(VcSdJwtError::General)
}

internal fun VerifyJwtSignatureFromDidError.toVerifyRequestObjectSignatureError(): VerifyRequestObjectSignatureError = when (this) {
    is JwtError.InvalidDid -> mapTo(VcSdJwtError::InvalidDid)
    is JwtError.InvalidJwt -> mapTo(VcSdJwtError::InvalidJwt)
    is JwtError.IssuerValidationFailed -> mapTo(VcSdJwtError::IssuerValidationFailed)
    is JwtError.DidDocumentDeactivated -> mapTo(VcSdJwtError::DidDocumentDeactivated)
    is JwtError.NetworkError -> mapTo(VcSdJwtError::NetworkError)
    is JwtError.General -> mapTo(VcSdJwtError::General)
}

internal fun JsonParsingError.toVerifyRequestObjectSignatureError(): VerifyRequestObjectSignatureError = when (this) {
    is JsonError.General -> mapTo(VcSdJwtError::InvalidJwt)
}

internal fun Throwable.toVerifyVcSdJwtSignatureError(): VerifyVcSdJwtSignatureError =
    VcSdJwtError.createInvalidVcSdJwtError(throwable = this)

internal fun VerifyJwtSignatureFromDidError.toVerifyVcSdJwtSignatureError(): VerifyVcSdJwtSignatureError = when (this) {
    is JwtError.InvalidDid -> mapTo(VcSdJwtError::InvalidDid)
    is JwtError.InvalidJwt -> mapTo(VcSdJwtError::InvalidJwt)
    is JwtError.IssuerValidationFailed -> mapTo(VcSdJwtError::IssuerValidationFailed)
    is JwtError.DidDocumentDeactivated -> mapTo(VcSdJwtError::DidDocumentDeactivated)
    is JwtError.NetworkError -> mapTo(VcSdJwtError::NetworkError)
    is JwtError.General -> mapTo(VcSdJwtError::General)
}
