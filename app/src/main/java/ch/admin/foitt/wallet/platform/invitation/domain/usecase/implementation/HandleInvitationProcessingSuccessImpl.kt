package ch.admin.foitt.wallet.platform.invitation.domain.usecase.implementation

import androidx.annotation.CheckResult
import ch.admin.foitt.wallet.platform.invitation.domain.model.ProcessInvitationResult
import ch.admin.foitt.wallet.platform.invitation.domain.usecase.HandleInvitationProcessingSuccess
import ch.admin.foitt.wallet.platform.navigation.NavigationManager
import ch.admin.foitt.wallet.platform.navigation.domain.model.Destination
import ch.admin.foitt.wallet.platform.navigation.domain.model.NavigationAction
import javax.inject.Inject

class HandleInvitationProcessingSuccessImpl @Inject constructor(
    private val navManager: NavigationManager,
) : HandleInvitationProcessingSuccess {
    @CheckResult
    override suspend operator fun invoke(successResult: ProcessInvitationResult): NavigationAction =
        when (successResult) {
            is ProcessInvitationResult.CredentialOfferReceived -> NavigationAction {
                navigateToCredentialOfferLoading(successResult)
            }
            is ProcessInvitationResult.PresentationRequest -> NavigationAction { navigateToPresentationRequest(successResult) }
            is ProcessInvitationResult.PresentationRequestReview -> NavigationAction {
                navigateToPresentationRequestReview(successResult)
            }
            is ProcessInvitationResult.PresentationRequestCredentialList -> NavigationAction {
                navigateToPresentationCredentialList(successResult)
            }
        }

    private fun navigateToCredentialOfferLoading(
        credentialOfferReceived: ProcessInvitationResult.CredentialOfferReceived,
    ) = navManager.replaceCurrentWith(
        Destination.CredentialOfferLoadingScreen(credentialOffer = credentialOfferReceived.credentialOffer)
    )

    private fun navigateToPresentationRequest(
        presentationRequest: ProcessInvitationResult.PresentationRequest
    ) = navManager.replaceCurrentWith(
        Destination.PresentationRequestScreen(
            compatibleCredential = presentationRequest.credential,
            presentationRequestWithRaw = presentationRequest.request,
        )
    )

    private fun navigateToPresentationRequestReview(
        presentationRequest: ProcessInvitationResult.PresentationRequestReview
    ) = navManager.replaceCurrentWith(
        Destination.PresentationRequestReviewScreen(
            compatibleCredentials = presentationRequest.credentials,
            presentationRequestWithRaw = presentationRequest.request,
        )
    )

    private fun navigateToPresentationCredentialList(
        presentationRequest: ProcessInvitationResult.PresentationRequestCredentialList,
    ) = navManager.replaceCurrentWith(
        Destination.PresentationCredentialListScreen(
            compatibleCredentials = presentationRequest.credentials,
            presentationRequestWithRaw = presentationRequest.request,
        )
    )
}
