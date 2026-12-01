package ch.admin.foitt.wallet.feature.eIdApplicationProcess.presentation

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ch.admin.foitt.wallet.R
import ch.admin.foitt.wallet.feature.eIdApplicationProcess.presentation.model.NoChipDocumentUiState
import ch.admin.foitt.wallet.platform.composables.AdaptiveBottomButtonBar
import ch.admin.foitt.wallet.platform.composables.Buttons
import ch.admin.foitt.wallet.platform.composables.presentation.ScreenMainImage
import ch.admin.foitt.wallet.platform.composables.presentation.layout.ScrollableColumnWithPicture
import ch.admin.foitt.wallet.platform.composables.presentation.layout.WalletLayouts
import ch.admin.foitt.wallet.platform.preview.WalletDefaultPreview
import ch.admin.foitt.wallet.theme.Sizes
import ch.admin.foitt.wallet.theme.WalletTexts
import ch.admin.foitt.wallet.theme.WalletTheme

@Composable
internal fun EIdNoChipDocumentScreen(viewModel: EIdNoChipDocumentViewModel) {
    BackHandler(onBack = viewModel::onClose)

    EIdNoChipDocumentScreenContent(
        uiState = viewModel.uiState.collectAsStateWithLifecycle().value,
        onOpenOnSiteRequest = viewModel::onOpenOnSiteRequest,
        onUseSwissPassport = viewModel::onUseSwissPassport,
        onClose = viewModel::onClose,
    )
}

@Composable
private fun EIdNoChipDocumentScreenContent(
    uiState: NoChipDocumentUiState,
    onOpenOnSiteRequest: () -> Unit,
    onUseSwissPassport: () -> Unit,
    onClose: () -> Unit,
) {
    WalletLayouts.ScrollableColumnWithPicture(
        stickyStartContent = {
            ScreenMainImage(
                iconRes = uiState.iconRes,
                backgroundColor = WalletTheme.colorScheme.surfaceContainerLow
            )
        },
        stickyBottomContent = {
            AdaptiveBottomButtonBar(
                buttons = when (uiState) {
                    NoChipDocumentUiState.SwissIdCard -> listOf(
                        {
                            Buttons.FilledPrimary(
                                text = stringResource(R.string.eidRequest_noChipDocument_usePassport_button),
                                onClick = onUseSwissPassport,
                            )
                        },
                        {
                            Buttons.TonalSecondary(
                                text = stringResource(R.string.eidRequest_noChipDocument_onSiteRequest_button),
                                onClick = onOpenOnSiteRequest,
                            )
                        },
                    )

                    NoChipDocumentUiState.ResidentPermit -> listOf(
                        {
                            Buttons.FilledPrimary(
                                text = stringResource(R.string.eidRequest_noChipDocument_onSiteRequest_button),
                                onClick = onOpenOnSiteRequest,
                            )
                        },
                        {
                            Buttons.TonalSecondary(
                                text = stringResource(R.string.eidRequest_noChipDocument_skip_button),
                                onClick = onClose,
                            )
                        },
                    )
                },
            )
        }
    ) {
        Spacer(modifier = Modifier.height(Sizes.s06))

        WalletTexts.TitleScreen(
            text = stringResource(id = uiState.titleRes),
        )

        Spacer(modifier = Modifier.height(Sizes.s06))

        WalletTexts.BodyLarge(
            modifier = Modifier.fillMaxWidth(),
            text = stringResource(id = uiState.bodyRes),
        )
    }
}

private class NoChipDocumentUiStatePreviewParams : PreviewParameterProvider<NoChipDocumentUiState> {
    override val values = sequenceOf(
        NoChipDocumentUiState.SwissIdCard,
        NoChipDocumentUiState.ResidentPermit,
    )
}

@WalletDefaultPreview
@Composable
private fun EIdNoChipDocumentScreenPreview(
    @PreviewParameter(NoChipDocumentUiStatePreviewParams::class) uiState: NoChipDocumentUiState,
) {
    WalletTheme {
        EIdNoChipDocumentScreenContent(
            uiState = uiState,
            onOpenOnSiteRequest = {},
            onUseSwissPassport = {},
            onClose = {},
        )
    }
}
