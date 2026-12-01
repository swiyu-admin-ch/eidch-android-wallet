package ch.admin.foitt.wallet.platform.composables

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import ch.admin.foitt.wallet.R
import ch.admin.foitt.wallet.platform.preview.WalletComponentPreview
import ch.admin.foitt.wallet.theme.Sizes
import ch.admin.foitt.wallet.theme.WalletTexts
import ch.admin.foitt.wallet.theme.WalletTheme

/**
 * General implementation for Pills in the Wallet's design.
 *
 * @param contentDescription replaces the text TalkBack reads for the badge. If null, [labelText] is read.
 * @param mergeDescendants if true, the pill is its own semantic element. Set to false when the pill is part of a
 * merging parent (e.g. a clickable list item), so its text is read as part of the parent.
 */
@Composable
fun WalletPill(
    labelText: String,
    modifier: Modifier = Modifier,
    contentColor: Color = WalletTheme.colorScheme.onLightPrimary,
    backgroundColor: Color = WalletTheme.colorScheme.lightPrimary,
    border: BorderStroke? = null,
    shape: Shape = RoundedCornerShape(Sizes.s10),
    size: WalletPillSize = WalletPillSize.Medium,
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    onClick: (() -> Unit)? = null,
    contentDescription: String? = null,
    mergeDescendants: Boolean = true,
) {
    Row(
        modifier = modifier
            .sizeIn(minHeight = size.minHeight)
            .clip(shape)
            .background(backgroundColor)
            .then(
                if (border != null) Modifier.border(border = border, shape = shape) else Modifier
            )
            .then(
                if (mergeDescendants) Modifier.semantics(mergeDescendants = true) {} else Modifier
            )
            .then(
                if (onClick != null) {
                    Modifier.clickable(onClick = onClick, role = Role.Button)
                } else {
                    Modifier
                }
            )
            .then(
                if (contentDescription != null) {
                    Modifier.clearAndSetSemantics {
                        this.contentDescription = contentDescription
                    }
                } else {
                    Modifier
                }
            )
            .padding(size.contentPadding),
        horizontalArrangement = Arrangement.spacedBy(Sizes.s01, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CompositionLocalProvider(LocalContentColor provides contentColor) {
            leadingIcon?.invoke()
            WalletTexts.LabelMedium(
                text = labelText,
                color = contentColor,
            )
            trailingIcon?.invoke()
        }
    }
}

@Immutable
data class WalletPillSize(
    val minHeight: Dp,
    val contentPadding: PaddingValues,
) {
    companion object {
        val Small = WalletPillSize(
            minHeight = Sizes.s06,
            contentPadding = PaddingValues(
                horizontal = Sizes.s03,
                vertical = Sizes.s01,
            )
        )

        val Medium = WalletPillSize(
            minHeight = Sizes.s08,
            contentPadding = PaddingValues(
                horizontal = Sizes.s04,
                vertical = Sizes.s01,
            ),
        )
    }
}

@Composable
private fun PreviewBadgeIcon(@DrawableRes icon: Int) {
    Icon(
        painter = painterResource(icon),
        contentDescription = null,
        modifier = Modifier.size(Sizes.s04)
    )
}

@WalletComponentPreview
@Composable
private fun WalletPillPreview() {
    WalletTheme {
        Column(
            modifier = Modifier
                .safeDrawingPadding()
                .padding(Sizes.s04),
            verticalArrangement = Arrangement.spacedBy(Sizes.s02)
        ) {
            WalletPill(
                labelText = "Filled",
            )
            WalletPill(
                labelText = "Leading icon",
                contentColor = WalletTheme.colorScheme.onLightTertiary,
                backgroundColor = WalletTheme.colorScheme.lightTertiary,
                leadingIcon = { PreviewBadgeIcon(R.drawable.wallet_ic_trusted) },
            )
            WalletPill(
                labelText = "Trailing icon",
                trailingIcon = { PreviewBadgeIcon(R.drawable.wallet_ic_info) },
                contentDescription = "Trailing icon, more information",
                onClick = {},
            )
            WalletPill(
                labelText = "Both icons",
                leadingIcon = { PreviewBadgeIcon(R.drawable.wallet_ic_trusted) },
                trailingIcon = { PreviewBadgeIcon(R.drawable.wallet_ic_chevron) },
                onClick = {},
            )
            WalletPill(
                labelText = "Filled with border",
                contentColor = WalletTheme.colorScheme.onLightOrange,
                backgroundColor = WalletTheme.colorScheme.calloutSurface,
                border = BorderStroke(Sizes.line01, WalletTheme.colorScheme.calloutBorder),
            )
            WalletPill(
                labelText = "Outlined",
                contentColor = WalletTheme.colorScheme.primary,
                backgroundColor = Color.Transparent,
                border = BorderStroke(Sizes.line01, WalletTheme.colorScheme.primary),
                leadingIcon = { PreviewBadgeIcon(R.drawable.wallet_ic_info) },
            )
        }
    }
}
