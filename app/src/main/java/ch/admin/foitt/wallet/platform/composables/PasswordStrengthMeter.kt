package ch.admin.foitt.wallet.platform.composables

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.LayoutDirection
import ch.admin.foitt.swiyu.shared.passwordstrengthestimator.model.PasswordStrength
import ch.admin.foitt.wallet.R
import ch.admin.foitt.wallet.platform.preview.WalletComponentPreview
import ch.admin.foitt.wallet.theme.Sizes
import ch.admin.foitt.wallet.theme.WalletTexts
import ch.admin.foitt.wallet.theme.WalletTheme

@Composable
fun PasswordStrengthMeter(
    strength: PasswordStrength?,
    modifier: Modifier = Modifier,
    textColor: Color = WalletTheme.colorScheme.onSurfaceVariant,
    trackColor: Color = WalletTheme.colorScheme.strengthMeterTrack,
) {
    val progress by animateFloatAsState(
        targetValue = strength.progress(),
        animationSpec = tween(durationMillis = 400, easing = FastOutSlowInEasing),
        label = "strengthProgress",
    )
    val barColor by animateColorAsState(
        targetValue = strength.barColor(),
        animationSpec = tween(durationMillis = 400, easing = FastOutSlowInEasing),
        label = "strengthColor",
    )

    Column(
        modifier = modifier.semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite },
        verticalArrangement = Arrangement.spacedBy(Sizes.s01),
    ) {
        WalletTexts.LabelLarge(
            text = stringResource(strength.labelRes()),
            color = textColor,
        )
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(Sizes.s01)
                .clip(RoundedCornerShape(Sizes.cornerLarge)),
        ) {
            val y = size.height / 2
            val isLtr = layoutDirection == LayoutDirection.Ltr
            val barEnd = size.width * progress
            val start = Offset(if (isLtr) 0f else size.width, y)
            val end = Offset(if (isLtr) barEnd else size.width - barEnd, y)

            drawLine(trackColor, Offset(0f, y), Offset(size.width, y), size.height)
            if (progress > 0f) {
                drawLine(barColor, start, end, size.height)
            }
        }
    }
}

@Composable
private fun PasswordStrength?.barColor(): Color = when (this) {
    null,
    PasswordStrength.WEAK -> WalletTheme.colorScheme.strengthMeterWeak

    PasswordStrength.MODERATE -> WalletTheme.colorScheme.strengthMeterModerate
    PasswordStrength.STRONG -> WalletTheme.colorScheme.strengthMeterStrong
}

private fun PasswordStrength?.progress(): Float = when (this) {
    PasswordStrength.WEAK -> 1f / 3f
    PasswordStrength.MODERATE -> 2f / 3f
    PasswordStrength.STRONG -> 1f
    null -> 0f
}

private fun PasswordStrength?.labelRes(): Int = when (this) {
    PasswordStrength.WEAK -> R.string.passwordMeter_strength_weak
    PasswordStrength.MODERATE -> R.string.passwordMeter_strength_moderate
    PasswordStrength.STRONG -> R.string.passwordMeter_strength_strong
    null -> R.string.passwordMeter_strength_empty
}

@WalletComponentPreview
@Composable
private fun PasswordStrengthMeterPreview() {
    WalletTheme {
        Column(
            modifier = Modifier.padding(Sizes.s04),
            verticalArrangement = Arrangement.spacedBy(Sizes.s04),
        ) {
            (listOf(null) + PasswordStrength.entries).forEach { strength ->
                PasswordStrengthMeter(strength = strength)
            }
        }
    }
}

@WalletComponentPreview
@Composable
private fun PasswordStrengthMeterAnimationPreview() {
    WalletTheme {
        var strength by remember { mutableStateOf<PasswordStrength?>(null) }
        Column(
            modifier = Modifier.padding(Sizes.s04),
            verticalArrangement = Arrangement.spacedBy(Sizes.s04),
        ) {
            PasswordStrengthMeter(strength = strength)
            Row(horizontalArrangement = Arrangement.spacedBy(Sizes.s02)) {
                (listOf(null) + PasswordStrength.entries).forEach { entry ->
                    TextButton(onClick = { strength = entry }) {
                        Text(text = entry?.name ?: "EMPTY")
                    }
                }
            }
        }
    }
}
