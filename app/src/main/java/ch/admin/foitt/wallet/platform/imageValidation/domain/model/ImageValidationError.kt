package ch.admin.foitt.wallet.platform.imageValidation.domain.model

import ch.admin.foitt.errorhandling.domain.model.AppError
import ch.admin.foitt.errorhandling.domain.model.ErrorCodes
import ch.admin.foitt.errorhandling.domain.model.ErrorOccurrence
import ch.admin.foitt.errorhandling.domain.model.LogLevel

interface ImageValidationError : AppError {
    data class UnsupportedImageFormat(override val errorOccurrence: ErrorOccurrence) : ValidateImageError

    companion object {
        fun createUnsupportedImageFormatError(throwable: Throwable? = null) = UnsupportedImageFormat(
            ErrorOccurrence(
                errorCode = ErrorCodes.ImageValidation.unsupportedImageFormatError(),
                logLevel = LogLevel.DYNATRACE,
                throwable = throwable,
            )
        )
    }
}

sealed interface ValidateImageError : ImageValidationError
