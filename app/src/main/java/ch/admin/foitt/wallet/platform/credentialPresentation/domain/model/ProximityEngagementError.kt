package ch.admin.foitt.wallet.platform.credentialPresentation.domain.model

import ch.admin.foitt.errorhandling.domain.model.AppError
import ch.admin.foitt.errorhandling.domain.model.ErrorOccurrence
import ch.admin.foitt.errorhandling.domain.model.mapTo
import ch.admin.foitt.wallet.platform.invitation.domain.model.InvitationError
import ch.admin.foitt.wallet.platform.invitation.domain.model.ProcessInvitationError

sealed interface ProximityEngagementError : AppError {
    data class General(override val errorOccurrence: ErrorOccurrence) : ProximityEngagementError
    data class NoCompatibleCredential(override val errorOccurrence: ErrorOccurrence) : ProximityEngagementError
    data class Disconnected(override val errorOccurrence: ErrorOccurrence) : ProximityEngagementError
    data class UnexpectedTermination(override val errorOccurrence: ErrorOccurrence) : ProximityEngagementError
}

internal fun ProximityEngagementError.toProcessInvitationError(): ProcessInvitationError = when (this) {
    is ProximityEngagementError.Disconnected -> mapTo(InvitationError::NetworkError)
    is ProximityEngagementError.General,
    is ProximityEngagementError.UnexpectedTermination -> mapTo(InvitationError::General)
    is ProximityEngagementError.NoCompatibleCredential -> mapTo(
        responseUri = null,
        state = null,
        factory = InvitationError::NoCompatibleCredential,
    )
}

internal fun ProximitySubmissionError.toProximityEngagementError(): ProximityEngagementError = when (this) {
    is ProximitySubmissionError.Failed -> mapTo(ProximityEngagementError::General)
    is ProximitySubmissionError.UnexpectedTermination -> mapTo(ProximityEngagementError::UnexpectedTermination)
}
