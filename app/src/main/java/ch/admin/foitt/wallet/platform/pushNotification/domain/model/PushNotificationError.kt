@file:Suppress("TooManyFunctions")

package ch.admin.foitt.wallet.platform.pushNotification.domain.model

import ch.admin.foitt.errorhandling.domain.model.AppError
import ch.admin.foitt.errorhandling.domain.model.ErrorCodes
import ch.admin.foitt.errorhandling.domain.model.ErrorOccurrence
import ch.admin.foitt.errorhandling.domain.model.LogLevel
import ch.admin.foitt.errorhandling.domain.model.mapTo
import ch.admin.foitt.wallet.platform.appAttestation.domain.model.AttestationError
import ch.admin.foitt.wallet.platform.appAttestation.domain.model.GenerateProofOfPossessionError
import ch.admin.foitt.wallet.platform.appAttestation.domain.model.RequestClientAttestationError
import ch.admin.foitt.wallet.platform.eIdApplicationProcess.domain.model.EIdRequestCaseRepositoryError
import ch.admin.foitt.wallet.platform.eIdApplicationProcess.domain.model.EIdRequestError
import ch.admin.foitt.wallet.platform.utils.JsonError
import ch.admin.foitt.wallet.platform.utils.JsonParsingError
import io.ktor.client.plugins.ClientRequestException
import io.ktor.http.HttpStatusCode
import timber.log.Timber
import java.io.IOException

sealed interface PushNotificationError : AppError {
    data class InvalidFormat(override val errorOccurrence: ErrorOccurrence) :
        RegisterPushDeviceTokenError,
        UpdatePushDeviceTokenError

    data class InvalidClientAttestation(override val errorOccurrence: ErrorOccurrence) :
        RegisterPushDeviceTokenError,
        UpdatePushDeviceTokenError,
        DeletePushIdError,
        GeneratePushClientAttestationError

    data class NetworkError(override val errorOccurrence: ErrorOccurrence) :
        FetchPushChallengeError,
        RegisterPushDeviceTokenError,
        UpdatePushDeviceTokenError,
        DeletePushIdError,
        GeneratePushClientAttestationError

    data class General(override val errorOccurrence: ErrorOccurrence) :
        FetchPushDeviceTokenError,
        FetchPushChallengeError,
        RegisterPushDeviceTokenError,
        UpdatePushDeviceTokenError,
        DeletePushIdError,
        GeneratePushClientAttestationError

    companion object {
        fun createInvalidFormatError(throwable: Throwable?) = InvalidFormat(
            ErrorOccurrence(
                errorCode = ErrorCodes.PushNotification.invalidFormatError(),
                logLevel = LogLevel.DYNATRACE,
                throwable = throwable,
            )
        )

        fun createInvalidClientAttestationError(throwable: Throwable?) = InvalidClientAttestation(
            ErrorOccurrence(
                errorCode = ErrorCodes.PushNotification.invalidClientAttestationError(),
                logLevel = LogLevel.DYNATRACE,
                throwable = throwable,
            )
        )

        fun createNetworkErrorError(throwable: Throwable?) = NetworkError(
            ErrorOccurrence(
                errorCode = ErrorCodes.PushNotification.networkError(),
                logLevel = LogLevel.DYNATRACE,
                throwable = throwable,
            )
        )

        fun createGeneralError(throwable: Throwable?) = General(
            ErrorOccurrence(
                errorCode = ErrorCodes.PushNotification.generalError(),
                logLevel = LogLevel.DYNATRACE,
                throwable = throwable,
            )
        )
    }
}

sealed interface FetchPushDeviceTokenError : PushNotificationError
sealed interface FetchPushChallengeError : PushNotificationError
sealed interface RegisterPushDeviceTokenError : PushNotificationError
sealed interface UpdatePushDeviceTokenError : PushNotificationError
sealed interface DeletePushIdError : PushNotificationError
sealed interface GeneratePushClientAttestationError : PushNotificationError

internal fun Throwable.toFetchPushDeviceTokenError(message: String): FetchPushDeviceTokenError {
    Timber.e(t = this, message = message)
    return PushNotificationError.createGeneralError(this)
}

internal fun Throwable.toFetchPushChallengeError(message: String): FetchPushChallengeError {
    Timber.e(t = this, message = message)
    return when (this) {
        is IOException -> PushNotificationError.createNetworkErrorError(this)
        else -> PushNotificationError.createGeneralError(this)
    }
}

internal fun Throwable.toRegisterPushDeviceTokenError(message: String): RegisterPushDeviceTokenError {
    Timber.e(t = this, message = message)
    return when (this) {
        is ClientRequestException -> this.toRegisterPushDeviceTokenError()
        is IOException -> PushNotificationError.createNetworkErrorError(this)
        else -> PushNotificationError.createGeneralError(this)
    }
}

private fun ClientRequestException.toRegisterPushDeviceTokenError(): RegisterPushDeviceTokenError {
    return when (this.response.status) {
        HttpStatusCode.BadRequest -> PushNotificationError.createInvalidFormatError(this)
        HttpStatusCode.Unauthorized -> PushNotificationError.createInvalidClientAttestationError(this)
        else -> PushNotificationError.createGeneralError(this)
    }
}

internal fun Throwable.toUpdatePushDeviceTokenError(message: String): UpdatePushDeviceTokenError {
    Timber.e(t = this, message = message)
    return when (this) {
        is ClientRequestException -> this.toUpdatePushDeviceTokenError()
        is IOException -> PushNotificationError.createNetworkErrorError(this)
        else -> PushNotificationError.createGeneralError(this)
    }
}

private fun ClientRequestException.toUpdatePushDeviceTokenError(): UpdatePushDeviceTokenError {
    return when (this.response.status) {
        HttpStatusCode.BadRequest -> PushNotificationError.createInvalidFormatError(this)
        HttpStatusCode.Unauthorized -> PushNotificationError.createInvalidClientAttestationError(this)
        else -> PushNotificationError.createGeneralError(this)
    }
}

internal fun Throwable.toDeletePushIdError(message: String): DeletePushIdError {
    Timber.e(t = this, message = message)
    return when (this) {
        is ClientRequestException -> this.toDeletePushIdError()
        is IOException -> PushNotificationError.createNetworkErrorError(this)
        else -> PushNotificationError.createGeneralError(this)
    }
}

private fun ClientRequestException.toDeletePushIdError(): DeletePushIdError {
    return when (this.response.status) {
        HttpStatusCode.Unauthorized -> PushNotificationError.createInvalidClientAttestationError(this)
        else -> PushNotificationError.createGeneralError(this)
    }
}

internal fun FetchPushChallengeError.toGeneratePushClientAttestationError(): GeneratePushClientAttestationError = when (this) {
    is PushNotificationError.NetworkError -> mapTo(PushNotificationError::NetworkError)
    is PushNotificationError.General -> mapTo(PushNotificationError::General)
}

internal fun FetchPushDeviceTokenError.toUpdatePushDeviceTokenError(): UpdatePushDeviceTokenError = when (this) {
    is PushNotificationError.General -> mapTo(PushNotificationError::General)
}

internal fun EIdRequestCaseRepositoryError.toUpdatePushDeviceTokenError(): UpdatePushDeviceTokenError = when (this) {
    is EIdRequestError.Unexpected -> PushNotificationError.createGeneralError(cause)
}

internal fun JsonParsingError.toUpdatePushDeviceTokenError(): UpdatePushDeviceTokenError = when (this) {
    is JsonError.General -> mapTo(PushNotificationError::General)
}

internal fun GeneratePushClientAttestationError.toUpdatePushDeviceTokenError(): UpdatePushDeviceTokenError = when (this) {
    is PushNotificationError.InvalidClientAttestation -> mapTo(PushNotificationError::InvalidClientAttestation)
    is PushNotificationError.NetworkError -> mapTo(PushNotificationError::NetworkError)
    is PushNotificationError.General -> mapTo(PushNotificationError::General)
}

internal fun GeneratePushClientAttestationError.toDeletePushIdError(): DeletePushIdError = when (this) {
    is PushNotificationError.InvalidClientAttestation -> mapTo(PushNotificationError::InvalidClientAttestation)
    is PushNotificationError.NetworkError -> mapTo(PushNotificationError::NetworkError)
    is PushNotificationError.General -> mapTo(PushNotificationError::General)
}

// External types

internal fun RequestClientAttestationError.toGeneratePushClientAttestationError(): GeneratePushClientAttestationError = when (this) {
    is AttestationError.ValidationError -> mapTo(PushNotificationError::InvalidClientAttestation)
    is AttestationError.NetworkError -> mapTo(PushNotificationError::NetworkError)
    is AttestationError.SocketTimeoutError -> mapTo(PushNotificationError::General)
    is AttestationError.General -> mapTo(PushNotificationError::General)
}

internal fun GenerateProofOfPossessionError.toGeneratePushClientAttestationError(): GeneratePushClientAttestationError = when (this) {
    is AttestationError.General -> mapTo(PushNotificationError::General)
}
