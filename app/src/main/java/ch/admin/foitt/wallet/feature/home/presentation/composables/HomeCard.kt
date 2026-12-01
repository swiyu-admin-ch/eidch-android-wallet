package ch.admin.foitt.wallet.feature.home.presentation.composables

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import ch.admin.foitt.wallet.R
import ch.admin.foitt.wallet.platform.composables.Buttons
import ch.admin.foitt.wallet.platform.composables.presentation.spaceBarKeyClickable
import ch.admin.foitt.wallet.platform.credential.presentation.CredentialCardVerySmallSquare
import ch.admin.foitt.wallet.platform.preview.WalletComponentPreview
import ch.admin.foitt.wallet.platform.utils.TraversalIndex
import ch.admin.foitt.wallet.platform.utils.setIsTraversalGroup
import ch.admin.foitt.wallet.platform.utils.traversalIndex
import ch.admin.foitt.wallet.theme.Sizes
import ch.admin.foitt.wallet.theme.WalletTexts
import ch.admin.foitt.wallet.theme.WalletTheme

@Composable
fun HomeCard(
    modifier: Modifier = Modifier,
    leadingContent: @Composable () -> Unit,
    title: String,
    body: String,
    buttonText: String? = null,
    useTertiaryButton: Boolean = true,
    onButtonClick: () -> Unit = {},
    onClose: (() -> Unit)? = null,
    closeContentDescription: String = stringResource(R.string.tk_global_close_alt),
) = Surface(
    modifier = modifier.setIsTraversalGroup(true),
    color = WalletTheme.colorScheme.listItemBackground,
    shape = RoundedCornerShape(Sizes.s05),
) {
    Row(
        modifier = Modifier.padding(Sizes.s06),
    ) {
        leadingContent()
        Spacer(modifier = Modifier.width(Sizes.s04))
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.Top,
            horizontalAlignment = Alignment.Start
        ) {
            WalletTexts.TitleSmall(
                modifier = Modifier
                    .semantics { heading() }
                    .traversalIndex(TraversalIndex.HIGH1),
                text = title
            )
            WalletTexts.LabelLarge(
                modifier = Modifier.traversalIndex(TraversalIndex.HIGH2),
                text = body
            )
            buttonText?.let {
                Spacer(modifier = Modifier.height(Sizes.s04))
                if (useTertiaryButton) {
                    Buttons.FilledTertiary(
                        modifier = Modifier
                            .fillMaxWidth()
                            .traversalIndex(TraversalIndex.HIGH3),
                        text = buttonText,
                        onClick = onButtonClick,
                        isSmall = true
                    )
                } else {
                    Buttons.FilledPrimary(
                        modifier = Modifier
                            .fillMaxWidth()
                            .traversalIndex(TraversalIndex.HIGH3),
                        text = buttonText,
                        onClick = onButtonClick,
                        isSmall = true
                    )
                }
            }
        }
        onClose?.let {
            Spacer(modifier = Modifier.width(Sizes.s04))
            IconButton(
                modifier = Modifier
                    .size(Sizes.s08)
                    .padding(Sizes.s01)
                    .spaceBarKeyClickable(onClose),
                onClick = onClose,
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.wallet_ic_cross),
                    contentDescription = closeContentDescription,
                    tint = WalletTheme.colorScheme.onSecondaryContainer,
                )
            }
        }
    }
}

@WalletComponentPreview
@Composable
private fun HomeCardPreview() {
    WalletTheme {
        HomeCard(
            leadingContent = { CredentialCardVerySmallSquare() },
            title = "Title",
            body = "Body",
            buttonText = "Button",
            onClose = {},
        )
    }
}
