package ch.admin.foitt.wallet.feature.eIdRequestVerification.presentation

import androidx.activity.compose.BackHandler
import androidx.annotation.ArrayRes
import androidx.annotation.RawRes
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ch.admin.foitt.wallet.R
import ch.admin.foitt.wallet.feature.eIdRequestVerification.presentation.nfcScanner.EIdNfcScannerUiState
import ch.admin.foitt.wallet.feature.eIdRequestVerification.presentation.nfcScanner.NfcScannerChipDataReadingContent
import ch.admin.foitt.wallet.feature.eIdRequestVerification.presentation.nfcScanner.NfcScannerChipDetectionContent
import ch.admin.foitt.wallet.feature.eIdRequestVerification.presentation.nfcScanner.NfcScannerErrorContent
import ch.admin.foitt.wallet.feature.eIdRequestVerification.presentation.nfcScanner.NfcScannerFailureContent
import ch.admin.foitt.wallet.feature.eIdRequestVerification.presentation.nfcScanner.NfcScannerInfoContent
import ch.admin.foitt.wallet.feature.eIdRequestVerification.presentation.nfcScanner.NfcScannerLoadingContent
import ch.admin.foitt.wallet.feature.eIdRequestVerification.presentation.nfcScanner.NfcScannerNfcDisabledContent
import ch.admin.foitt.wallet.feature.eIdRequestVerification.presentation.nfcScanner.NfcScannerSuccessContent
import ch.admin.foitt.wallet.platform.preview.WalletAllScreenPreview
import ch.admin.foitt.wallet.platform.utils.LocalActivity
import ch.admin.foitt.wallet.platform.utils.LocalIntent
import ch.admin.foitt.wallet.platform.utils.OnLifecycleEventHandler
import ch.admin.foitt.wallet.theme.WalletTheme

@Composable
fun EIdNfcScannerScreen(viewModel: EIdNfcScannerViewModel) {
    val currentActivity = LocalActivity.current
    val currentIntent = LocalIntent.current
    val uiState = viewModel.uiState.collectAsStateWithLifecycle().value
    val uiConfig = viewModel.uiConfig.collectAsStateWithLifecycle().value

    OnLifecycleEventHandler { viewModel.onLifecycleEvent(it, currentActivity) }
    BackHandler { viewModel.onBack() }

    LaunchedEffect(currentIntent) {
        viewModel.onNewIntent(currentIntent)
    }

    EIdNfcScannerScreenContent(
        uiState = uiState,
        animationRes = uiConfig.animationRes,
        onStart = viewModel::onStartNfcScan,
        onStop = viewModel::resetNfcState,
        onEnableNfc = viewModel::onEnableNfc,
        onRetry = viewModel::onStartNfcScan,
        onClose = viewModel::onClose,
        titleText = uiConfig.titleRes,
        firstBodyText = uiConfig.firstBodyRes,
    )
}

@Composable
private fun EIdNfcScannerScreenContent(
    uiState: EIdNfcScannerUiState,
    @RawRes animationRes: Int,
    @StringRes titleText: Int,
    @ArrayRes firstBodyText: Int,
    onStart: () -> Unit,
    onStop: () -> Unit,
    onEnableNfc: () -> Unit,
    onRetry: () -> Unit,
    onClose: () -> Unit,
) = when (uiState) {
    is EIdNfcScannerUiState.Info -> NfcScannerInfoContent(
        onStart = onStart,
        titleText = titleText,
        firstBodyText = firstBodyText,
        animationRes = animationRes
    )
    is EIdNfcScannerUiState.Initializing -> NfcScannerLoadingContent()
    is EIdNfcScannerUiState.Scanning -> NfcScannerChipDetectionContent(
        onStop = onStop,
    )
    is EIdNfcScannerUiState.ReadingChipData -> NfcScannerChipDataReadingContent(
        onStop = onStop,
    )
    is EIdNfcScannerUiState.Success -> NfcScannerSuccessContent()
    is EIdNfcScannerUiState.NfcDisabled -> NfcScannerNfcDisabledContent(
        onEnableNfc = onEnableNfc,
    )
    is EIdNfcScannerUiState.Error -> NfcScannerErrorContent(
        onRetry = onRetry,
    )
    EIdNfcScannerUiState.Failure -> NfcScannerFailureContent(
        onClose = onClose,
        onRetry = onRetry,
    )
}

@Composable
@WalletAllScreenPreview
private fun EIdNfcScannerPreview() {
    WalletTheme {
        EIdNfcScannerScreenContent(
            uiState = EIdNfcScannerUiState.Info,
            onStart = {},
            onStop = {},
            onEnableNfc = {},
            onRetry = {},
            onClose = {},
            animationRes = R.raw.nfc_pass,
            titleText = R.string.eidRequest_nfcScan_passport_title,
            firstBodyText = R.array.eidRequest_nfcScan_passport_body,
        )
    }
}
