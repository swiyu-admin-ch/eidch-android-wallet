package ch.admin.foitt.wallet.feature.backup.presentation

import android.content.ClipData
import android.os.Build
import android.view.WindowManager
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ClipEntry
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ch.admin.foitt.wallet.R
import ch.admin.foitt.wallet.platform.backup.domain.model.BackupFlow
import ch.admin.foitt.wallet.platform.composables.AdaptiveBottomButtonBar
import ch.admin.foitt.wallet.platform.composables.Buttons
import ch.admin.foitt.wallet.platform.composables.ToastAnimated
import ch.admin.foitt.wallet.platform.composables.presentation.HeightReportingLayout
import ch.admin.foitt.wallet.platform.composables.presentation.WindowWidthClass
import ch.admin.foitt.wallet.platform.composables.presentation.clusterFooter
import ch.admin.foitt.wallet.platform.composables.presentation.clusterLazyListItem
import ch.admin.foitt.wallet.platform.composables.presentation.layout.LazyColumn
import ch.admin.foitt.wallet.platform.composables.presentation.layout.WalletLayouts
import ch.admin.foitt.wallet.platform.composables.presentation.windowWidthClass
import ch.admin.foitt.wallet.platform.preview.WalletAllScreenPreview
import ch.admin.foitt.wallet.platform.scaffold.presentation.LocalScaffoldPaddings
import ch.admin.foitt.wallet.platform.utils.LocalActivity
import ch.admin.foitt.wallet.theme.Sizes
import ch.admin.foitt.wallet.theme.WalletTexts
import ch.admin.foitt.wallet.theme.WalletTheme
import kotlinx.coroutines.launch

@Composable
fun RecoveryKeyScreen(viewModel: RecoveryKeyViewModel) {
    val activity = LocalActivity.current

    DisposableEffect(activity) {
        val window = activity.window
        window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
        onDispose {
            window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
        }
    }

    RecoveryKeyScreenContent(
        recoveryKey = viewModel.recoveryKey.collectAsStateWithLifecycle().value,
        backupFlow = viewModel.backupFlow,
        isToastVisible = viewModel.isToastVisible.collectAsStateWithLifecycle().value,
        onMoreInformation = viewModel::onMoreInformation,
        onSaveToPasswordManager = { viewModel.onSaveToPasswordManager(activity) },
        onCopy = viewModel::onCopy,
        onContinue = viewModel::onContinue,
        onNewRecoveryKey = viewModel::onNewRecoveryKey,
    )
}

@Composable
private fun RecoveryKeyScreenContent(
    recoveryKey: String,
    backupFlow: BackupFlow,
    isToastVisible: Boolean,
    onMoreInformation: () -> Unit,
    onSaveToPasswordManager: () -> Unit,
    onCopy: () -> Unit,
    onContinue: () -> Unit,
    onNewRecoveryKey: () -> Unit,
) = Box(
    modifier = Modifier
        .fillMaxSize()
        .background(WalletTheme.colorScheme.surfaceContainerLow),
) {
    val maxWidth = when (currentWindowAdaptiveInfoV2().windowWidthClass()) {
        WindowWidthClass.COMPACT -> 1.0f
        else -> 0.8f
    }

    Content(
        maxWidth = maxWidth,
        recoveryKey = recoveryKey,
        backupFlow = backupFlow,
        isToastVisible = isToastVisible,
        onMoreInformation = onMoreInformation,
        onSaveToPasswordManager = onSaveToPasswordManager,
        onCopy = onCopy,
        onContinue = onContinue,
        onNewRecoveryKey = onNewRecoveryKey,
    )
}

@Composable
fun BoxScope.Content(
    maxWidth: Float,
    recoveryKey: String,
    backupFlow: BackupFlow,
    isToastVisible: Boolean,
    onMoreInformation: () -> Unit,
    onSaveToPasswordManager: () -> Unit,
    onCopy: () -> Unit,
    onContinue: () -> Unit,
    onNewRecoveryKey: () -> Unit,
) {
    var buttonsHeight by remember { mutableStateOf(0.dp) }

    WalletLayouts.LazyColumn(
        modifier = Modifier
            .fillMaxWidth(maxWidth)
            .align(Alignment.TopCenter)
            .padding(horizontal = Sizes.s04),
        state = rememberLazyListState(),
        useTopInsets = false,
        useBottomInsets = false,
        contentPadding = PaddingValues(
            bottom = Sizes.s04 + buttonsHeight
        )
    ) {
        item {
            WalletLayouts.TopInsetSpacer(
                shouldScrollUnderTopBar = true,
                scaffoldPaddings = LocalScaffoldPaddings.current,
            )
        }
        recoveryKeyInfoBox(
            onMoreInformation = onMoreInformation,
        )
        item { Spacer(modifier = Modifier.height(Sizes.s06)) }
        recoveryKeySection(
            recoveryKey = recoveryKey,
            backupFlow = backupFlow,
            onSaveToPasswordManager = onSaveToPasswordManager,
            onCopy = onCopy,
        )
    }

    BottomButtons(
        modifier = Modifier
            .fillMaxWidth(maxWidth)
            .align(Alignment.BottomCenter),
        backupFlow = backupFlow,
        onHeightMeasured = { buttonsHeight = it },
        onContinue = onContinue,
        onNewRecoveryKey = onNewRecoveryKey,
    )

    ToastAnimated(
        isVisible = isToastVisible,
        isSnackBarDesign = true,
        message = R.string.tk_backup_recoveryKey_copied,
        contentBottomPadding = buttonsHeight + Sizes.s06
    )
}

private fun LazyListScope.recoveryKeyInfoBox(
    onMoreInformation: () -> Unit,
) = clusterLazyListItem(
    isFirstItem = true,
    isLastItem = true,
    divider = null,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(all = Sizes.s04),
        horizontalAlignment = Alignment.Start,
    ) {
        Image(
            modifier = Modifier.size(Sizes.s16),
            painter = painterResource(R.drawable.wallet_ic_key_colored),
            contentDescription = null,
        )
        Spacer(modifier = Modifier.height(Sizes.s04))
        WalletTexts.TitleMedium(
            modifier = Modifier
                .fillMaxWidth()
                .semantics { heading() },
            text = stringResource(R.string.tk_backup_recoveryKey_primary),
            textAlign = TextAlign.Start,
        )
        Spacer(modifier = Modifier.height(Sizes.s01))
        WalletTexts.BodyMedium(
            modifier = Modifier.fillMaxWidth(),
            text = stringResource(R.string.tk_backup_recoveryKey_secondary),
        )
        Spacer(modifier = Modifier.height(Sizes.s04))
        Buttons.TextLink(
            text = stringResource(R.string.tk_backup_recoveryKey_moreInformation_link_text),
            onClick = onMoreInformation,
            endIcon = painterResource(id = R.drawable.wallet_ic_external_link)
        )
    }
}

private fun LazyListScope.recoveryKeySection(
    recoveryKey: String,
    backupFlow: BackupFlow,
    onSaveToPasswordManager: () -> Unit,
    onCopy: () -> Unit,
) {
    clusterLazyListItem(
        isFirstItem = true,
        isLastItem = true,
        divider = null,
    ) {
        val clipboard = LocalClipboard.current
        val scope = rememberCoroutineScope()
        val clipDataLabel = stringResource(R.string.tk_backup_recoveryKey_id)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Sizes.s04),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            WalletTexts.TitleMedium(
                text = recoveryKey,
                color = WalletTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(Sizes.s04))
            Buttons.TonalSecondary(
                modifier = Modifier.fillMaxWidth(),
                text = stringResource(R.string.tk_backup_recoveryKey_saveToPasswordManager),
                isSmall = true,
                onClick = onSaveToPasswordManager,
            )
            Spacer(modifier = Modifier.height(Sizes.s02))
            Buttons.TonalSecondary(
                modifier = Modifier.fillMaxWidth(),
                text = stringResource(R.string.tk_backup_recoveryKey_copy),
                isSmall = true,
                onClick = {
                    val clipData = ClipData.newPlainText(clipDataLabel, recoveryKey)
                    val clipEntry = ClipEntry(clipData)
                    scope.launch {
                        clipboard.setClipEntry(clipEntry)
                    }
                    // 13+ automatically shows a "copied" toast, < 13 we need to handle it manually
                    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
                        onCopy()
                    }
                },
            )
        }
    }
    if (backupFlow == BackupFlow.NEW_BACKUP) {
        clusterFooter(text = R.string.tk_backup_recoveryKey_footer)
    }
}

@Composable
private fun BottomButtons(
    modifier: Modifier = Modifier,
    backupFlow: BackupFlow,
    onHeightMeasured: (Dp) -> Unit,
    onContinue: () -> Unit,
    onNewRecoveryKey: () -> Unit,
) {
    HeightReportingLayout(
        modifier = modifier,
        onContentHeightMeasured = onHeightMeasured
    ) {
        AdaptiveBottomButtonBar(
            buttons = buildList {
                add(
                    {
                        val stringRes = if (backupFlow == BackupFlow.SHOW_RECOVERY_KEY) {
                            R.string.tk_global_close
                        } else {
                            R.string.tk_backup_recoveryKey_confirm
                        }
                        Buttons.FilledPrimary(
                            text = stringResource(id = stringRes),
                            onClick = onContinue,
                        )
                    }
                )
                if (backupFlow == BackupFlow.NEW_BACKUP) {
                    add(
                        {
                            Buttons.TonalSecondary(
                                text = stringResource(id = R.string.tk_backup_recoveryKey_renewKey),
                                onClick = onNewRecoveryKey,
                            )
                        }
                    )
                }
            },
        )
    }
}

@WalletAllScreenPreview
@Composable
private fun RecoveryKeyScreenPreview() {
    WalletTheme {
        RecoveryKeyScreenContent(
            recoveryKey = "ZKU-N4o!rDt-GuV%",
            backupFlow = BackupFlow.FIRST_BACKUP,
            isToastVisible = true,
            onMoreInformation = {},
            onSaveToPasswordManager = {},
            onCopy = {},
            onContinue = {},
            onNewRecoveryKey = {},
        )
    }
}
