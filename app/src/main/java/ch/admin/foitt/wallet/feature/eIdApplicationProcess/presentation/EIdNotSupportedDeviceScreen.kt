package ch.admin.foitt.wallet.feature.eIdApplicationProcess.presentation

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import ch.admin.foitt.wallet.R
import ch.admin.foitt.wallet.platform.composables.AdaptiveBottomButtonBar
import ch.admin.foitt.wallet.platform.composables.Buttons
import ch.admin.foitt.wallet.platform.composables.presentation.ScreenMainImage
import ch.admin.foitt.wallet.platform.composables.presentation.layout.ScrollableColumnWithPicture
import ch.admin.foitt.wallet.platform.composables.presentation.layout.WalletLayouts
import ch.admin.foitt.wallet.platform.eIdApplicationProcess.domain.model.EIdUnsupportedDeviceReason
import ch.admin.foitt.wallet.platform.preview.WalletAllScreenPreview
import ch.admin.foitt.wallet.theme.Sizes
import ch.admin.foitt.wallet.theme.WalletTexts
import ch.admin.foitt.wallet.theme.WalletTheme

@Composable
internal fun EIdNotSupportedDeviceScreen(
    viewModel: EIdNotSupportedDeviceViewModel,
) {
    EIdNotSupportedDeviceScreenContent(
        reason = viewModel.reason,
        onClose = viewModel::onClose
    )
}

@Composable
private fun EIdNotSupportedDeviceScreenContent(
    reason: EIdUnsupportedDeviceReason,
    onClose: () -> Unit,
) {
    WalletLayouts.ScrollableColumnWithPicture(
        stickyStartContent = {
            ScreenMainImage(
                iconRes = R.drawable.wallet_ic_not_supported,
                backgroundColor = WalletTheme.colorScheme.surfaceContainerLow
            )
        },
        stickyBottomContent = {
            AdaptiveBottomButtonBar(
                buttons = listOf(
                    {
                        Buttons.FilledPrimary(
                            text = stringResource(R.string.tk_getEid_notSupported_primaryButton),
                            onClick = onClose,
                        )
                    },
                ),
            )
        }
    ) {
        Spacer(modifier = Modifier.height(Sizes.s06))
        WalletTexts.TitleScreen(
            text = stringResource(reason.titleRes),
        )
        Spacer(modifier = Modifier.height(Sizes.s06))
        WalletTexts.BodyLarge(
            modifier = Modifier.fillMaxWidth(),
            text = stringResource(reason.bodyRes),
        )
    }
}

private val EIdUnsupportedDeviceReason.titleRes get() = when (this) {
    EIdUnsupportedDeviceReason.NoGyroscope -> R.string.tk_getEid_notSupported_gyroscope_title
    EIdUnsupportedDeviceReason.NoNFC -> R.string.tk_getEid_notSupported_nfc_title
}

private val EIdUnsupportedDeviceReason.bodyRes get() = when (this) {
    EIdUnsupportedDeviceReason.NoGyroscope -> R.string.tk_getEid_notSupported_gyroscope_body
    EIdUnsupportedDeviceReason.NoNFC -> R.string.tk_getEid_notSupported_nfc_body
}

@WalletAllScreenPreview
@Composable
private fun EIdNotSupportedDeviceScreenPreview() {
    WalletTheme {
        EIdNotSupportedDeviceScreenContent(
            reason = EIdUnsupportedDeviceReason.NoGyroscope,
            onClose = {},
        )
    }
}
