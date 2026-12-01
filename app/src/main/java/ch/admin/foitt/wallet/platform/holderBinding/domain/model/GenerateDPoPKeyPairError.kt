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

sealed interface GenerateDPoPKeyPairError : AppError {
    data class UnsupportedKeyStorageSecurityLevel(override val errorOccurrence: ErrorOccurrence) : GenerateDPoPKeyPairError
    data class IncompatibleDeviceProofKeyStorage(override val errorOccurrence: ErrorOccurrence) : GenerateDPoPKeyPairError
    data class NetworkError(override val errorOccurrence: ErrorOccurrence) : GenerateDPoPKeyPairError
    data class General(override val errorOccurrence: ErrorOccurrence) : GenerateDPoPKeyPairError

    companion object {
        fun createGeneralError(throwable: Throwable? = null) = General(
            ErrorOccurrence(
                errorCode = ErrorCodes.DPoPKeyPair.generalError(),
                logLevel = LogLevel.DYNATRACE,
                throwable = throwable,
            )
        )
    }
}

internal fun CreateJWSKeyPairError.toGenerateDPoPKeyPairError(): GenerateDPoPKeyPairError = when (this) {
    is KeyPairError.UnsupportedProofKeyStorageSecurityLevel -> mapTo(GenerateDPoPKeyPairError::UnsupportedKeyStorageSecurityLevel)
    is KeyPairError.IncompatibleDeviceProofKeyStorage -> mapTo(GenerateDPoPKeyPairError::IncompatibleDeviceProofKeyStorage)
    is KeyPairError.General -> mapTo(GenerateDPoPKeyPairError::General)
}

internal fun RequestKeyAttestationError.toGenerateDPoPKeyPairError(): GenerateDPoPKeyPairError = when (this) {
    is AttestationError.UnsupportedKeyStorageSecurityLevel -> mapTo(GenerateDPoPKeyPairError::UnsupportedKeyStorageSecurityLevel)
    is AttestationError.IncompatibleDeviceKeyStorage -> mapTo(GenerateDPoPKeyPairError::IncompatibleDeviceProofKeyStorage)
    is AttestationError.NetworkError -> mapTo(GenerateDPoPKeyPairError::NetworkError)
    is AttestationError.ValidationError,
    is AttestationError.SocketTimeoutError,
    is AttestationError.General -> mapTo(GenerateDPoPKeyPairError::General)
}
