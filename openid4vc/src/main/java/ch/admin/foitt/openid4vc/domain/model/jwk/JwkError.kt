package ch.admin.foitt.openid4vc.domain.model.jwk

import ch.admin.foitt.errorhandling.domain.model.AppError
import ch.admin.foitt.errorhandling.domain.model.ErrorCodes
import ch.admin.foitt.errorhandling.domain.model.ErrorOccurrence
import ch.admin.foitt.errorhandling.domain.model.LogLevel

interface JwkError : AppError {
    data class UnsupportedCryptographicSuite(override val errorOccurrence: ErrorOccurrence) : CreateJwkError
    data class General(override val errorOccurrence: ErrorOccurrence) : CreateJwkError

    companion object {
        fun createUnsupportedCryptographicSuiteError() = UnsupportedCryptographicSuite(
            ErrorOccurrence(
                errorCode = ErrorCodes.OIDJwk.unsupportedCryptographicSuiteError(),
                logLevel = LogLevel.DYNATRACE,
            )
        )

        fun createGeneralError(throwable: Throwable?) = General(
            ErrorOccurrence(
                errorCode = ErrorCodes.OIDJwk.generalError(),
                logLevel = LogLevel.DYNATRACE,
                throwable = throwable,
            )
        )
    }
}

sealed interface CreateJwkError : JwkError
