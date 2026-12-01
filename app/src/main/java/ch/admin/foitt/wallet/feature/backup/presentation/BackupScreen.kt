package ch.admin.foitt.wallet.feature.backup.presentation

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ch.admin.foitt.wallet.R
import ch.admin.foitt.wallet.feature.settings.presentation.composables.ClickableTextSettingsItem
import ch.admin.foitt.wallet.feature.settings.presentation.composables.DateSettingsItem
import ch.admin.foitt.wallet.platform.composables.Buttons
import ch.admin.foitt.wallet.platform.composables.presentation.ClusterCard
import ch.admin.foitt.wallet.platform.composables.presentation.ClusterHeadline
import ch.admin.foitt.wallet.platform.composables.presentation.ClusterHeadlineDefaults
import ch.admin.foitt.wallet.platform.composables.presentation.ClusterHeadlineStyle
import ch.admin.foitt.wallet.platform.composables.presentation.clusterLazyListItem
import ch.admin.foitt.wallet.platform.composables.presentation.horizontalSafeDrawing
import ch.admin.foitt.wallet.platform.composables.presentation.layout.LazyColumn
import ch.admin.foitt.wallet.platform.composables.presentation.layout.WalletLayouts
import ch.admin.foitt.wallet.platform.preview.WalletAllScreenPreview
import ch.admin.foitt.wallet.platform.scaffold.presentation.LocalScaffoldPaddings
import ch.admin.foitt.wallet.platform.utils.LocalActivity
import ch.admin.foitt.wallet.theme.Sizes
import ch.admin.foitt.wallet.theme.WalletListItems
import ch.admin.foitt.wallet.theme.WalletTexts
import ch.admin.foitt.wallet.theme.WalletTheme

@Composable
fun BackupScreen(viewModel: BackupViewModel) {
    val activity = LocalActivity.current

    BackupScreenContent(
        lastBackup = viewModel.lastBackup.collectAsStateWithLifecycle().value,
        onMoreInformation = viewModel::onMoreInformation,
        onExport = { viewModel.onExport(activity) },
        onShowRecoveryKey = viewModel::onShowRecoveryKey,
    )
}

@Composable
private fun BackupScreenContent(
    lastBackup: String?,
    onMoreInformation: () -> Unit,
    onExport: () -> Unit,
    onShowRecoveryKey: () -> Unit,
) = Box(
    modifier = Modifier
        .fillMaxSize()
        .background(WalletTheme.colorScheme.surfaceContainerLow)
) {
    WalletLayouts.LazyColumn(
        modifier = Modifier
            .widthIn(max = Sizes.contentMaxWidth)
            .horizontalSafeDrawing(),
        state = rememberLazyListState(),
        contentPadding = PaddingValues(Sizes.s04),
        useTopInsets = false,
    ) {
        item {
            WalletLayouts.TopInsetSpacer(
                shouldScrollUnderTopBar = true,
                scaffoldPaddings = LocalScaffoldPaddings.current,
            )
        }
        backupInfoBox(
            onMoreInformation = onMoreInformation,
        )
        item { Spacer(modifier = Modifier.height(Sizes.s04)) }
        createBackupSection(
            lastBackup = lastBackup,
            onExport = onExport,
            onShowRecoveryKey = onShowRecoveryKey,
        )
    }
}

private fun LazyListScope.backupInfoBox(
    onMoreInformation: () -> Unit,
) = clusterLazyListItem(
    isFirstItem = true,
    isLastItem = true,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(all = Sizes.s04),
        horizontalAlignment = Alignment.Start,
    ) {
        Image(
            modifier = Modifier.size(Sizes.s16),
            painter = painterResource(R.drawable.wallet_ic_backup_colored),
            contentDescription = null,
        )
        Spacer(modifier = Modifier.height(Sizes.s04))
        WalletTexts.TitleMedium(
            modifier = Modifier
                .fillMaxWidth()
                .semantics { heading() },
            text = stringResource(R.string.tk_settings_backup_swiyuBackup_title),
            textAlign = TextAlign.Start,
        )
        Spacer(modifier = Modifier.height(Sizes.s01))
        WalletTexts.BodyMedium(
            modifier = Modifier.fillMaxWidth(),
            text = stringResource(R.string.tk_settings_backup_swiyuBackup_body),
        )
        Spacer(modifier = Modifier.height(Sizes.s04))
        Buttons.TextLink(
            text = stringResource(R.string.tk_settings_backup_swiyuBackup_moreInformation_link_text),
            onClick = onMoreInformation,
            endIcon = painterResource(id = R.drawable.wallet_ic_external_link)
        )
    }
}

private fun LazyListScope.createBackupSection(
    lastBackup: String?,
    onExport: () -> Unit,
    onShowRecoveryKey: () -> Unit,
) {
    item {
        ClusterHeadline(
            text = stringResource(R.string.tk_settings_backup_createBackup_sectionTitle),
            modifier = Modifier.padding(ClusterHeadlineDefaults.padding(ClusterHeadlineStyle.Section)),
        )
    }
    item {
        ClusterCard {
            WalletListItems.ClickableTextSettingsItem(
                title = stringResource(R.string.tk_settings_backup_createBackup),
                onClick = onExport,
                leadingIcon = R.drawable.wallet_ic_download
            )
            lastBackup?.let {
                WalletListItems.Divider()
                WalletListItems.ClickableTextSettingsItem(
                    title = stringResource(R.string.tk_settings_backup_showRecoveryKey_title),
                    onClick = onShowRecoveryKey,
                    leadingIcon = R.drawable.wallet_ic_key
                )
                WalletListItems.Divider()
                WalletListItems.DateSettingsItem(
                    title = stringResource(R.string.tk_settings_backup_lastBackup_title),
                    date = it,
                )
            }
        }
    }
}

@WalletAllScreenPreview
@Composable
private fun BackupScreenPreview() {
    WalletTheme {
        BackupScreenContent(
            lastBackup = "01.01.2000 12:34",
            onMoreInformation = {},
            onExport = {},
            onShowRecoveryKey = {},
        )
    }
}
