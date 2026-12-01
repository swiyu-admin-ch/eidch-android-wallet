package ch.admin.foitt.wallet.platform.holderBinding.domain.model

import ch.admin.foitt.errorhandling.domain.model.AppError
import ch.admin.foitt.errorhandling.domain.model.ErrorCodes
import ch.admin.foitt.errorhandling.domain.model.ErrorOccurrence
import ch.admin.foitt.errorhandling.domain.model.LogLevel
import ch.admin.foitt.errorhandling.domain.model.mapTo
import ch.admin.foitt.wallet.platform.appAttestation.domain.model.AttestationError
import ch.admin.foitt.wallet.platform.appAttestation.domain.model.RequestKeyAttestationError
import ch.admin.foitt.wallet.platform.keyPairGenerator.domain.model.CreateJWSKeyPairError
import ch.admin.foitt.wallet.platform.keyPairGenerator.domain.model.KeyPairError

interface HolderBindingError : AppError {
    data class UnsupportedCryptographicSuite(override val errorOccurrence: ErrorOccurrence) : GenerateProofKeyPairError
    data class UnsupportedProofKeyStorageSecurityLevel(override val errorOccurrence: ErrorOccurrence) : GenerateProofKeyPairError
    data class IncompatibleDeviceProofKeyStorage(override val errorOccurrence: ErrorOccurrence) : GenerateProofKeyPairError
    data class InvalidProofKeyAttestation(override val errorOccurrence: ErrorOccurrence) : GenerateProofKeyPairError
    data class NetworkError(override val errorOccurrence: ErrorOccurrence) : GenerateProofKeyPairError
    data class General(override val errorOccurrence: ErrorOccurrence) : GenerateProofKeyPairError

    companion object {
        fun createUnsupportedCryptographicSuiteError() = UnsupportedCryptographicSuite(
            ErrorOccurrence(
                errorCode = ErrorCodes.HolderBinding.unsupportedCryptographicSuiteError(),
                logLevel = LogLevel.DYNATRACE,
            )
        )

        fun createGeneralError(throwable: Throwable?) = General(
            ErrorOccurrence(
                errorCode = ErrorCodes.HolderBinding.generalError(),
                logLevel = LogLevel.DYNATRACE,
                throwable = throwable,
            )
        )
    }
}

sealed interface GenerateProofKeyPairError : HolderBindingError

fun CreateJWSKeyPairError.toGenerateProofKeyPairError(): GenerateProofKeyPairError = when (this) {
    is KeyPairError.UnsupportedProofKeyStorageSecurityLevel -> mapTo(HolderBindingError::UnsupportedProofKeyStorageSecurityLevel)
    is KeyPairError.IncompatibleDeviceProofKeyStorage -> mapTo(HolderBindingError::IncompatibleDeviceProofKeyStorage)
    is KeyPairError.General -> mapTo(HolderBindingError::General)
}

fun RequestKeyAttestationError.toGenerateProofKeyPairError(): GenerateProofKeyPairError = when (this) {
    is AttestationError.UnsupportedKeyStorageSecurityLevel -> mapTo(HolderBindingError::UnsupportedProofKeyStorageSecurityLevel)
    is AttestationError.IncompatibleDeviceKeyStorage -> mapTo(HolderBindingError::IncompatibleDeviceProofKeyStorage)
    is AttestationError.ValidationError -> mapTo(HolderBindingError::InvalidProofKeyAttestation)
    is AttestationError.NetworkError,
    is AttestationError.SocketTimeoutError -> mapTo(HolderBindingError::NetworkError)
    is AttestationError.General -> mapTo(HolderBindingError::General)
}
