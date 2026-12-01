package ch.admin.foitt.wallet.platform.announcement.domain.model

import ch.admin.foitt.errorhandling.domain.model.AppError
import ch.admin.foitt.errorhandling.domain.model.ErrorCodes
import ch.admin.foitt.errorhandling.domain.model.ErrorOccurrence
import ch.admin.foitt.errorhandling.domain.model.LogLevel
import ch.admin.foitt.errorhandling.domain.model.mapTo

interface AnnouncementError : AppError {
    data class General(override val errorOccurrence: ErrorOccurrence) :
        AnnouncementStateRepositoryError,
        GetVisibleAnnouncementsError,
        DismissAnnouncementError

    companion object {
        fun createGeneralError(throwable: Throwable? = null, details: String? = null) = General(
            errorOccurrence = ErrorOccurrence(
                errorCode = ErrorCodes.Announcement.generalError(),
                logLevel = LogLevel.DYNATRACE,
                throwable = throwable,
                details = details,
            )
        )
    }
}

sealed interface AnnouncementStateRepositoryError : AnnouncementError
sealed interface GetVisibleAnnouncementsError : AnnouncementError
sealed interface DismissAnnouncementError : AnnouncementError

fun Throwable.toAnnouncementStateRepositoryError(details: String): AnnouncementStateRepositoryError =
    AnnouncementError.createGeneralError(throwable = this, details = details)

fun AnnouncementStateRepositoryError.toGetVisibleAnnouncementsError(): GetVisibleAnnouncementsError = when (this) {
    is AnnouncementError.General -> mapTo(AnnouncementError::General)
}

fun AnnouncementStateRepositoryError.toDismissAnnouncementError(): DismissAnnouncementError = when (this) {
    is AnnouncementError.General -> mapTo(AnnouncementError::General)
}
