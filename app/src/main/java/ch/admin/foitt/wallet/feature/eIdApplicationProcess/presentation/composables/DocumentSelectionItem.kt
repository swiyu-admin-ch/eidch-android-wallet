package ch.admin.foitt.wallet.feature.eIdApplicationProcess.presentation.composables

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import ch.admin.foitt.wallet.R
import ch.admin.foitt.wallet.platform.composables.WalletPill
import ch.admin.foitt.wallet.platform.composables.WalletPillSize
import ch.admin.foitt.wallet.platform.composables.presentation.clusterLazyListItem
import ch.admin.foitt.wallet.platform.preview.WalletComponentPreview
import ch.admin.foitt.wallet.theme.Sizes
import ch.admin.foitt.wallet.theme.WalletListItems
import ch.admin.foitt.wallet.theme.WalletTexts
import ch.admin.foitt.wallet.theme.WalletTheme

fun LazyListScope.documentSelectionItem(
    isFirst: Boolean,
    isLast: Boolean,
    @DrawableRes image: Int,
    @StringRes title: Int,
    @StringRes subtitle: Int? = null,
    onClick: () -> Unit,
    overlineContent: (@Composable () -> Unit)? = null,
) {
    clusterLazyListItem(
        isFirstItem = isFirst,
        isLastItem = isLast,
        divider = {
            WalletListItems.InsetDivider(start = Sizes.s04 + Sizes.s20 + Sizes.s03)
        }
    ) {
        Row(
            modifier = Modifier
                .clickable(onClick = onClick)
                .padding(horizontal = Sizes.s04, vertical = Sizes.s03),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Image(
                painter = painterResource(id = image),
                contentDescription = null,
                modifier = Modifier.size(Sizes.s20)
            )

            Spacer(modifier = Modifier.width(Sizes.s03))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                if (overlineContent != null) {
                    overlineContent()
                    Spacer(modifier = Modifier.height(Sizes.s01))
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f)
                    ) {
                        WalletTexts.BodyLarge(
                            text = stringResource(title),
                            modifier = Modifier.semantics { heading() },
                            color = WalletTheme.colorScheme.onSurface,
                        )

                        if (subtitle != null) {
                            WalletTexts.BodySmall(
                                text = stringResource(subtitle)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(Sizes.s04))

                    Icon(
                        modifier = Modifier.size(Sizes.s06),
                        painter = painterResource(id = R.drawable.wallet_ic_chevron),
                        contentDescription = null,
                        tint = WalletTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@WalletComponentPreview
@Composable
private fun DocumentSelectionItemPreview() {
    WalletTheme {
        LazyColumn(
            modifier = Modifier.background(WalletTheme.colorScheme.surfaceContainerLow),
            contentPadding = PaddingValues(Sizes.s04),
        ) {
            documentSelectionItem(
                isFirst = true,
                isLast = false,
                image = R.drawable.wallet_ic_id_card,
                title = R.string.eidRequest_documentTypeSelection_swissCitizen_cellTitle,
                onClick = {},
            )
            documentSelectionItem(
                isFirst = false,
                isLast = true,
                image = R.drawable.wallet_ic_id_card,
                title = R.string.eidRequest_documentTypeSelection_swissCitizen_cellTitle,
                subtitle = R.string.eidRequest_documentTypeSelection_swissCitizen_cellBody,
                overlineContent = {
                    WalletPill(
                        labelText = "Overline Pill",
                        size = WalletPillSize.Small,
                        mergeDescendants = false,
                    )
                },
                onClick = {},
            )
        }
    }
}
