package ch.admin.foitt.wallet.platform.announcement.presentation

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import ch.admin.foitt.wallet.R
import ch.admin.foitt.wallet.platform.composables.AdaptiveBottomButtonBar
import ch.admin.foitt.wallet.platform.composables.Buttons
import ch.admin.foitt.wallet.platform.composables.presentation.ScreenMainImage
import ch.admin.foitt.wallet.platform.composables.presentation.layout.ScrollableColumnWithPicture
import ch.admin.foitt.wallet.platform.composables.presentation.layout.WalletLayouts
import ch.admin.foitt.wallet.platform.preview.WalletAllScreenPreview
import ch.admin.foitt.wallet.theme.Sizes
import ch.admin.foitt.wallet.theme.WalletTexts
import ch.admin.foitt.wallet.theme.WalletTheme

@Composable
fun AnnouncementScreen(
    viewModel: AnnouncementViewModel,
) {
    val announcement = viewModel.announcement ?: return
    AnnouncementScreenContent(
        title = stringResource(id = announcement.detailTitle),
        body = stringResource(id = announcement.detailBody),
        image = announcement.detailImage,
        onClose = viewModel::onClose,
    )
}

@Composable
private fun AnnouncementScreenContent(
    title: String,
    body: String,
    @DrawableRes image: Int,
    onClose: () -> Unit,
) {
    WalletLayouts.ScrollableColumnWithPicture(
        modifier = Modifier.padding(top = Sizes.s16),
        stickyStartContent = {
            ScreenMainImage(
                iconRes = image,
                backgroundColor = WalletTheme.colorScheme.surfaceContainerLow
            )
        },
        stickyBottomContent = {
            AdaptiveBottomButtonBar(
                buttons = listOf(
                    {
                        Buttons.FilledPrimary(
                            text = stringResource(id = R.string.tk_home_announcement_close_button),
                            onClick = onClose,
                        )
                    }
                )
            )
        }
    ) {
        Spacer(modifier = Modifier.height(Sizes.s06))
        WalletTexts.TitleScreen(
            text = title,
        )
        Spacer(modifier = Modifier.height(Sizes.s04))
        WalletTexts.BodyLarge(
            text = body,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@WalletAllScreenPreview
@Composable
private fun AnnouncementScreenPreview() {
    WalletTheme {
        AnnouncementScreenContent(
            title = "Test credentials removed",
            body = "All test credentials, including Beta-IDs, have been removed from swiyu Wallet.",
            image = R.drawable.wallet_ic_credential_removed_colored,
            onClose = {},
        )
    }
}
