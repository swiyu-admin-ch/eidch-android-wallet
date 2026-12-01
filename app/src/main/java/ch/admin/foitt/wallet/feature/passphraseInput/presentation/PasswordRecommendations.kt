package ch.admin.foitt.wallet.feature.passphraseInput.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import ch.admin.foitt.wallet.R
import ch.admin.foitt.wallet.theme.Sizes
import ch.admin.foitt.wallet.theme.WalletTexts
import ch.admin.foitt.wallet.theme.WalletTheme

@Composable
fun PasswordRecommendations(
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(Sizes.s01)
    ) {
        WalletTexts.BodySmallBold(
            text = stringResource(R.string.changepassword_recommendations_items_title),
            color = WalletTheme.colorScheme.onSurface,
        )
        stringArrayResource(R.array.changepassword_recommendations_items_body).forEach { recommendation ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics(mergeDescendants = true) {},
                horizontalArrangement = Arrangement.spacedBy(Sizes.s02),
            ) {
                WalletTexts.BodySmall(
                    text = "•",
                    color = WalletTheme.colorScheme.onSurfaceVariant,
                )
                WalletTexts.BodySmall(
                    text = recommendation,
                    color = WalletTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
