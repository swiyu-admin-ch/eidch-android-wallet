package ch.admin.foitt.wallet.feature.credentialOffer.presentation.model

import androidx.compose.ui.graphics.Color
import ch.admin.foitt.wallet.platform.actorMetadata.presentation.model.ActorUiState
import ch.admin.foitt.wallet.platform.credential.presentation.model.CredentialCardState
import ch.admin.foitt.wallet.platform.credentialStatus.domain.model.CredentialDisplayStatus
import ch.admin.foitt.wallet.platform.ssi.domain.model.CredentialClaimCluster

data class CredentialOfferUiState(
    val issuer: ActorUiState,
    val credential: CredentialCardState,
    val claims: List<CredentialClaimCluster>,
) {
    companion object {
        val EMPTY = CredentialOfferUiState(
            issuer = ActorUiState.EMPTY,
            credential = CredentialCardState(
                credentialId = -1,
                status = CredentialDisplayStatus.Unknown,
                title = "",
                subtitle = null,
                logo = null,
                backgroundColor = Color.Transparent,
                contentColor = Color.Transparent,
                borderColor = Color.Transparent,
            ),
            claims = emptyList(),
        )
    }
}
