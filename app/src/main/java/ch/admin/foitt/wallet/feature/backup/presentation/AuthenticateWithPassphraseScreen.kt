package ch.admin.foitt.wallet.feature.backup.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.TextFieldValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ch.admin.foitt.wallet.R
import ch.admin.foitt.wallet.platform.backup.domain.model.BackupFlow
import ch.admin.foitt.wallet.platform.composables.AdaptiveButtonContainer
import ch.admin.foitt.wallet.platform.composables.Buttons
import ch.admin.foitt.wallet.platform.composables.LoadingOverlay
import ch.admin.foitt.wallet.platform.composables.presentation.WindowWidthClass
import ch.admin.foitt.wallet.platform.composables.presentation.bottomSafeDrawing
import ch.admin.foitt.wallet.platform.composables.presentation.layout.WalletLayouts
import ch.admin.foitt.wallet.platform.composables.presentation.windowWidthClass
import ch.admin.foitt.wallet.platform.passphraseInput.domain.model.PassphraseInputFieldState
import ch.admin.foitt.wallet.platform.passphraseInput.presentation.DisableAutofill
import ch.admin.foitt.wallet.platform.passphraseInput.presentation.PassphraseInputComponent
import ch.admin.foitt.wallet.platform.preview.WalletAllScreenPreview
import ch.admin.foitt.wallet.platform.utils.OnResumeEventHandler
import ch.admin.foitt.wallet.theme.Sizes
import ch.admin.foitt.wallet.theme.WalletTextFieldColors
import ch.admin.foitt.wallet.theme.WalletTexts
import ch.admin.foitt.wallet.theme.WalletTheme

@Composable
fun AuthenticateWithPassphraseScreen(viewModel: AuthenticateWithPassphraseViewModel) {
    OnResumeEventHandler {
        viewModel.checkRemainingAttempts()
    }

    DisableAutofill()

    val keyboardController = LocalSoftwareKeyboardController.current
    val isLoading = viewModel.isLoading.collectAsStateWithLifecycle().value

    LaunchedEffect(isLoading) {
        when (isLoading) {
            true -> keyboardController?.hide()
            false -> keyboardController?.show()
        }
    }

    AuthenticateWithPassphraseScreenContent(
        passphraseInputFieldState = viewModel.passphraseInputFieldState.collectAsStateWithLifecycle().value,
        textFieldValue = viewModel.textFieldValue.collectAsStateWithLifecycle().value,
        initialSupportText = viewModel.initialSupportText.collectAsStateWithLifecycle().value,
        backupFlow = viewModel.backupFlow,
        isPassphraseValid = viewModel.isPassphraseValid.collectAsStateWithLifecycle().value,
        remainingAuthAttempts = viewModel.remainingAuthAttempts.collectAsStateWithLifecycle().value,
        isLoading = viewModel.isLoading.collectAsStateWithLifecycle().value,
        onTextFieldValueChange = viewModel::onTextFieldValueChange,
        onCheckPassphrase = viewModel::onCheckPassphrase,
    )
}

@Composable
private fun AuthenticateWithPassphraseScreenContent(
    textFieldValue: TextFieldValue,
    passphraseInputFieldState: PassphraseInputFieldState,
    isPassphraseValid: Boolean,
    initialSupportText: Boolean,
    backupFlow: BackupFlow,
    remainingAuthAttempts: Int,
    isLoading: Boolean,
    onTextFieldValueChange: (TextFieldValue) -> Unit,
    onCheckPassphrase: () -> Unit,
) {
    when (currentWindowAdaptiveInfoV2().windowWidthClass()) {
        WindowWidthClass.COMPACT -> WalletLayouts.CompactContainerFloatingBottom(
            modifier = Modifier.background(WalletTheme.colorScheme.surfaceContainerLow),
            shouldScrollUnderTopBar = false,
            verticalArrangement = Arrangement.Top,
            content = {
                CompactContent(
                    textFieldValue = textFieldValue,
                    passphraseInputFieldState = passphraseInputFieldState,
                    initialSupportText = initialSupportText,
                    backupFlow = backupFlow,
                    remainingAuthAttempts = remainingAuthAttempts,
                    isLoading = isLoading,
                    onTextFieldValueChange = onTextFieldValueChange,
                    onCheckPassphrase = onCheckPassphrase
                )
            },
            stickyBottomContent = {
                AdaptiveButtonContainer(
                    buttons = buildList {
                        add(
                            {
                                Buttons.FilledPrimary(
                                    text = stringResource(R.string.tk_global_continue_button),
                                    enabled = isPassphraseValid,
                                    onClick = onCheckPassphrase
                                )
                            }
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .bottomSafeDrawing()
                        .padding(Sizes.s04)
                )
            },
        )

        else -> WalletLayouts.LargeContainerFloatingBottom(
            modifier = Modifier.background(WalletTheme.colorScheme.surfaceContainerLow),
            shouldScrollUnderTopBar = false,
            verticalArrangement = Arrangement.Top,
            content = {
                LargeContent(
                    textFieldValue = textFieldValue,
                    passphraseInputFieldState = passphraseInputFieldState,
                    isPassphraseValid = isPassphraseValid,
                    initialSupportText = initialSupportText,
                    backupFlow = backupFlow,
                    remainingAuthAttempts = remainingAuthAttempts,
                    isLoading = isLoading,
                    onTextFieldValueChange = onTextFieldValueChange,
                    onCheckPassphrase = onCheckPassphrase,
                )
            },
        )
    }
    LoadingOverlay(isLoading)
}

@Composable
private fun CompactContent(
    textFieldValue: TextFieldValue,
    passphraseInputFieldState: PassphraseInputFieldState,
    initialSupportText: Boolean,
    backupFlow: BackupFlow,
    remainingAuthAttempts: Int,
    isLoading: Boolean,
    onTextFieldValueChange: (TextFieldValue) -> Unit,
    onCheckPassphrase: () -> Unit,
) {
    Spacer(modifier = Modifier.height(Sizes.s04))
    PassphraseInputComponent(
        modifier = Modifier.fillMaxWidth(),
        colors = WalletTextFieldColors.textFieldColors(),
        passphraseInputFieldState = passphraseInputFieldState,
        textFieldValue = textFieldValue,
        label = {
            Label(
                passphraseInputFieldState = passphraseInputFieldState,
            )
        },
        supportingText = {
            if (!isLoading) {
                SupportingText(
                    initialSupportText = initialSupportText,
                    backupFlow = backupFlow,
                    remainingAuthAttempts = remainingAuthAttempts,
                    passphraseInputFieldState = passphraseInputFieldState,
                )
            }
        },
        keyboardImeAction = ImeAction.Next,
        onKeyboardAction = onCheckPassphrase,
        onTextFieldValueChange = onTextFieldValueChange,
        onAnimationFinished = {},
    )
}

@Composable
private fun LargeContent(
    textFieldValue: TextFieldValue,
    passphraseInputFieldState: PassphraseInputFieldState,
    isPassphraseValid: Boolean,
    initialSupportText: Boolean,
    backupFlow: BackupFlow,
    remainingAuthAttempts: Int,
    isLoading: Boolean,
    onTextFieldValueChange: (TextFieldValue) -> Unit,
    onCheckPassphrase: () -> Unit,
) {
    Spacer(modifier = Modifier.height(Sizes.s04))
    Row(
        modifier = Modifier.fillMaxWidth()
    ) {
        PassphraseInputComponent(
            modifier = Modifier.weight(1f),
            colors = WalletTextFieldColors.textFieldColors(),
            passphraseInputFieldState = passphraseInputFieldState,
            textFieldValue = textFieldValue,
            label = {
                Label(
                    passphraseInputFieldState = passphraseInputFieldState,
                )
            },
            supportingText = {
                if (!isLoading) {
                    SupportingText(
                        initialSupportText = initialSupportText,
                        backupFlow = backupFlow,
                        remainingAuthAttempts = remainingAuthAttempts,
                        passphraseInputFieldState = passphraseInputFieldState,
                    )
                }
            },
            keyboardImeAction = ImeAction.Next,
            onKeyboardAction = onCheckPassphrase,
            onTextFieldValueChange = onTextFieldValueChange,
            onAnimationFinished = {},
        )
        Spacer(modifier = Modifier.width(Sizes.s08))
        Buttons.FilledPrimary(
            text = stringResource(R.string.tk_global_continue_button),
            enabled = isPassphraseValid,
            onClick = onCheckPassphrase
        )
    }
}

@Composable
private fun Label(
    passphraseInputFieldState: PassphraseInputFieldState,
) = WalletTexts.BodyLarge(
    text = stringResource(R.string.tk_backup_swiyuPassword_passphrase_label),
    color = if (passphraseInputFieldState is PassphraseInputFieldState.Error) {
        WalletTheme.colorScheme.error
    } else {
        WalletTheme.colorScheme.onSurfaceVariant
    }
)

@Composable
private fun SupportingText(
    initialSupportText: Boolean,
    backupFlow: BackupFlow,
    remainingAuthAttempts: Int,
    passphraseInputFieldState: PassphraseInputFieldState,
) = WalletTexts.BodySmall(
    text = if (initialSupportText) {
        initialSupportingText(backupFlow)
    } else {
        errorMessage(remainingAuthAttempts, passphraseInputFieldState)
    },
    color = if (initialSupportText) WalletTheme.colorScheme.onSurfaceVariant else WalletTheme.colorScheme.error
)

@Composable
private fun initialSupportingText(backupFlow: BackupFlow): String {
    val resourceId = when (backupFlow) {
        BackupFlow.SHOW_RECOVERY_KEY -> R.string.tk_backup_showRecoveryKey_swiyuPassword_passphrase_body
        else -> R.string.tk_backup_swiyuPassword_passphrase_body
    }
    return stringResource(resourceId)
}

@Composable
private fun errorMessage(
    attemptsLeft: Int,
    passphraseInputFieldState: PassphraseInputFieldState,
) = when (passphraseInputFieldState) {
    is PassphraseInputFieldState.Typing,
    is PassphraseInputFieldState.Success -> remainingAttemptsText(attemptsLeft)
    is PassphraseInputFieldState.Error -> errorMessageText(attemptsLeft, passphraseInputFieldState.errorCode)
}

@Composable
private fun remainingAttemptsText(
    attemptsLeft: Int,
): String = pluralStringResource(
    id = R.plurals.tk_backup_swiyuPassword_passphrase_remainingAttempts,
    count = attemptsLeft,
    attemptsLeft,
)

@Composable
private fun errorMessageText(
    attemptsLeft: Int,
    errorCode: String,
): String = pluralStringResource(
    id = R.plurals.tk_backup_swiyuPassword_passphrase_inputError,
    count = attemptsLeft,
    attemptsLeft,
    errorCode
)

@WalletAllScreenPreview
@Composable
private fun AuthenticateWithPassphraseScreenPreview() {
    WalletTheme {
        AuthenticateWithPassphraseScreenContent(
            textFieldValue = TextFieldValue("abc123"),
            passphraseInputFieldState = PassphraseInputFieldState.Error("XY123-1234"),
            isPassphraseValid = true,
            initialSupportText = false,
            backupFlow = BackupFlow.FIRST_BACKUP,
            remainingAuthAttempts = 4,
            isLoading = false,
            onTextFieldValueChange = {},
            onCheckPassphrase = {},
        )
    }
}
