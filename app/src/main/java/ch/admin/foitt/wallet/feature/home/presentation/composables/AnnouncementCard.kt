package ch.admin.foitt.wallet.feature.home.presentation.composables

import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import ch.admin.foitt.wallet.R
import ch.admin.foitt.wallet.platform.preview.WalletComponentPreview
import ch.admin.foitt.wallet.theme.WalletTheme

@Composable
fun AnnouncementCard(
    modifier: Modifier = Modifier,
    title: String,
    body: String,
    onMoreInfo: () -> Unit,
    onClose: () -> Unit,
) = HomeCard(
    modifier = modifier,
    leadingContent = {
        Icon(
            painter = painterResource(id = R.drawable.wallet_ic_info),
            contentDescription = null,
            tint = WalletTheme.colorScheme.onSurface,
        )
    },
    title = title,
    body = body,
    buttonText = stringResource(R.string.tk_home_announcement_moreInfo_button),
    onButtonClick = onMoreInfo,
    onClose = onClose,
)

@WalletComponentPreview
@Composable
private fun AnnouncementCardPreview() {
    WalletTheme {
        AnnouncementCard(
            title = "Test credentials removed",
            body = "All test credentials, including Beta-IDs, have been removed from swiyu Wallet.",
            onMoreInfo = {},
            onClose = {},
        )
    }
}
