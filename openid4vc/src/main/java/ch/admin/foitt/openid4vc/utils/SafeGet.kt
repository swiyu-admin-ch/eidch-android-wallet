package ch.admin.foitt.openid4vc.utils

import ch.admin.foitt.errorhandling.domain.model.AppError
import ch.admin.foitt.errorhandling.domain.model.ErrorCodes
import ch.admin.foitt.errorhandling.domain.model.ErrorOccurrence
import ch.admin.foitt.errorhandling.domain.model.LogLevel
import com.github.michaelbull.result.Result
import com.github.michaelbull.result.coroutines.runSuspendCatching
import com.github.michaelbull.result.mapError
import java.net.URL

fun safeGetUrl(urlString: String?): Result<URL, SafeGetUrlError> = runSuspendCatching {
    URL(urlString)
}.mapError { throwable ->
    SafeGetError.createGeneralError(throwable = throwable)
}

interface SafeGetError : AppError {
    data class General(override val errorOccurrence: ErrorOccurrence) : SafeGetUrlError

    companion object {
        // do not log this error to dynatrace to not spam it
        fun createGeneralError(throwable: Throwable) = General(
            ErrorOccurrence(
                errorCode = ErrorCodes.OIDSafeGet.generalError(),
                logLevel = LogLevel.DEBUG,
                throwable = throwable,
            )
        )
    }
}

sealed interface SafeGetUrlError : SafeGetError
