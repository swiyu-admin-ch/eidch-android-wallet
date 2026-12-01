@file:Suppress("TooManyFunctions")

package ch.admin.foitt.wallet.platform.appAttestation.domain.model

import ch.admin.foitt.errorhandling.domain.model.AppError
import ch.admin.foitt.errorhandling.domain.model.ErrorCode
import ch.admin.foitt.errorhandling.domain.model.ErrorCodes
import ch.admin.foitt.errorhandling.domain.model.ErrorOccurrence
import ch.admin.foitt.errorhandling.domain.model.LogLevel
import ch.admin.foitt.errorhandling.domain.model.mapTo
import ch.admin.foitt.openid4vc.domain.model.GetKeyPairError
import ch.admin.foitt.openid4vc.domain.model.jwk.CreateJwkError
import ch.admin.foitt.openid4vc.domain.model.jwk.JwkError
import ch.admin.foitt.openid4vc.domain.model.jwt.JwtError
import ch.admin.foitt.openid4vc.domain.model.jwt.ValidateJwtError
import ch.admin.foitt.wallet.platform.keyPairGenerator.domain.model.CreateJWSKeyPairError
import ch.admin.foitt.wallet.platform.keyPairGenerator.domain.model.KeyPairError
import io.ktor.client.network.sockets.SocketTimeoutException
import io.ktor.client.plugins.ResponseException
import io.ktor.http.HttpStatusCode
import timber.log.Timber
import java.io.IOException
import ch.admin.foitt.openid4vc.domain.model.KeyPairError as OIDKeyPairError

interface AttestationError : AppError {
    data class IncompatibleDeviceKeyStorage(override val errorOccurrence: ErrorOccurrence) : RequestKeyAttestationError

    data class UnsupportedKeyStorageSecurityLevel(override val errorOccurrence: ErrorOccurrence) : RequestKeyAttestationError

    data class ValidationError(override val errorOccurrence: ErrorOccurrence) :
        RequestClientAttestationError,
        ValidateClientAttestationError,
        AppAttestationRepositoryError,
        RequestKeyAttestationError,
        ValidateKeyAttestationError

    data class NetworkError(override val errorOccurrence: ErrorOccurrence) :
        RequestClientAttestationError,
        AppAttestationRepositoryError,
        RequestKeyAttestationError,
        ValidateKeyAttestationError,
        ValidateClientAttestationError

    data class SocketTimeoutError(override val errorOccurrence: ErrorOccurrence) :
        AppAttestationRepositoryError,
        RequestKeyAttestationError,
        RequestClientAttestationError

    data class General(override val errorOccurrence: ErrorOccurrence) :
        RequestClientAttestationError,
        AppAttestationRepositoryError,
        ClientAttestationRepositoryError,
        ValidateClientAttestationError,
        RequestKeyAttestationError,
        ValidateKeyAttestationError,
        GenerateProofOfPossessionError,
        GetAttestationUrlFromDidError

    companion object {
        fun createInvalidJwtError(throwable: Throwable?) = validationError(ErrorCodes.Attestation.invalidJwtError(), throwable = throwable)

        fun createMissingKeyIdError() = validationError(ErrorCodes.Attestation.missingKeyIdError())

        fun createInvalidKeyIdError(throwable: Throwable?) = validationError(
            errorCode = ErrorCodes.Attestation.invalidKeyIdError(),
            throwable = throwable,
        )

        fun createUntrustedDidError() = validationError(ErrorCodes.Attestation.untrustedDidError())

        fun createUnsupportedTypeError() = validationError(ErrorCodes.Attestation.unsupportedTypeError())

        fun createUnsupportedAlgorithmError() = validationError(ErrorCodes.Attestation.unsupportedAlgorithmError())

        fun createMissingIssuedAtError() = validationError(ErrorCodes.Attestation.missingIssuedAtError())

        fun createMissingExpirationError() = validationError(ErrorCodes.Attestation.missingExpirationError())

        fun createMissingNotBeforeError() = validationError(ErrorCodes.Attestation.missingNotBeforeError())

        fun createInvalidWalletNameError() = validationError(ErrorCodes.Attestation.invalidWalletNameError())

        fun createMissingConfirmationKeyError() = validationError(ErrorCodes.Attestation.missingConfirmationKeyError())

        fun createMissingAttestedKeyError() = validationError(ErrorCodes.Attestation.missingAttestedKeyError())

        fun createInvalidAttestedJwkError() = validationError(ErrorCodes.Attestation.invalidAttestedJwkError())

        fun createAttestedKeyMismatchError() = validationError(ErrorCodes.Attestation.attestedKeyMismatchError())

        fun createSubjectKeyMismatchError() = validationError(ErrorCodes.Attestation.subjectKeyMismatchError())

        fun createMissingKeyStorageError() = validationError(ErrorCodes.Attestation.missingKeyStorageError())

        fun createUnsupportedKeyStorageError() = validationError(ErrorCodes.Attestation.unsupportedKeyStorageError())

        fun createInvalidKeyStorageError(throwable: Throwable?) = validationError(
            errorCode = ErrorCodes.Attestation.invalidKeyStorageError(),
            throwable = throwable,
        )

        fun createBatchSizeMismatchError(receivedAmount: Int, requestedAmount: Int) = validationError(
            errorCode = ErrorCodes.Attestation.batchSizeMismatchError(),
            details = "Batch key attestation returned $receivedAmount of $requestedAmount keys",
        )

        fun createBatchIdMismatchError() = validationError(ErrorCodes.Attestation.batchIdMismatchError())

        fun createNetworkErrorError(throwable: Throwable?) = NetworkError(
            ErrorOccurrence(
                errorCode = ErrorCodes.Attestation.networkError(),
                logLevel = LogLevel.DYNATRACE,
                throwable = throwable,
            )
        )

        fun createSocketTimeoutError(throwable: Throwable?) = SocketTimeoutError(
            ErrorOccurrence(
                errorCode = ErrorCodes.Attestation.socketTimeoutError(),
                logLevel = LogLevel.DYNATRACE,
                throwable = throwable,
            )
        )

        fun createServiceDeactivatedError(throwable: Throwable?) = SocketTimeoutError(
            ErrorOccurrence(
                errorCode = ErrorCodes.Attestation.serviceDeactivatedError(),
                logLevel = LogLevel.DYNATRACE,
                throwable = throwable,
            )
        )

        fun createServiceUnavailableError(throwable: Throwable?) = SocketTimeoutError(
            ErrorOccurrence(
                errorCode = ErrorCodes.Attestation.serviceUnavailableError(),
                logLevel = LogLevel.DYNATRACE,
                throwable = throwable,
            )
        )

        fun createGeneralError(throwable: Throwable?, details: String? = null) = General(
            ErrorOccurrence(
                errorCode = ErrorCodes.Attestation.generalError(),
                logLevel = LogLevel.DYNATRACE,
                throwable = throwable,
                details = details,
            )
        )

        private fun validationError(errorCode: ErrorCode, throwable: Throwable? = null, details: String? = null) =
            ValidationError(
                ErrorOccurrence(
                    errorCode = errorCode,
                    logLevel = LogLevel.DYNATRACE,
                    throwable = throwable,
                    details = details,
                )
            )
    }
}

sealed interface AppAttestationRepositoryError : AttestationError
sealed interface ClientAttestationRepositoryError : AttestationError
sealed interface RequestClientAttestationError : AttestationError
sealed interface ValidateClientAttestationError : AttestationError
sealed interface RequestKeyAttestationError : AttestationError
sealed interface ValidateKeyAttestationError : AttestationError
sealed interface GenerateProofOfPossessionError : AttestationError
sealed interface GetAttestationUrlFromDidError : AttestationError

internal fun Throwable.toAppAttestationRepositoryError(message: String): AppAttestationRepositoryError {
    Timber.e(t = this, message = message)
    return when (this) {
        is ResponseException -> this.toAppAttestationRepositoryError()
        is SocketTimeoutException -> AttestationError.createSocketTimeoutError(this)
        is IOException -> AttestationError.createNetworkErrorError(this)
        else -> AttestationError.createGeneralError(this)
    }
}

private fun ResponseException.toAppAttestationRepositoryError(): AppAttestationRepositoryError {
    return when (this.response.status) {
        HttpStatusCode(418, "Temporary Deactivated") -> AttestationError.createServiceDeactivatedError(this)
        HttpStatusCode.ServiceUnavailable -> AttestationError.createServiceUnavailableError(this)
        else -> AttestationError.createGeneralError(this)
    }
}

internal fun Throwable.toClientAttestationRepositoryError(message: String): ClientAttestationRepositoryError {
    Timber.e(t = this, message = message)
    return AttestationError.createGeneralError(this)
}

internal fun Throwable.toRequestClientAttestationError(message: String): RequestClientAttestationError {
    Timber.e(t = this, message = message)
    return AttestationError.createGeneralError(this)
}

internal fun Throwable.toRequestKeyAttestationError(details: String): RequestKeyAttestationError {
    return AttestationError.createGeneralError(throwable = this, details = details)
}

internal fun Throwable.toGenerateProofOfPossessionError(message: String): GenerateProofOfPossessionError {
    Timber.e(t = this, message = message)
    return AttestationError.createGeneralError(this)
}

internal fun GetKeyPairError.toGenerateProofOfPossessionError(): GenerateProofOfPossessionError = when (this) {
    is OIDKeyPairError.NotFound,
    is OIDKeyPairError.General -> mapTo(AttestationError::General)
}

internal fun ValidateClientAttestationError.toRequestClientAttestationError(): RequestClientAttestationError = when (this) {
    is AttestationError.ValidationError -> mapTo(AttestationError::ValidationError)
    is AttestationError.NetworkError -> mapTo(AttestationError::NetworkError)
    is AttestationError.General -> mapTo(AttestationError::General)
}

internal fun AppAttestationRepositoryError.toRequestClientAttestationError(): RequestClientAttestationError = when (this) {
    is AttestationError.SocketTimeoutError -> mapTo(AttestationError::SocketTimeoutError)
    is AttestationError.NetworkError -> mapTo(AttestationError::NetworkError)
    is AttestationError.ValidationError -> mapTo(AttestationError::ValidationError)
    is AttestationError.General -> mapTo(AttestationError::General)
}

internal fun ClientAttestationRepositoryError.toRequestClientAttestationError(): RequestClientAttestationError = when (this) {
    is AttestationError.General -> mapTo(AttestationError::General)
}

internal fun CreateJWSKeyPairError.toRequestClientAttestationError(): RequestClientAttestationError = when (this) {
    is KeyPairError.IncompatibleDeviceProofKeyStorage,
    is KeyPairError.UnsupportedProofKeyStorageSecurityLevel,
    is KeyPairError.General -> mapTo(AttestationError::General)
}

internal fun CreateJwkError.toRequestClientAttestationError(): RequestClientAttestationError = when (this) {
    is JwkError.General,
    is JwkError.UnsupportedCryptographicSuite -> mapTo(AttestationError::General)
}

internal fun GetAttestationUrlFromDidError.toRequestKeyAttestationError(): RequestKeyAttestationError = when (this) {
    is AttestationError.General -> mapTo(AttestationError::General)
}

internal fun ValidateKeyAttestationError.toRequestKeyAttestationError(): RequestKeyAttestationError = when (this) {
    is AttestationError.NetworkError -> mapTo(AttestationError::NetworkError)
    is AttestationError.General -> mapTo(AttestationError::General)
    is AttestationError.ValidationError -> mapTo(AttestationError::ValidationError)
}

internal fun AppAttestationRepositoryError.toRequestKeyAttestationError(): RequestKeyAttestationError = when (this) {
    is AttestationError.SocketTimeoutError -> mapTo(AttestationError::SocketTimeoutError)
    is AttestationError.NetworkError -> mapTo(AttestationError::NetworkError)
    is AttestationError.ValidationError -> mapTo(AttestationError::ValidationError)
    is AttestationError.General -> mapTo(AttestationError::General)
}

internal fun CreateJWSKeyPairError.toRequestKeyAttestationError(): RequestKeyAttestationError = when (this) {
    is KeyPairError.IncompatibleDeviceProofKeyStorage -> mapTo(AttestationError::IncompatibleDeviceKeyStorage)
    is KeyPairError.UnsupportedProofKeyStorageSecurityLevel -> mapTo(AttestationError::UnsupportedKeyStorageSecurityLevel)
    is KeyPairError.General -> mapTo(AttestationError::General)
}

internal fun CreateJwkError.toRequestKeyAttestationError(): RequestKeyAttestationError = when (this) {
    is JwkError.General,
    is JwkError.UnsupportedCryptographicSuite -> mapTo(AttestationError::General)
}

fun Throwable.toAttestationError(): AttestationError.General {
    Timber.w(t = this)
    return AttestationError.createGeneralError(this)
}

fun ValidateJwtError.toValidateKeyAttestationError(): ValidateKeyAttestationError = when (this) {
    is JwtError.DidDocumentDeactivated,
    is JwtError.InvalidDid,
    is JwtError.InvalidJwt,
    is JwtError.IssuerValidationFailed -> mapTo(AttestationError::ValidationError)
    is JwtError.NetworkError -> mapTo(AttestationError::NetworkError)
    is JwtError.General -> mapTo(AttestationError::General)
}

fun ValidateJwtError.toValidateClientAttestationError(): ValidateClientAttestationError = when (this) {
    is JwtError.DidDocumentDeactivated,
    is JwtError.InvalidDid,
    is JwtError.InvalidJwt,
    is JwtError.IssuerValidationFailed -> mapTo(AttestationError::ValidationError)
    is JwtError.NetworkError -> mapTo(AttestationError::NetworkError)
    is JwtError.General -> mapTo(AttestationError::General)
}
