package ch.admin.foitt.wallet.feature.credentialOffer.presentation

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ch.admin.foitt.wallet.R
import ch.admin.foitt.wallet.platform.actorMetadata.domain.model.ActorType
import ch.admin.foitt.wallet.platform.actorMetadata.presentation.model.ActorUiState
import ch.admin.foitt.wallet.platform.badges.presentation.BadgeBottomSheet
import ch.admin.foitt.wallet.platform.credential.presentation.CredentialActionFeedbackCard
import ch.admin.foitt.wallet.platform.preview.WalletAllScreenPreview
import ch.admin.foitt.wallet.platform.trustRegistry.domain.model.ActorComplianceState
import ch.admin.foitt.wallet.platform.trustRegistry.domain.model.TrustStatus
import ch.admin.foitt.wallet.theme.WalletTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeclineCredentialOfferScreen(
    viewModel: DeclineCredentialOfferViewModel,
) {
    val badgeBottomSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val badgeBottomSheet = viewModel.badgeBottomSheet.collectAsStateWithLifecycle().value
    if (badgeBottomSheet != null) {
        BadgeBottomSheet(
            sheetState = badgeBottomSheetState,
            badgeBottomSheetUiState = badgeBottomSheet,
            onDismiss = viewModel::onDismissBottomSheet
        )
    }
    DeclineCredentialOfferScreenContent(
        nonComplianceEnabled = viewModel.nonComplianceEnabled,
        isLoading = viewModel.isLoading.collectAsStateWithLifecycle().value,
        issuer = viewModel.uiState.collectAsStateWithLifecycle().value.issuer,
        onActorNameTap = viewModel::onActorNameTap,
        onReportedActorInfo = viewModel::onReportedActorInfo,
        onCancel = viewModel::onCancel,
        onDecline = viewModel::onDecline,
        onDeclineAndReport = viewModel::onDeclineAndReport
    )
}

@Composable
private fun DeclineCredentialOfferScreenContent(
    nonComplianceEnabled: Boolean,
    isLoading: Boolean,
    issuer: ActorUiState,
    onActorNameTap: () -> Unit,
    onReportedActorInfo: () -> Unit,
    onCancel: () -> Unit,
    onDecline: () -> Unit,
    onDeclineAndReport: () -> Unit,
) {
    CredentialActionFeedbackCard(
        isLoading = isLoading,
        issuer = issuer,
        contentTextFirstParagraphText = stringResource(R.string.tk_receive_declineOffer_primary),
        contentTextSecondParagraphText = stringResource(R.string.tk_receive_declineOffer_secondary),
        iconAlwaysVisible = false,
        contentIcon = R.drawable.wallet_ic_circular_questionmark,
        primaryButtonText = stringResource(R.string.tk_receive_declineOffer_primaryButton),
        secondaryButtonText = R.string.tk_global_cancel,
        ternaryButtonText = if (nonComplianceEnabled) R.string.tk_receive_declineOffer_ternaryButton else null,
        onActorNameTap = onActorNameTap,
        onReportedActorInfo = onReportedActorInfo,
        onPrimaryButton = onDecline,
        onSecondaryButton = onCancel,
        onTernaryButton = onDeclineAndReport
    )
}

@WalletAllScreenPreview
@Composable
private fun DeclineCredentialOfferScreenContentPreview() {
    WalletTheme {
        DeclineCredentialOfferScreenContent(
            nonComplianceEnabled = true,
            isLoading = false,
            issuer = ActorUiState(
                name = "Test Issuer",
                painter = painterResource(id = R.drawable.wallet_ic_scan_person),
                trustStatus = TrustStatus.TRUSTED,
                actorType = ActorType.ISSUER,
                actorComplianceState = ActorComplianceState.REPORTED,
                nonComplianceReason = "report reason",
            ),
            onActorNameTap = {},
            onReportedActorInfo = {},
            onCancel = {},
            onDecline = {},
            onDeclineAndReport = {},
        )
    }
}
