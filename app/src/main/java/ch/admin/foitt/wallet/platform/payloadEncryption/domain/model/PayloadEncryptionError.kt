package ch.admin.foitt.wallet.platform.payloadEncryption.domain.model

import ch.admin.foitt.errorhandling.domain.model.AppError
import ch.admin.foitt.errorhandling.domain.model.ErrorCodes
import ch.admin.foitt.errorhandling.domain.model.ErrorOccurrence
import ch.admin.foitt.errorhandling.domain.model.LogLevel
import ch.admin.foitt.errorhandling.domain.model.mapTo
import ch.admin.foitt.wallet.platform.keyPairGenerator.domain.model.CreateJWSKeyPairError
import ch.admin.foitt.wallet.platform.keyPairGenerator.domain.model.KeyPairError

sealed interface PayloadEncryptionError : AppError {
    data class UnsupportedProofKeyStorageSecurityLevel(override val errorOccurrence: ErrorOccurrence) :
        CreatePayloadEncryptionKeyPairError,
        GetPayloadEncryptionTypeError

    data class IncompatibleDeviceProofKeyStorage(override val errorOccurrence: ErrorOccurrence) :
        CreatePayloadEncryptionKeyPairError,
        GetPayloadEncryptionTypeError

    data class ValidationError(override val errorOccurrence: ErrorOccurrence) : CreatePayloadEncryptionKeyPairError

    data class General(override val errorOccurrence: ErrorOccurrence) :
        CreatePayloadEncryptionKeyPairError,
        GetPayloadEncryptionTypeError

    companion object {
        fun createUnsupportedEncryptionError(encValuesSupported: List<String>) = ValidationError(
            ErrorOccurrence(
                errorCode = ErrorCodes.PayloadEncryption.unsupportedEncryptionError(),
                logLevel = LogLevel.DYNATRACE,
                details = "No supported enc value in $encValuesSupported",
            )
        )

        fun createGeneralError(throwable: Throwable?) = General(
            ErrorOccurrence(
                errorCode = ErrorCodes.PayloadEncryption.generalError(),
                logLevel = LogLevel.DYNATRACE,
                throwable = throwable,
            )
        )
    }
}

sealed interface CreatePayloadEncryptionKeyPairError : PayloadEncryptionError
sealed interface GetPayloadEncryptionTypeError : PayloadEncryptionError

fun CreateJWSKeyPairError.toCreatePayloadEncryptionKeyPairError(): CreatePayloadEncryptionKeyPairError = when (this) {
    is KeyPairError.IncompatibleDeviceProofKeyStorage -> mapTo(PayloadEncryptionError::IncompatibleDeviceProofKeyStorage)
    is KeyPairError.UnsupportedProofKeyStorageSecurityLevel -> mapTo(PayloadEncryptionError::UnsupportedProofKeyStorageSecurityLevel)
    is KeyPairError.General -> mapTo(PayloadEncryptionError::General)
}

fun CreatePayloadEncryptionKeyPairError.toGetPayloadEncryptionTypeError(): GetPayloadEncryptionTypeError = when (this) {
    is PayloadEncryptionError.IncompatibleDeviceProofKeyStorage -> mapTo(PayloadEncryptionError::IncompatibleDeviceProofKeyStorage)
    is PayloadEncryptionError.UnsupportedProofKeyStorageSecurityLevel -> mapTo(
        PayloadEncryptionError::UnsupportedProofKeyStorageSecurityLevel
    )
    is PayloadEncryptionError.ValidationError,
    is PayloadEncryptionError.General -> mapTo(PayloadEncryptionError::General)
}
