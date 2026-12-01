package ch.admin.foitt.openid4vc.utils

import ch.admin.foitt.errorhandling.domain.model.AppError
import ch.admin.foitt.errorhandling.domain.model.ErrorCodes
import ch.admin.foitt.errorhandling.domain.model.ErrorOccurrence
import ch.admin.foitt.errorhandling.domain.model.LogLevel
import com.github.michaelbull.result.Result
import com.github.michaelbull.result.coroutines.runSuspendCatching
import com.github.michaelbull.result.mapError
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.decodeFromJsonElement
import javax.inject.Inject

internal class SafeJson @Inject constructor(
    private val json: Json
) {

    inline fun <reified T> safeDecodeStringTo(
        string: String
    ): Result<T, JsonParsingError> = runSuspendCatching {
        json.decodeFromString<T>(string)
    }.mapError(Throwable::toJsonError)

    inline fun <reified T> safeDecodeFromJsonElement(
        objectToDecode: JsonElement,
    ): Result<T, JsonParsingError> = runSuspendCatching {
        json.decodeFromJsonElement<T>(objectToDecode)
    }.mapError(Throwable::toJsonError)

    inline fun <reified T> safeEncodeObjectToString(objectToEncode: T): Result<String, JsonParsingError> = runSuspendCatching {
        json.encodeToString(objectToEncode)
    }.mapError(Throwable::toJsonError)
}

internal interface JsonError : AppError {
    data class General(override val errorOccurrence: ErrorOccurrence) : JsonParsingError

    companion object {
        fun createGeneralError(throwable: Throwable) = General(
            ErrorOccurrence(
                errorCode = ErrorCodes.OIDJson.generalError(),
                logLevel = LogLevel.DYNATRACE,
                throwable = throwable,
            )
        )
    }
}

internal sealed interface JsonParsingError : JsonError

internal fun Throwable.toJsonError(): JsonParsingError = JsonError.createGeneralError(this)
