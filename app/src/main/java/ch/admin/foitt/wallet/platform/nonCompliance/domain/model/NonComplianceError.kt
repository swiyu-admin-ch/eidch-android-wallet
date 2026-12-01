@file:Suppress("TooManyFunctions")

package ch.admin.foitt.wallet.platform.nonCompliance.domain.model

import ch.admin.foitt.errorhandling.domain.model.AppError
import ch.admin.foitt.errorhandling.domain.model.ErrorCodes
import ch.admin.foitt.errorhandling.domain.model.ErrorOccurrence
import ch.admin.foitt.errorhandling.domain.model.LogLevel
import ch.admin.foitt.errorhandling.domain.model.mapTo
import ch.admin.foitt.wallet.platform.activityList.domain.model.ActivityListError
import ch.admin.foitt.wallet.platform.activityList.domain.model.CredentialActivityRepositoryError
import ch.admin.foitt.wallet.platform.appAttestation.domain.model.AttestationError
import ch.admin.foitt.wallet.platform.appAttestation.domain.model.GenerateProofOfPossessionError
import ch.admin.foitt.wallet.platform.appAttestation.domain.model.RequestClientAttestationError
import ch.admin.foitt.wallet.platform.ssi.domain.model.BundleItemRepositoryError
import ch.admin.foitt.wallet.platform.ssi.domain.model.CredentialRepositoryError
import ch.admin.foitt.wallet.platform.ssi.domain.model.RawCredentialDataRepositoryError
import ch.admin.foitt.wallet.platform.ssi.domain.model.SsiError
import ch.admin.foitt.wallet.platform.ssi.domain.model.VerifiableCredentialRepositoryError
import ch.admin.foitt.wallet.platform.utils.JsonError
import ch.admin.foitt.wallet.platform.utils.JsonParsingError

sealed interface NonComplianceError : AppError {
    data class InvalidClientAttestation(override val errorOccurrence: ErrorOccurrence) : SendNonComplianceReportError
    data class NetworkError(override val errorOccurrence: ErrorOccurrence) : SendNonComplianceReportError
    data class General(override val errorOccurrence: ErrorOccurrence) :
        NonComplianceRepositoryError,
        SendNonComplianceReportError,
        GetNonComplianceReportingDataError

    companion object {
        fun createGeneralError(throwable: Throwable? = null) = General(
            errorOccurrence = ErrorOccurrence(
                errorCode = ErrorCodes.NonCompliance.generalError(),
                logLevel = LogLevel.DYNATRACE,
                throwable = throwable,
            )
        )
    }
}

sealed interface NonComplianceRepositoryError : NonComplianceError
sealed interface SendNonComplianceReportError : NonComplianceError
sealed interface GetNonComplianceReportingDataError : NonComplianceError

fun RawCredentialDataRepositoryError.toGetNonComplianceReportingDataError(): GetNonComplianceReportingDataError = when (this) {
    is SsiError.General -> mapTo(NonComplianceError::General)
}

fun VerifiableCredentialRepositoryError.toGetNonComplianceReportingDataError(): GetNonComplianceReportingDataError = when (this) {
    is SsiError.General -> mapTo(NonComplianceError::General)
}
fun Throwable.toNonComplianceRepositoryError(): NonComplianceRepositoryError = NonComplianceError.createGeneralError(this)

fun NonComplianceRepositoryError.toSendNonComplianceReportError(): SendNonComplianceReportError = when (this) {
    is NonComplianceError.General -> this.mapTo(NonComplianceError::General)
}

fun JsonParsingError.toSendNonComplianceReportError(): SendNonComplianceReportError = when (this) {
    is JsonError.General -> mapTo(NonComplianceError::General)
}

internal fun RequestClientAttestationError.toSendNonComplianceReportError(): SendNonComplianceReportError = when (this) {
    is AttestationError.ValidationError -> mapTo(NonComplianceError::InvalidClientAttestation)
    is AttestationError.NetworkError -> mapTo(NonComplianceError::NetworkError)
    is AttestationError.SocketTimeoutError,
    is AttestationError.General -> mapTo(NonComplianceError::General)
}

internal fun GenerateProofOfPossessionError.toSendNonComplianceReportError(): SendNonComplianceReportError = when (this) {
    is AttestationError.General -> mapTo(NonComplianceError::General)
}

fun CredentialActivityRepositoryError.toSendNonComplianceReportError(): SendNonComplianceReportError = when (this) {
    is ActivityListError.General -> this.mapTo(NonComplianceError::General)
}

fun VerifiableCredentialRepositoryError.toSendNonComplianceReportError(): SendNonComplianceReportError = when (this) {
    is SsiError.General -> mapTo(NonComplianceError::General)
}

internal fun RawCredentialDataRepositoryError.toSendNonComplianceReportError(): SendNonComplianceReportError = when (this) {
    is SsiError.General -> mapTo(NonComplianceError::General)
}

internal fun BundleItemRepositoryError.toSendNonComplianceReportError(): SendNonComplianceReportError = when (this) {
    is SsiError.General -> mapTo(NonComplianceError::General)
}

internal fun CredentialRepositoryError.toSendNonComplianceReportError(): SendNonComplianceReportError = when (this) {
    is SsiError.General -> mapTo(NonComplianceError::General)
}
