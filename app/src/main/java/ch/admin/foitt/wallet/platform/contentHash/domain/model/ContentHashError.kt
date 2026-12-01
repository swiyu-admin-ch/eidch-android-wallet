package ch.admin.foitt.wallet.platform.contentHash.domain.model

import ch.admin.foitt.errorhandling.domain.model.AppError
import ch.admin.foitt.errorhandling.domain.model.ErrorCodes
import ch.admin.foitt.errorhandling.domain.model.ErrorOccurrence
import ch.admin.foitt.errorhandling.domain.model.LogLevel

interface ContentHashError : AppError {
    data class General(override val errorOccurrence: ErrorOccurrence) : ContentHashError

    companion object {
        fun createGeneralError(throwable: Throwable) = General(
            ErrorOccurrence(
                errorCode = ErrorCodes.HashContent.generalError(),
                logLevel = LogLevel.DYNATRACE,
                throwable = throwable,
            )
        )
    }
}
