package ch.admin.foitt.wallet.feature.qr.domain.model.qrscan

import ch.admin.foitt.errorhandling.domain.model.AppError
import ch.admin.foitt.errorhandling.domain.model.ErrorCodes
import ch.admin.foitt.errorhandling.domain.model.ErrorOccurrence
import ch.admin.foitt.errorhandling.domain.model.LogLevel

sealed interface QrScannerError : AppError {
    data class General(override val errorOccurrence: ErrorOccurrence) : QrScannerError

    companion object {
        fun createGeneralError(throwable: Throwable? = null) = General(
            errorOccurrence = ErrorOccurrence(
                errorCode = ErrorCodes.QrScanner.generalError(),
                logLevel = LogLevel.DYNATRACE,
                throwable = throwable,
            )
        )
    }
}
