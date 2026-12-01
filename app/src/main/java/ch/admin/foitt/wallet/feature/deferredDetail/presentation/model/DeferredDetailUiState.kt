package ch.admin.foitt.wallet.feature.deferredDetail.presentation.model

import androidx.compose.ui.graphics.Color
import ch.admin.foitt.wallet.platform.actorMetadata.domain.model.ActorType
import ch.admin.foitt.wallet.platform.actorMetadata.presentation.model.ActorUiState
import ch.admin.foitt.wallet.platform.credential.presentation.model.CredentialCardState
import ch.admin.foitt.wallet.platform.trustRegistry.domain.model.ActorComplianceState
import ch.admin.foitt.wallet.platform.trustRegistry.domain.model.TrustStatus

data class DeferredDetailUiState(
    val credential: CredentialCardState,
    val issuer: ActorUiState
) {
    companion object {
        val EMPTY = DeferredDetailUiState(
            credential = CredentialCardState(
                credentialId = -1,
                status = null,
                title = "",
                subtitle = null,
                logo = null,
                backgroundColor = Color.Transparent,
                contentColor = Color.Transparent,
                borderColor = Color.Transparent,
                deferredStatus = null
            ),
            issuer = ActorUiState(
                name = null,
                painter = null,
                trustStatus = TrustStatus.UNKNOWN,
                actorType = ActorType.UNKNOWN,
                actorComplianceState = ActorComplianceState.NOT_REPORTED,
                nonComplianceReason = null,
            )
        )
    }
}
