package ch.admin.foitt.openid4vc.domain.repository

import androidx.annotation.CheckResult
import ch.admin.foitt.openid4vc.domain.model.presentationRequest.AuthorizationResponseConfig
import ch.admin.foitt.openid4vc.domain.model.presentationRequest.AuthorizationResponseErrorBody
import ch.admin.foitt.openid4vc.domain.model.presentationRequest.AuthorizationResponseResponse
import ch.admin.foitt.openid4vc.domain.model.presentationRequest.DeclinePresentationError
import ch.admin.foitt.openid4vc.domain.model.presentationRequest.FetchPresentationRequestError
import ch.admin.foitt.openid4vc.domain.model.presentationRequest.SubmitAnyCredentialPresentationError
import com.github.michaelbull.result.Result
import java.net.URL

interface PresentationRequestRepository {
    @CheckResult
    suspend fun fetchPresentationRequest(url: URL): Result<String, FetchPresentationRequestError>

    suspend fun submitPresentation(
        url: URL,
        authorizationResponseConfig: AuthorizationResponseConfig,
    ): Result<AuthorizationResponseResponse, SubmitAnyCredentialPresentationError>

    suspend fun submitPresentationError(
        url: String,
        body: AuthorizationResponseErrorBody
    ): Result<AuthorizationResponseResponse, DeclinePresentationError>
}
