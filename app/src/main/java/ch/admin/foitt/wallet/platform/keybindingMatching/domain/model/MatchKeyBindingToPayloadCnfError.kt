package ch.admin.foitt.wallet.platform.keybindingMatching.domain.model

import ch.admin.foitt.errorhandling.domain.model.AppError
import ch.admin.foitt.errorhandling.domain.model.ErrorCodes
import ch.admin.foitt.errorhandling.domain.model.ErrorOccurrence
import ch.admin.foitt.errorhandling.domain.model.LogLevel
import ch.admin.foitt.errorhandling.domain.model.mapTo
import ch.admin.foitt.wallet.platform.utils.JsonError
import ch.admin.foitt.wallet.platform.utils.JsonParsingError

sealed interface MatchKeyBindingToPayloadCnfError : AppError {
    data class NoMatchingKeyBinding(override val errorOccurrence: ErrorOccurrence) : MatchKeyBindingToPayloadCnfError
    data class General(override val errorOccurrence: ErrorOccurrence) : MatchKeyBindingToPayloadCnfError

    companion object {
        fun createNoMatchingKeyBindingError() = NoMatchingKeyBinding(
            ErrorOccurrence(
                errorCode = ErrorCodes.MatchKeyBinding.noMatchingKeyBindingError(),
                logLevel = LogLevel.DYNATRACE,
            )
        )

        fun createGeneralError(throwable: Throwable?) = General(
            ErrorOccurrence(
                errorCode = ErrorCodes.MatchKeyBinding.generalError(),
                logLevel = LogLevel.DYNATRACE,
                throwable = throwable,
            )
        )
    }
}

fun JsonParsingError.toMatchKeyBindingToPayloadCnfError(): MatchKeyBindingToPayloadCnfError = when (this) {
    is JsonError.General -> mapTo(MatchKeyBindingToPayloadCnfError::General)
}
