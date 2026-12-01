package ch.admin.foitt.openid4vc.domain.model.vcSdJwt

import ch.admin.foitt.errorhandling.domain.model.AppError
import ch.admin.foitt.errorhandling.domain.model.ErrorCodes
import ch.admin.foitt.errorhandling.domain.model.ErrorOccurrence
import ch.admin.foitt.errorhandling.domain.model.LogLevel
import ch.admin.foitt.errorhandling.domain.model.mapTo
import ch.admin.foitt.sriValidator.domain.model.SRIError
import java.io.IOException

interface VcSchemaError : AppError {
    data class InvalidVcSchema(override val errorOccurrence: ErrorOccurrence) : FetchVcSchemaError
    data class NetworkError(override val errorOccurrence: ErrorOccurrence) :
        VcSchemaRepositoryError,
        FetchVcSchemaError
    data class General(override val errorOccurrence: ErrorOccurrence) :
        VcSchemaRepositoryError,
        FetchVcSchemaError

    companion object {
        fun createNetworkErrorError(throwable: Throwable?) = NetworkError(
            ErrorOccurrence(
                errorCode = ErrorCodes.OIDVcSchema.networkError(),
                logLevel = LogLevel.DYNATRACE,
                throwable = throwable,
            )
        )

        fun createGeneralError(throwable: Throwable?) = General(
            ErrorOccurrence(
                errorCode = ErrorCodes.OIDVcSchema.generalError(),
                logLevel = LogLevel.DYNATRACE,
                throwable = throwable,
            )
        )
    }
}

sealed interface FetchVcSchemaError : VcSchemaError
sealed interface VcSchemaRepositoryError : VcSchemaError

internal fun Throwable.toVcSchemaRepositoryError(): VcSchemaRepositoryError = when (this) {
    is IOException -> VcSchemaError.createNetworkErrorError(throwable = this)
    else -> VcSchemaError.createGeneralError(throwable = this)
}

internal fun VcSchemaRepositoryError.toFetchVcSchemaError(): FetchVcSchemaError = when (this) {
    is VcSchemaError.NetworkError -> mapTo(VcSchemaError::NetworkError)
    is VcSchemaError.General -> mapTo(VcSchemaError::General)
}

internal fun SRIError.toFetchVcSchemaError(): FetchVcSchemaError = when (this) {
    is SRIError.ValidationError,
    is SRIError.MalformedIntegrity,
    is SRIError.UnsupportedAlgorithm -> mapTo(VcSchemaError::InvalidVcSchema)
}
