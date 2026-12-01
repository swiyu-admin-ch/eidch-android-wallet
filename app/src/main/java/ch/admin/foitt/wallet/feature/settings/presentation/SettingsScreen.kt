package ch.admin.foitt.wallet.feature.settings.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ch.admin.foitt.wallet.R
import ch.admin.foitt.wallet.feature.settings.presentation.composables.ClickableTextSettingsItem
import ch.admin.foitt.wallet.feature.settings.presentation.composables.LinkSettingsItem
import ch.admin.foitt.wallet.feature.settings.presentation.composables.SettingsSection
import ch.admin.foitt.wallet.feature.settings.presentation.composables.SwitchSettingsItem
import ch.admin.foitt.wallet.platform.composables.presentation.addTopScaffoldPadding
import ch.admin.foitt.wallet.platform.composables.presentation.bottomSafeDrawing
import ch.admin.foitt.wallet.platform.composables.presentation.horizontalSafeDrawing
import ch.admin.foitt.wallet.platform.preview.WalletAllScreenPreview
import ch.admin.foitt.wallet.theme.Sizes
import ch.admin.foitt.wallet.theme.WalletListItems
import ch.admin.foitt.wallet.theme.WalletTheme

@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel
) {
    SettingsScreenContent(
        onSecurityAndPrivacy = viewModel::onSecurityAndPrivacy,
        backupEnabled = viewModel.backupEnabled,
        onBackup = viewModel::onBackup,
        onLanguage = viewModel::onLanguage,
        onHelp = viewModel::onHelp,
        onAccessibility = viewModel::onAccessibility,
        onFeedback = viewModel::onFeedback,
        onLicences = viewModel::onLicenses,
        onImprint = viewModel::onImprint,
        devsSettingsEnabled = viewModel.devsSettingsEnabled,
        otpEnabled = viewModel.otpBypassValue.collectAsStateWithLifecycle(false).value,
        onLottie = viewModel.onLottieViewer,
        onChangeOtpBypass = viewModel::onChangeOtpBypass
    )
}

@Composable
private fun SettingsScreenContent(
    otpEnabled: Boolean,
    onSecurityAndPrivacy: () -> Unit,
    backupEnabled: Boolean,
    onBackup: () -> Unit,
    onLanguage: () -> Unit,
    onHelp: () -> Unit,
    onAccessibility: () -> Unit,
    onFeedback: () -> Unit,
    onLicences: () -> Unit,
    onImprint: () -> Unit,
    onChangeOtpBypass: () -> Unit,
    devsSettingsEnabled: Boolean,
    onLottie: (() -> Unit)?,
) = Box(
    modifier = Modifier
        .fillMaxSize()
        .background(WalletTheme.colorScheme.surfaceContainerLow)
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .addTopScaffoldPadding()
            .verticalScroll(state = rememberScrollState())
            .horizontalSafeDrawing()
            .bottomSafeDrawing()
            .padding(
                top = Sizes.s06,
                bottom = Sizes.s04,
            )
    ) {
        WalletSection(
            onSecurityAndPrivacy = onSecurityAndPrivacy,
            backupEnabled = backupEnabled,
            onBackup = onBackup,
            onLanguage = onLanguage,
        )
        Spacer(modifier = Modifier.height(Sizes.s06))
        FeedbackAndSupportSection(
            onHelp = onHelp,
            onFeedback = onFeedback,
        )
        Spacer(modifier = Modifier.height(Sizes.s06))
        GeneralSection(
            onAccessibility = onAccessibility,
            onLicenses = onLicences,
            onImprint = onImprint,
        )
        if (devsSettingsEnabled) {
            Spacer(modifier = Modifier.height(Sizes.s06))
            DevsSection(
                otpEnabled = otpEnabled,
                onLottie = onLottie,
                onChangeOtpBypass = onChangeOtpBypass,
            )
        }
    }
}

@Composable
private fun WalletSection(
    onSecurityAndPrivacy: () -> Unit,
    backupEnabled: Boolean,
    onBackup: () -> Unit,
    onLanguage: () -> Unit,
) = SettingsSection(
    title = stringResource(R.string.settings_general_sectionTitle)
) {
    WalletListItems.ClickableTextSettingsItem(
        title = stringResource(R.string.settings_general_securityPrivacy_body),
        leadingIcon = R.drawable.wallet_ic_lock_small,
        onClick = onSecurityAndPrivacy,
    )
    if (backupEnabled) {
        WalletListItems.Divider()
        WalletListItems.ClickableTextSettingsItem(
            title = stringResource(R.string.tk_settings_general_backup_body),
            leadingIcon = R.drawable.wallet_ic_backup,
            onClick = onBackup,
        )
    }
    WalletListItems.Divider()
    WalletListItems.ClickableTextSettingsItem(
        title = stringResource(R.string.settings_general_language_body),
        leadingIcon = R.drawable.wallet_ic_globe,
        onClick = onLanguage,
    )
}

@Composable
private fun FeedbackAndSupportSection(
    onHelp: () -> Unit,
    onFeedback: () -> Unit,
) = SettingsSection(
    title = stringResource(R.string.settings_help_sectionTitle)
) {
    WalletListItems.LinkSettingsItem(
        title = stringResource(R.string.settings_help_contact_linkText),
        leadingIcon = R.drawable.wallet_ic_questionmark,
        onClick = onHelp,
    )
    WalletListItems.Divider()
    WalletListItems.LinkSettingsItem(
        title = stringResource(R.string.settings_general_feedback_linkText),
        leadingIcon = R.drawable.wallet_ic_feedback,
        onClick = onFeedback,
    )
}

@Composable
private fun DevsSection(
    otpEnabled: Boolean,
    onLottie: (() -> Unit)?,
    onChangeOtpBypass: () -> Unit
) = SettingsSection(
    title = stringResource(R.string.tk_settings_devs_title)
) {
    onLottie?.let {
        WalletListItems.ClickableTextSettingsItem(
            title = "Lottie animation",
            leadingIcon = R.drawable.wallet_ic_questionmark,
            onClick = onLottie,
        )
        WalletListItems.Divider()
    }
    WalletListItems.SwitchSettingsItem(
        title = stringResource(R.string.tk_eidRequest_otp_settings_toggle),
        subtitle = null,
        isSwitchChecked = otpEnabled,
        onSwitchChange = { onChangeOtpBypass() },
    )
}

@Composable
private fun GeneralSection(
    onAccessibility: () -> Unit,
    onLicenses: () -> Unit,
    onImprint: () -> Unit,
) = SettingsSection(
    title = stringResource(R.string.settings_legal_sectionTitle)
) {
    WalletListItems.ClickableTextSettingsItem(
        title = stringResource(R.string.settings_legal_accessibility_body),
        leadingIcon = R.drawable.wallet_ic_accessibility,
        onClick = onAccessibility,
    )
    WalletListItems.Divider()
    WalletListItems.ClickableTextSettingsItem(
        title = stringResource(R.string.settings_legal_licences_body),
        leadingIcon = R.drawable.wallet_ic_licenses,
        onClick = onLicenses,
    )
    WalletListItems.Divider()
    WalletListItems.ClickableTextSettingsItem(
        title = stringResource(R.string.settings_legal_legalNotice_body),
        leadingIcon = R.drawable.wallet_ic_info,
        onClick = onImprint,
    )
}

private class DevsScreenPreviewParams : PreviewParameterProvider<Boolean> {
    override val values = sequenceOf(
        false,
        true,
    )
}

@WalletAllScreenPreview
@Composable
fun SettingsScreenPreview(
    @PreviewParameter(DevsScreenPreviewParams::class) previewParams: Boolean,
) {
    WalletTheme {
        SettingsScreenContent(
            onSecurityAndPrivacy = {},
            backupEnabled = true,
            onBackup = {},
            onLanguage = {},
            onHelp = {},
            onFeedback = {},
            onAccessibility = {},
            onLicences = {},
            onImprint = {},
            devsSettingsEnabled = true,
            otpEnabled = previewParams,
            onLottie = {},
            onChangeOtpBypass = {}
        )
    }
}
