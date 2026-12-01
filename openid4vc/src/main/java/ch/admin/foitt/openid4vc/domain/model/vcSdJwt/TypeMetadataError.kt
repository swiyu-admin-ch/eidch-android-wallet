package ch.admin.foitt.openid4vc.domain.model.vcSdJwt

import ch.admin.foitt.errorhandling.domain.model.AppError
import ch.admin.foitt.errorhandling.domain.model.ErrorCodes
import ch.admin.foitt.errorhandling.domain.model.ErrorOccurrence
import ch.admin.foitt.errorhandling.domain.model.LogLevel
import ch.admin.foitt.errorhandling.domain.model.mapTo
import ch.admin.foitt.openid4vc.utils.JsonError
import ch.admin.foitt.openid4vc.utils.JsonParsingError
import ch.admin.foitt.sriValidator.domain.model.SRIError
import java.io.IOException

interface TypeMetadataError : AppError {
    data class InvalidData(override val errorOccurrence: ErrorOccurrence) : FetchTypeMetadataError
    data class NetworkError(override val errorOccurrence: ErrorOccurrence) :
        TypeMetadataRepositoryError,
        FetchTypeMetadataError
    data class General(override val errorOccurrence: ErrorOccurrence) :
        TypeMetadataRepositoryError,
        FetchTypeMetadataError

    companion object {
        fun createInvalidDataError() = InvalidData(
            ErrorOccurrence(
                errorCode = ErrorCodes.OIDTypeMetadata.invalidDataError(),
                logLevel = LogLevel.DYNATRACE,
            )
        )

        fun createNetworkErrorError(throwable: Throwable?) = NetworkError(
            ErrorOccurrence(
                errorCode = ErrorCodes.OIDTypeMetadata.networkError(),
                logLevel = LogLevel.DYNATRACE,
                throwable = throwable,
            )
        )

        fun createGeneralError(throwable: Throwable?) = General(
            ErrorOccurrence(
                errorCode = ErrorCodes.OIDTypeMetadata.generalError(),
                logLevel = LogLevel.DYNATRACE,
                throwable = throwable,
            )
        )
    }
}

sealed interface TypeMetadataRepositoryError : TypeMetadataError
sealed interface FetchTypeMetadataError : TypeMetadataError

internal fun Throwable.toTypeMetadataRepositoryError(): TypeMetadataRepositoryError = when (this) {
    is IOException -> TypeMetadataError.createNetworkErrorError(throwable = this)
    else -> TypeMetadataError.createGeneralError(throwable = this)
}

internal fun TypeMetadataRepositoryError.toFetchTypeMetadataByFormatError(): FetchTypeMetadataError = when (this) {
    is TypeMetadataError.NetworkError -> mapTo(TypeMetadataError::NetworkError)
    is TypeMetadataError.General -> mapTo(TypeMetadataError::General)
}

internal fun JsonParsingError.toFetchTypeMetadataByFormatError(): FetchTypeMetadataError = when (this) {
    is JsonError.General -> mapTo(TypeMetadataError::General)
}

internal fun SRIError.toFetchTypeMetadataByFormatError(): FetchTypeMetadataError = when (this) {
    is SRIError.ValidationError,
    is SRIError.MalformedIntegrity,
    is SRIError.UnsupportedAlgorithm -> mapTo(TypeMetadataError::InvalidData)
}
