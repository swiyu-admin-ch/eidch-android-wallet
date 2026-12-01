package ch.admin.foitt.wallet.feature.credentialDetail.presentation.composables

import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.VisibilityThreshold
import androidx.compose.animation.core.spring
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.IntOffset
import ch.admin.foitt.wallet.R
import ch.admin.foitt.wallet.feature.credentialDetail.presentation.model.RefreshToastEvent
import ch.admin.foitt.wallet.platform.composables.Toast
import ch.admin.foitt.wallet.platform.composables.presentation.horizontalSafeDrawing
import ch.admin.foitt.wallet.theme.Sizes
import ch.admin.foitt.wallet.theme.WalletTheme

@Composable
private fun CredentialRefreshSuccessToast(
    @StringRes message: Int,
    modifier: Modifier = Modifier,
) = Toast(
    text = message,
    backgroundColor = WalletTheme.colorScheme.lightTertiary,
    textColor = WalletTheme.colorScheme.onLightTertiary,
    iconStart = R.drawable.wallet_ic_circled_checkmark,
    iconStartColor = WalletTheme.colorScheme.onLightTertiary,
    isSnackBarDesign = true,
    modifier = modifier,
)

@Composable
private fun CredentialRefreshErrorToast(
    @StringRes message: Int,
    modifier: Modifier = Modifier,
) = Toast(
    text = message,
    backgroundColor = WalletTheme.colorScheme.lightErrorFixed,
    textColor = WalletTheme.colorScheme.onLightErrorFixed,
    iconStart = R.drawable.wallet_ic_error,
    iconStartColor = WalletTheme.colorScheme.onLightErrorFixed,
    isSnackBarDesign = true,
    modifier = modifier,
)

@Composable
fun BoxScope.CredentialRefreshToast(
    toastEvent: RefreshToastEvent,
    modifier: Modifier = Modifier,
) = AnimatedVisibility(
    visible = toastEvent != RefreshToastEvent.None,
    modifier = modifier
        .align(Alignment.BottomCenter)
        .horizontalSafeDrawing(),
    label = "credentialRefreshToast",
    enter = slideInVertically(
        animationSpec = spring(
            stiffness = Spring.StiffnessMediumLow,
            visibilityThreshold = IntOffset.VisibilityThreshold,
        ),
        initialOffsetY = { fullHeight -> fullHeight },
    ),
    exit = slideOutVertically(
        animationSpec = spring(
            stiffness = Spring.StiffnessMediumLow,
            visibilityThreshold = IntOffset.VisibilityThreshold,
        ),
        targetOffsetY = { fullHeight -> fullHeight },
    ),
) {
    var lastToastEvent: RefreshToastEvent by remember {
        mutableStateOf(RefreshToastEvent.None)
    }
    if (toastEvent != RefreshToastEvent.None) {
        lastToastEvent = toastEvent
    }

    val modifier = Modifier
        .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom))
        .padding(start = Sizes.s08, end = Sizes.s08, bottom = Sizes.s06)

    when (val event = lastToastEvent) {
        RefreshToastEvent.None -> {}
        is RefreshToastEvent.Success -> CredentialRefreshSuccessToast(event.message, modifier)
        is RefreshToastEvent.Failure -> CredentialRefreshErrorToast(event.message, modifier)
    }
}
