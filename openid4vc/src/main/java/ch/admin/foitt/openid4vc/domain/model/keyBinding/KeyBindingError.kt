package ch.admin.foitt.openid4vc.domain.model.keyBinding

import ch.admin.foitt.errorhandling.domain.model.AppError
import ch.admin.foitt.errorhandling.domain.model.ErrorCodes
import ch.admin.foitt.errorhandling.domain.model.ErrorOccurrence
import ch.admin.foitt.errorhandling.domain.model.LogLevel
import ch.admin.foitt.errorhandling.domain.model.mapTo
import ch.admin.foitt.openid4vc.domain.model.GetKeyPairError
import ch.admin.foitt.openid4vc.domain.model.GetSoftwareKeyPairError
import ch.admin.foitt.openid4vc.domain.model.KeyPairError

sealed interface KeyBindingError : AppError {
    data class SoftwareKeyNotFound(override val errorOccurrence: ErrorOccurrence) : GetKeyPairForKeyBindingError
    data class HardwareKeyNotFound(override val errorOccurrence: ErrorOccurrence) : GetKeyPairForKeyBindingError
    data class General(override val errorOccurrence: ErrorOccurrence) : GetKeyPairForKeyBindingError

    companion object {
        fun createSoftwareKeyNotFoundError() = SoftwareKeyNotFound(
            errorOccurrence = ErrorOccurrence(
                errorCode = ErrorCodes.KeyBinding.softwareKeyNotFoundError(),
                logLevel = LogLevel.DYNATRACE,
            )
        )
        fun createGeneralError(throwable: Throwable) = General(
            errorOccurrence = ErrorOccurrence(
                errorCode = ErrorCodes.KeyBinding.generalError(),
                logLevel = LogLevel.DYNATRACE,
                throwable = throwable,
            )
        )
    }
}

sealed interface GetKeyPairForKeyBindingError : KeyBindingError

internal fun GetKeyPairError.toGetKeyPairForKeyBindingError(): GetKeyPairForKeyBindingError = when (this) {
    is KeyPairError.NotFound -> this.mapTo(KeyBindingError::HardwareKeyNotFound)
    is KeyPairError.General -> this.mapTo(KeyBindingError::General)
}

internal fun GetSoftwareKeyPairError.toGetKeyPairForKeyBindingError(): GetKeyPairForKeyBindingError = when (this) {
    is KeyPairError.General -> this.mapTo(KeyBindingError::General)
}
