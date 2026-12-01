package ch.admin.foitt.wallet.platform.jsonSchema.domain.model

import ch.admin.foitt.errorhandling.domain.model.AppError
import ch.admin.foitt.errorhandling.domain.model.ErrorCodes
import ch.admin.foitt.errorhandling.domain.model.ErrorOccurrence
import ch.admin.foitt.errorhandling.domain.model.LogLevel
import ch.admin.foitt.errorhandling.domain.model.mapTo
import ch.admin.foitt.wallet.platform.utils.JsonError
import ch.admin.foitt.wallet.platform.utils.JsonParsingError

sealed interface JsonSchemaError : AppError {
    data class ValidationError(override val errorOccurrence: ErrorOccurrence) : JsonSchemaError

    companion object {
        fun createContainsRegularExpressionError() = ValidationError(
            ErrorOccurrence(
                errorCode = ErrorCodes.JsonSchema.containsRegularExpressionError(),
                logLevel = LogLevel.DYNATRACE,
            )
        )

        fun createValidationError(throwable: Throwable?) = ValidationError(
            ErrorOccurrence(
                errorCode = ErrorCodes.JsonSchema.validationError(),
                logLevel = LogLevel.DYNATRACE,
                throwable = throwable,
            )
        )

        fun createDataDoesNotMatchSchemaError() = ValidationError(
            ErrorOccurrence(
                errorCode = ErrorCodes.JsonSchema.dataDoesNotMatchSchemaError(),
                logLevel = LogLevel.DYNATRACE,
            )
        )
    }
}

fun JsonParsingError.toJsonSchemaError(): JsonSchemaError = when (this) {
    is JsonError.General -> mapTo(JsonSchemaError::ValidationError)
}

fun Throwable.toJsonSchemaError(): JsonSchemaError {
    return JsonSchemaError.createValidationError(this)
}
