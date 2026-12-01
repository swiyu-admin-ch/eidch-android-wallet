package ch.admin.foitt.wallet.platform.credentialPresentation.domain.model

import ch.admin.foitt.errorhandling.domain.model.AppError
import ch.admin.foitt.errorhandling.domain.model.ErrorCodes
import ch.admin.foitt.errorhandling.domain.model.ErrorOccurrence
import ch.admin.foitt.errorhandling.domain.model.LogLevel
import ch.admin.foitt.errorhandling.domain.model.mapTo
import ch.admin.foitt.wallet.platform.utils.JsonError
import ch.admin.foitt.wallet.platform.utils.JsonParsingError
import org.kapunsdk.proximity.ProximityError

sealed interface ProximitySubmissionError : AppError {
    data class Failed(override val errorOccurrence: ErrorOccurrence) : ProximitySubmissionError
    data class UnexpectedTermination(override val errorOccurrence: ErrorOccurrence) : ProximitySubmissionError

    companion object {
        fun createFailedError(proximityError: ProximityError) = Failed(
            ErrorOccurrence(
                errorCode = proximityError.toErrorCode(),
                logLevel = LogLevel.DYNATRACE,
                details = proximityError.message,
            )
        )

        fun createUnexpectedStateError(state: String?) = Failed(
            ErrorOccurrence(
                errorCode = ErrorCodes.Proximity.unexpectedStateError(),
                logLevel = LogLevel.DYNATRACE,
                details = "Unexpected state: $state",
            )
        )
    }
}

private fun ProximityError.toErrorCode() = when (this) {
    is ProximityError.BluetoothUnavailable -> ErrorCodes.Proximity.bluetoothUnavailableError()
    is ProximityError.ConnectionFailed -> ErrorCodes.Proximity.connectionFailedError()
    is ProximityError.PeripheralDisconnected -> ErrorCodes.Proximity.peripheralDisconnectedError()
    is ProximityError.MissingConnectedPeripheral -> ErrorCodes.Proximity.missingConnectedPeripheralError()
    is ProximityError.ServiceDiscoveryFailed -> ErrorCodes.Proximity.serviceDiscoveryFailedError()
    is ProximityError.CharacteristicDiscoveryFailed -> ErrorCodes.Proximity.characteristicDiscoveryFailedError()
    is ProximityError.CharacteristicNotFound -> ErrorCodes.Proximity.characteristicNotFoundError()
    is ProximityError.CharacteristicValueUpdateFailed -> ErrorCodes.Proximity.characteristicValueUpdateFailedError()
    is ProximityError.DescriptorNotFound -> ErrorCodes.Proximity.descriptorNotFoundError()
    is ProximityError.DescriptorWriteFailed -> ErrorCodes.Proximity.descriptorWriteFailedError()
    is ProximityError.InvalidData -> ErrorCodes.Proximity.invalidDataError()
    is ProximityError.InvalidState -> ErrorCodes.Proximity.invalidStateError()
    else -> ErrorCodes.Proximity.unknownError()
}

fun JsonParsingError.toProximitySubmissionError(): ProximitySubmissionError = when (this) {
    is JsonError.General -> mapTo(ProximitySubmissionError::Failed)
}
