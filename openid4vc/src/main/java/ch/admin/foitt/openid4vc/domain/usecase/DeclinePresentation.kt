package ch.admin.foitt.openid4vc.domain.usecase

import ch.admin.foitt.openid4vc.domain.model.presentationRequest.AuthorizationResponseErrorBody
import ch.admin.foitt.openid4vc.domain.model.presentationRequest.AuthorizationResponseResponse
import ch.admin.foitt.openid4vc.domain.model.presentationRequest.DeclinePresentationError
import com.github.michaelbull.result.Result

fun interface DeclinePresentation {
    suspend operator fun invoke(
        url: String?,
        reason: AuthorizationResponseErrorBody.ErrorType,
        state: String?,
    ): Result<AuthorizationResponseResponse, DeclinePresentationError>
}
