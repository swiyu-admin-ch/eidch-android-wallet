package ch.admin.foitt.wallet.platform.composables.presentation

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import ch.admin.foitt.wallet.platform.preview.WalletComponentPreview
import ch.admin.foitt.wallet.theme.Sizes
import ch.admin.foitt.wallet.theme.WalletTexts
import ch.admin.foitt.wallet.theme.WalletTheme

enum class ClusterHeadlineStyle {
    Section,
    Group,
    SubGroup,
}

object ClusterHeadlineDefaults {
    /**
     * The placement of a headline within its cluster; the inset from the edge of the screen stays
     * with whoever owns the surrounding list.
     */
    fun padding(style: ClusterHeadlineStyle): PaddingValues = when (style) {
        ClusterHeadlineStyle.Section -> PaddingValues(horizontal = Sizes.s04, vertical = Sizes.s01)
        ClusterHeadlineStyle.Group -> PaddingValues(start = Sizes.s04, top = Sizes.s06, end = Sizes.s04)
        ClusterHeadlineStyle.SubGroup -> PaddingValues(start = Sizes.s04, top = Sizes.s04, end = Sizes.s04)
    }
}

@Composable
fun ClusterHeadline(
    text: String,
    modifier: Modifier = Modifier,
    style: ClusterHeadlineStyle = ClusterHeadlineStyle.Section,
) {
    val headlineModifier = modifier.semantics { heading() }
    when (style) {
        ClusterHeadlineStyle.Section -> WalletTexts.TitleMediumEmphasized(
            text = text,
            modifier = headlineModifier,
            color = WalletTheme.colorScheme.secondary,
        )

        ClusterHeadlineStyle.Group -> WalletTexts.TitleLargeEmphasized(
            text = text,
            modifier = headlineModifier,
        )

        ClusterHeadlineStyle.SubGroup -> WalletTexts.TitleMediumEmphasized(
            text = text,
            modifier = headlineModifier,
        )
    }
}

@WalletComponentPreview
@Composable
private fun ClusterHeadlinePaddedPreview() {
    WalletTheme {
        Column {
            ClusterHeadlineStyle.entries.forEach { style ->
                ClusterHeadline(
                    text = style.name,
                    modifier = Modifier.padding(ClusterHeadlineDefaults.padding(style)),
                    style = style,
                )
            }
        }
    }
}
