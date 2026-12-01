package ch.admin.foitt.wallet.feature.eIdApplicationProcess.presentation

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
import ch.admin.foitt.wallet.feature.eIdApplicationProcess.presentation.model.OnSiteProcessUiState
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
internal fun EIdOnSiteProcessScreen(viewModel: EIdOnSiteProcessViewModel) {
    EIdOnSiteProcessScreenContent(
        uiState = viewModel.uiState.collectAsStateWithLifecycle().value,
        onOpenOnSiteRequest = viewModel::onOpenOnSiteRequest,
        onUseSwissPassport = viewModel::onUseSwissPassport,
    )
}

@Composable
private fun EIdOnSiteProcessScreenContent(
    uiState: OnSiteProcessUiState,
    onOpenOnSiteRequest: () -> Unit,
    onUseSwissPassport: () -> Unit,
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
                    OnSiteProcessUiState.SwissIdCard -> listOf(
                        {
                            Buttons.FilledPrimary(
                                text = stringResource(R.string.eidRequest_onSiteProcess_usePassport_button),
                                onClick = onUseSwissPassport,
                            )
                        },
                        {
                            Buttons.TonalSecondary(
                                text = stringResource(R.string.eidRequest_onSiteProcess_onSiteRequest_button),
                                onClick = onOpenOnSiteRequest,
                            )
                        },
                    )

                    OnSiteProcessUiState.ResidentPermit -> listOf(
                        {
                            Buttons.FilledPrimary(
                                text = stringResource(R.string.eidRequest_onSiteProcess_onSiteRequest_button),
                                onClick = onOpenOnSiteRequest,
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

private class OnSiteProcessUiStatePreviewParams : PreviewParameterProvider<OnSiteProcessUiState> {
    override val values = sequenceOf(
        OnSiteProcessUiState.ResidentPermit,
        OnSiteProcessUiState.SwissIdCard,
    )
}

@WalletDefaultPreview
@Composable
private fun EIdOnSiteProcessScreenPreview(
    @PreviewParameter(OnSiteProcessUiStatePreviewParams::class) uiState: OnSiteProcessUiState,
) {
    WalletTheme {
        EIdOnSiteProcessScreenContent(
            uiState = uiState,
            onOpenOnSiteRequest = {},
            onUseSwissPassport = {},
        )
    }
}
