package ch.admin.foitt.openid4vc.domain.model.jwe

import ch.admin.foitt.errorhandling.domain.model.AppError
import ch.admin.foitt.errorhandling.domain.model.ErrorCodes
import ch.admin.foitt.errorhandling.domain.model.ErrorOccurrence
import ch.admin.foitt.errorhandling.domain.model.LogLevel

interface JWEError : AppError {
    data class PayloadSizeExceeded(override val errorOccurrence: ErrorOccurrence) : DecryptJWEError
    data class UnsupportedHeader(override val errorOccurrence: ErrorOccurrence) : DecryptJWEError
    data class General(override val errorOccurrence: ErrorOccurrence) : DecryptJWEError, CreateJWEError

    companion object {
        fun createPayloadSizeExceededError(throwable: Throwable) = PayloadSizeExceeded(
            ErrorOccurrence(
                errorCode = ErrorCodes.OIDJwe.payloadSizeExceededError(),
                logLevel = LogLevel.DYNATRACE,
                throwable = throwable,
            )
        )

        fun createUnsupportedHeaderError(throwable: Throwable) = UnsupportedHeader(
            ErrorOccurrence(
                errorCode = ErrorCodes.OIDJwe.unsupportedHeaderError(),
                logLevel = LogLevel.DYNATRACE,
                throwable = throwable,
            )
        )

        fun createGeneralError(throwable: Throwable) = General(
            ErrorOccurrence(
                errorCode = ErrorCodes.OIDJwe.generalError(),
                logLevel = LogLevel.DYNATRACE,
                throwable = throwable,
            )
        )
    }
}

sealed interface DecryptJWEError : JWEError
sealed interface CreateJWEError : JWEError

internal class PayloadSizeExceededException(message: String) : Exception(message)
internal class UnsupportedJweHeaderException(message: String) : Exception(message)
