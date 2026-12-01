package ch.admin.foitt.wallet.platform.invitation.domain.model

import ch.admin.foitt.openid4vc.domain.model.credentialoffer.CredentialOffer
import ch.admin.foitt.wallet.platform.credentialPresentation.domain.model.CompatibleCredential
import ch.admin.foitt.wallet.platform.credentialPresentation.domain.model.PresentationRequestWithRaw

sealed interface ProcessInvitationResult {
    data class CredentialOfferReceived(
        val credentialOffer: CredentialOffer,
    ) : ProcessInvitationResult
    data class PresentationRequest(
        val credential: CompatibleCredential,
        val request: PresentationRequestWithRaw,
    ) : ProcessInvitationResult
    data class PresentationRequestCredentialList(
        val credentials: Set<CompatibleCredential>,
        val request: PresentationRequestWithRaw,
    ) : ProcessInvitationResult
    data class PresentationRequestReview(
        val credentials: Set<CompatibleCredential>,
        val request: PresentationRequestWithRaw,
    ) : ProcessInvitationResult
}
