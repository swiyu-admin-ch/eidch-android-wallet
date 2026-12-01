package ch.admin.foitt.wallet.platform.credentialRefresh.domain.model

import ch.admin.foitt.errorhandling.domain.model.AppError
import ch.admin.foitt.errorhandling.domain.model.ErrorOccurrence
import ch.admin.foitt.errorhandling.domain.model.mapTo
import ch.admin.foitt.openid4vc.domain.model.keyBinding.GetKeyPairForKeyBindingError
import ch.admin.foitt.openid4vc.domain.model.keyBinding.KeyBindingError

sealed interface GetBindingKeyPairError : AppError {
    data class HardwareKeyNotFound(override val errorOccurrence: ErrorOccurrence) : GetBindingKeyPairError
    data class MissingSoftwareKeyMaterial(override val errorOccurrence: ErrorOccurrence) : GetBindingKeyPairError
    data class General(override val errorOccurrence: ErrorOccurrence) : GetBindingKeyPairError
}

fun GetKeyPairForKeyBindingError.toGetBindingKeyPairError(): GetBindingKeyPairError = when (this) {
    is KeyBindingError.SoftwareKeyNotFound -> mapTo(GetBindingKeyPairError::MissingSoftwareKeyMaterial)
    is KeyBindingError.HardwareKeyNotFound -> mapTo(GetBindingKeyPairError::HardwareKeyNotFound)
    is KeyBindingError.General -> mapTo(GetBindingKeyPairError::General)
}
