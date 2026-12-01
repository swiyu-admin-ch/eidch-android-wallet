package ch.admin.foitt.openid4vc.domain.model

import ch.admin.eid.didresolver.didresolver.DidResolveException
import ch.admin.foitt.errorhandling.domain.model.AppError
import ch.admin.foitt.errorhandling.domain.model.ErrorCodes
import ch.admin.foitt.errorhandling.domain.model.ErrorOccurrence
import ch.admin.foitt.errorhandling.domain.model.LogLevel

sealed interface ResolveDidError : AppError {
    data class NetworkError(override val errorOccurrence: ErrorOccurrence) : ResolveDidError
    data class ValidationError(override val errorOccurrence: ErrorOccurrence) : ResolveDidError
    data class General(override val errorOccurrence: ErrorOccurrence) : ResolveDidError

    companion object {
        fun createNetworkErrorError(throwable: Throwable?) = NetworkError(
            ErrorOccurrence(
                errorCode = ErrorCodes.OIDDid.networkError(),
                logLevel = LogLevel.DYNATRACE,
                throwable = throwable,
            )
        )

        fun createValidationError(throwable: Throwable?) = ValidationError(
            ErrorOccurrence(
                errorCode = ErrorCodes.OIDDid.validationError(),
                logLevel = LogLevel.DYNATRACE,
                throwable = throwable,
            )
        )

        fun createGeneralError(throwable: Throwable?) = General(
            ErrorOccurrence(
                errorCode = ErrorCodes.OIDDid.generalError(),
                logLevel = LogLevel.DYNATRACE,
                throwable = throwable,
            )
        )
    }
}

internal fun Throwable.toResolveDidError(): ResolveDidError = when (this) {
    is DidResolveException -> ResolveDidError.createValidationError(throwable = this)
    else -> ResolveDidError.createGeneralError(throwable = this)
}
