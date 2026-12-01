package ch.admin.foitt.openid4vc.domain.usecase.implementation

import ch.admin.foitt.openid4vc.domain.model.presentationRequest.AuthorizationResponseErrorBody
import ch.admin.foitt.openid4vc.domain.model.presentationRequest.AuthorizationResponseResponse
import ch.admin.foitt.openid4vc.domain.model.presentationRequest.DeclinePresentationError
import ch.admin.foitt.openid4vc.domain.model.presentationRequest.PresentationRequestError
import ch.admin.foitt.openid4vc.domain.repository.PresentationRequestRepository
import ch.admin.foitt.openid4vc.domain.usecase.DeclinePresentation
import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Result
import javax.inject.Inject

internal class DeclinePresentationImpl @Inject constructor(
    private val presentationRequestRepository: PresentationRequestRepository,
) : DeclinePresentation {
    override suspend fun invoke(
        url: String?,
        reason: AuthorizationResponseErrorBody.ErrorType,
        state: String?,
    ): Result<AuthorizationResponseResponse, DeclinePresentationError> {
        if (url == null) {
            return Err(PresentationRequestError.createMissingResponseUrlError())
        }
        val body = AuthorizationResponseErrorBody(error = reason, state = state)
        return presentationRequestRepository.submitPresentationError(url, body)
    }
}
