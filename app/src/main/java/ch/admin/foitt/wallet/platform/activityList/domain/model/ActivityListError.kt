@file:Suppress("TooManyFunctions")

package ch.admin.foitt.wallet.platform.activityList.domain.model

import ch.admin.foitt.errorhandling.domain.model.AppError
import ch.admin.foitt.errorhandling.domain.model.ErrorCodes
import ch.admin.foitt.errorhandling.domain.model.ErrorOccurrence
import ch.admin.foitt.errorhandling.domain.model.LogLevel
import ch.admin.foitt.errorhandling.domain.model.mapTo
import ch.admin.foitt.wallet.platform.credential.domain.model.CredentialError
import ch.admin.foitt.wallet.platform.credential.domain.model.MapToCredentialDisplayDataError
import ch.admin.foitt.wallet.platform.ssi.domain.model.CredentialWithDisplaysRepositoryError
import ch.admin.foitt.wallet.platform.ssi.domain.model.GetCredentialDisplayError
import ch.admin.foitt.wallet.platform.ssi.domain.model.SsiError

interface ActivityListError : AppError {
    data class General(override val errorOccurrence: ErrorOccurrence) :
        CredentialActivityRepositoryError,
        ActivityClaimRepositoryError,
        ActivityActorDisplayRepositoryError,
        ActivityWithDetailsRepositoryError,
        ActivityWithActorDisplaysRepositoryError,
        ActivityActorDisplayWithImageRepositoryError,
        GetActivityActorDisplaysWithImagesFlowError,
        ImageRepositoryError,
        ActivityRepositoryError,
        MapToActivityDisplayDataError,
        GetActivitiesWithDisplaysFlowError,
        GetActivityActorDisplaysFlowError,
        GetActivityDetailFlowError,
        GetActivityWithDetailsFlowError,
        DeleteActivityError

    companion object {
        fun createGeneralError(throwable: Throwable? = null) = General(
            errorOccurrence = ErrorOccurrence(
                errorCode = ErrorCodes.ActivityList.generalError(),
                logLevel = LogLevel.DYNATRACE,
                throwable = throwable,
            )
        )
    }
}

sealed interface CredentialActivityRepositoryError : ActivityListError
sealed interface ActivityClaimRepositoryError : ActivityListError
sealed interface ActivityActorDisplayRepositoryError : ActivityListError
sealed interface ActivityWithDetailsRepositoryError : ActivityListError
sealed interface ActivityWithActorDisplaysRepositoryError : ActivityListError
sealed interface ActivityActorDisplayWithImageRepositoryError : ActivityListError
sealed interface ImageRepositoryError : ActivityListError
sealed interface ActivityRepositoryError : ActivityListError
sealed interface MapToActivityDisplayDataError : ActivityListError
sealed interface GetActivitiesWithDisplaysFlowError : ActivityListError
sealed interface GetActivityActorDisplaysFlowError : ActivityListError
sealed interface GetActivityActorDisplaysWithImagesFlowError : ActivityListError
sealed interface GetActivityDetailFlowError : ActivityListError
sealed interface GetActivityWithDetailsFlowError : ActivityListError
sealed interface DeleteActivityError : ActivityListError

fun Throwable.toActivityActorDisplayRepositoryError(): ActivityActorDisplayRepositoryError = ActivityListError.createGeneralError(this)
fun Throwable.toActivityActorDisplayWithImageRepositoryError(): ActivityActorDisplayWithImageRepositoryError =
    ActivityListError.createGeneralError(this)
fun Throwable.toActivityClaimRepositoryError(): ActivityClaimRepositoryError = ActivityListError.createGeneralError(this)
fun Throwable.toActivityRepositoryError(): ActivityRepositoryError = ActivityListError.createGeneralError(this)
fun Throwable.toActivityWithActorDisplaysRepositoryError(): ActivityWithActorDisplaysRepositoryError = ActivityListError.createGeneralError(
    this
)
fun Throwable.toActivityWithDetailsRepositoryError(): ActivityWithDetailsRepositoryError = ActivityListError.createGeneralError(this)
fun Throwable.toCredentialActivityRepositoryError(): CredentialActivityRepositoryError = ActivityListError.createGeneralError(this)
fun Throwable.toImageRepositoryError(): ImageRepositoryError = ActivityListError.createGeneralError(this)

fun ActivityWithActorDisplaysRepositoryError.toGetActivitiesWithDisplaysFlowError(): GetActivitiesWithDisplaysFlowError = when (this) {
    is ActivityListError.General -> this.mapTo(ActivityListError::General)
}

fun ActivityWithDetailsRepositoryError.toGetActivityDetailFlowError(): GetActivityDetailFlowError = when (this) {
    is ActivityListError.General -> this.mapTo(ActivityListError::General)
}

internal fun GetCredentialDisplayError.toGetActivityDetailFlowError(): GetActivityDetailFlowError = when (this) {
    is SsiError.General -> mapTo(ActivityListError::General)
}

internal fun CredentialWithDisplaysRepositoryError.toGetActivityDetailFlowError(): GetActivityDetailFlowError = when (this) {
    is SsiError.General -> mapTo(ActivityListError::General)
}

internal fun MapToCredentialDisplayDataError.toGetActivityDetailFlowError(): GetActivityDetailFlowError = when (this) {
    is CredentialError.General -> this.mapTo(ActivityListError::General)
}

fun CredentialActivityRepositoryError.toDeleteActivityError(): DeleteActivityError = when (this) {
    is ActivityListError.General -> this.mapTo(ActivityListError::General)
}

fun ActivityActorDisplayWithImageRepositoryError.toGetActivityActorDisplaysFlowError(): GetActivityActorDisplaysFlowError = when (this) {
    is ActivityListError.General -> this.mapTo(ActivityListError::General)
}
