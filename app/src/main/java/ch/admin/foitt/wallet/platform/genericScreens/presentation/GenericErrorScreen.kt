package ch.admin.foitt.wallet.platform.genericScreens.presentation

import androidx.compose.foundation.layout.Spacer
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
import ch.admin.foitt.wallet.platform.preview.WalletAllScreenPreview
import ch.admin.foitt.wallet.theme.Sizes
import ch.admin.foitt.wallet.theme.WalletTexts
import ch.admin.foitt.wallet.theme.WalletTheme

@Composable
fun GenericErrorScreen(
    viewModel: GenericErrorViewModel,
) {
    GenericErrorScreenContent(
        image = viewModel.image,
        title = viewModel.title,
        subtitle = viewModel.subtitle,
        errorText = viewModel.errorText,
        errorDescription = viewModel.errorDescription,
        errorCode = viewModel.errorCode,
        onBack = viewModel::onClick,
    )
}

@Composable
private fun GenericErrorScreenContent(
    image: Int,
    title: Int,
    subtitle: Int,
    errorText: String?,
    errorDescription: Any?,
    errorCode: String?,
    onBack: () -> Unit,
) {
    WalletLayouts.ScrollableColumnWithPicture(
        stickyStartContent = {
            ScreenMainImage(
                iconRes = image,
                backgroundColor = WalletTheme.colorScheme.surfaceContainerLow,
            )
        },
        stickyBottomContent = {
            AdaptiveBottomButtonBar(
                buttons = listOf(
                    {
                        Buttons.FilledPrimary(
                            text = stringResource(R.string.global_error_backToHome_button),
                            onClick = onBack,
                        )
                    },
                ),
            )
        },
    ) {
        Spacer(modifier = Modifier.height(Sizes.s06))
        WalletTexts.TitleScreen(
            text = stringResource(title)
        )
        Spacer(modifier = Modifier.height(Sizes.s06))
        WalletTexts.BodyLarge(
            text = stringResource(subtitle)
        )
        Spacer(modifier = Modifier.height(Sizes.s06))

        errorText?.let {
            WalletTexts.BodyLarge(
                text = it
            )
        }
        val description = when (errorDescription) {
            is String -> errorDescription
            is Int -> stringResource(errorDescription)
            else -> null
        }
        description?.let {
            WalletTexts.BodyLarge(
                text = it,
            )
        }
        errorCode?.let {
            WalletTexts.BodyLarge(
                text = it
            )
        }
    }
}

@WalletAllScreenPreview
@Composable
private fun GenericErrorScreenPreview() {
    WalletTheme {
        GenericErrorScreenContent(
            image = R.drawable.wallet_ic_cross_circle_colored,
            title = R.string.presentation_error_title,
            subtitle = R.string.presentation_error_message,
            errorText = "invalid_request",
            errorDescription = R.string.tk_credentialOffer_error_invalidRequest_description,
            errorCode = "XY-123-1234",
            onBack = {},
        )
    }
}
