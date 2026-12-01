package ch.admin.foitt.sriValidator.domain.model

import ch.admin.foitt.errorhandling.domain.model.AppError
import ch.admin.foitt.errorhandling.domain.model.ErrorCodes
import ch.admin.foitt.errorhandling.domain.model.ErrorOccurrence
import ch.admin.foitt.errorhandling.domain.model.LogLevel

sealed interface SRIError : AppError {
    data class MalformedIntegrity(override val errorOccurrence: ErrorOccurrence) : SRIError
    data class UnsupportedAlgorithm(override val errorOccurrence: ErrorOccurrence) : SRIError
    data class ValidationError(override val errorOccurrence: ErrorOccurrence) : SRIError

    companion object {
        fun createMalformedIntegrityError() = MalformedIntegrity(
            ErrorOccurrence(
                errorCode = ErrorCodes.SRI.malformedIntegrityError(),
                logLevel = LogLevel.DYNATRACE,
            )
        )

        fun createUnsupportedAlgorithmError(algorithm: String) = UnsupportedAlgorithm(
            ErrorOccurrence(
                errorCode = ErrorCodes.SRI.unsupportedAlgorithmError(),
                logLevel = LogLevel.DYNATRACE,
                details = "Unsupported algorithm: $algorithm",
            )
        )

        fun createValidationError() = ValidationError(
            ErrorOccurrence(
                errorCode = ErrorCodes.SRI.validationError(),
                logLevel = LogLevel.DYNATRACE,
            )
        )
    }
}
