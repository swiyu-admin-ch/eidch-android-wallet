package ch.admin.foitt.wallet.platform.keyPairGenerator.domain.model

import ch.admin.foitt.errorhandling.domain.model.AppError
import ch.admin.foitt.errorhandling.domain.model.ErrorCodes
import ch.admin.foitt.errorhandling.domain.model.ErrorOccurrence
import ch.admin.foitt.errorhandling.domain.model.LogLevel
import ch.admin.foitt.errorhandling.domain.model.mapTo
import timber.log.Timber

interface KeyPairError : AppError {
    data class UnsupportedProofKeyStorageSecurityLevel(override val errorOccurrence: ErrorOccurrence) : CreateJWSKeyPairError
    data class IncompatibleDeviceProofKeyStorage(override val errorOccurrence: ErrorOccurrence) : CreateJWSKeyPairError
    data class General(override val errorOccurrence: ErrorOccurrence) : CreateJWSKeyPairError, CreateKeyGenSpecError

    companion object {
        fun createUnsupportedProofKeyStorageSecurityLevelError() = UnsupportedProofKeyStorageSecurityLevel(
            ErrorOccurrence(
                errorCode = ErrorCodes.KeyPair.unsupportedKeyStorageSecurityLevelError(),
                logLevel = LogLevel.DYNATRACE,
            )
        )

        fun createIncompatibleDeviceProofKeyStorageError() = IncompatibleDeviceProofKeyStorage(
            ErrorOccurrence(
                errorCode = ErrorCodes.KeyPair.incompatibleDeviceKeyStorageError(),
                logLevel = LogLevel.DYNATRACE,
            )
        )

        fun createGeneralError(throwable: Throwable?) = General(
            ErrorOccurrence(
                errorCode = ErrorCodes.KeyPair.generalError(),
                logLevel = LogLevel.DYNATRACE,
                throwable = throwable,
            )
        )
    }
}

sealed interface CreateJWSKeyPairError : KeyPairError
sealed interface CreateKeyGenSpecError : KeyPairError

internal fun Throwable.toCreateKeyGenSpecError(message: String): CreateKeyGenSpecError {
    Timber.e(t = this, message = message)
    return KeyPairError.createGeneralError(this)
}

fun CreateKeyGenSpecError.toCreateJWSKeyPairError(): CreateJWSKeyPairError = when (this) {
    is KeyPairError.General -> mapTo(KeyPairError::General)
}

fun Throwable.toCreateJWSKeyPairError(): CreateJWSKeyPairError {
    Timber.e(t = this, message = "error when creating key pair")
    return KeyPairError.createGeneralError(this)
}
