package ch.admin.foitt.openid4vc.domain.model

import ch.admin.foitt.errorhandling.domain.model.AppError
import ch.admin.foitt.errorhandling.domain.model.ErrorCodes
import ch.admin.foitt.errorhandling.domain.model.ErrorOccurrence
import ch.admin.foitt.errorhandling.domain.model.LogLevel

interface KeyPairError : AppError {
    data class NotFound(override val errorOccurrence: ErrorOccurrence) : GetKeyPairError
    data class DeleteFailed(override val errorOccurrence: ErrorOccurrence) : DeleteKeyPairError
    data class General(override val errorOccurrence: ErrorOccurrence) : GetKeyPairError, DeleteKeyPairError, GetSoftwareKeyPairError

    companion object {
        fun createNotFoundError() = NotFound(
            ErrorOccurrence(
                errorCode = ErrorCodes.OIDKeyPair.notFoundError(),
                logLevel = LogLevel.DYNATRACE,
            )
        )

        fun createDeleteFailedError() = DeleteFailed(
            ErrorOccurrence(
                errorCode = ErrorCodes.OIDKeyPair.deleteFailedError(),
                logLevel = LogLevel.DYNATRACE,
            )
        )

        fun createGeneralError(throwable: Throwable?) = General(
            ErrorOccurrence(
                errorCode = ErrorCodes.OIDKeyPair.generalError(),
                logLevel = LogLevel.DYNATRACE,
                throwable = throwable,
            )
        )
    }
}

sealed interface GetKeyPairError : KeyPairError
sealed interface GetSoftwareKeyPairError : KeyPairError
sealed interface DeleteKeyPairError : KeyPairError
