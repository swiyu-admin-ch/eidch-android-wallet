package ch.admin.foitt.wallet.feature.settings.presentation.biometrics

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.TextFieldValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ch.admin.foitt.wallet.R
import ch.admin.foitt.wallet.platform.composables.AdaptiveBottomButtonBar
import ch.admin.foitt.wallet.platform.composables.Buttons
import ch.admin.foitt.wallet.platform.composables.LoadingOverlay
import ch.admin.foitt.wallet.platform.composables.presentation.WindowWidthClass
import ch.admin.foitt.wallet.platform.composables.presentation.layout.WalletLayouts
import ch.admin.foitt.wallet.platform.composables.presentation.windowWidthClass
import ch.admin.foitt.wallet.platform.passphraseInput.domain.model.PassphraseInputFieldState
import ch.admin.foitt.wallet.platform.passphraseInput.presentation.DisableAutofill
import ch.admin.foitt.wallet.platform.passphraseInput.presentation.PassphraseInputComponent
import ch.admin.foitt.wallet.platform.preview.WalletAllScreenPreview
import ch.admin.foitt.wallet.platform.utils.OnResumeEventHandler
import ch.admin.foitt.wallet.platform.utils.TestTags
import ch.admin.foitt.wallet.theme.Sizes
import ch.admin.foitt.wallet.theme.WalletTextFieldColors
import ch.admin.foitt.wallet.theme.WalletTexts
import ch.admin.foitt.wallet.theme.WalletTheme

@Composable
fun AuthWithPassphraseScreen(
    viewModel: AuthWithPassphraseViewModel
) {
    OnResumeEventHandler {
        viewModel.checkRemainingAttempts()
    }

    DisableAutofill()

    AuthWithPassphraseScreenContent(
        enableBiometrics = viewModel.enableBiometrics,
        passphraseInputFieldState = viewModel.passphraseInputFieldState.collectAsStateWithLifecycle().value,
        textFieldValue = viewModel.textFieldValue.collectAsStateWithLifecycle().value,
        initialSupportText = viewModel.initialSupportText.collectAsStateWithLifecycle().value,
        isPassphraseValid = viewModel.isPassphraseValid.collectAsStateWithLifecycle().value,
        remainingAuthAttempts = viewModel.remainingAuthAttempts.collectAsStateWithLifecycle().value,
        isLoading = viewModel.isLoading.collectAsStateWithLifecycle().value,
        onTextFieldValueChange = viewModel::onTextFieldValueChange,
        onCheckPassphrase = viewModel::onCheckPassphrase,
    )
}

@Composable
private fun AuthWithPassphraseScreenContent(
    enableBiometrics: Boolean,
    textFieldValue: TextFieldValue,
    passphraseInputFieldState: PassphraseInputFieldState,
    isPassphraseValid: Boolean,
    initialSupportText: Boolean,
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
                    enableBiometrics = enableBiometrics,
                    textFieldValue = textFieldValue,
                    passphraseInputFieldState = passphraseInputFieldState,
                    initialSupportText = initialSupportText,
                    remainingAuthAttempts = remainingAuthAttempts,
                    isLoading = isLoading,
                    onTextFieldValueChange = onTextFieldValueChange,
                    onCheckPassphrase = onCheckPassphrase
                )
            },
            stickyBottomContent = {
                AdaptiveBottomButtonBar(
                    buttons = listOf(
                        {
                            BottomButton(
                                enabled = isPassphraseValid,
                                onCheckPassphrase = onCheckPassphrase,
                            )
                        }
                    )
                )
            },
        )

        else -> WalletLayouts.LargeContainerFloatingBottom(
            modifier = Modifier.background(WalletTheme.colorScheme.surfaceContainerLow),
            shouldScrollUnderTopBar = false,
            verticalArrangement = Arrangement.Top,
            content = {
                LargeContent(
                    enableBiometrics = enableBiometrics,
                    textFieldValue = textFieldValue,
                    passphraseInputFieldState = passphraseInputFieldState,
                    isPassphraseValid = isPassphraseValid,
                    initialSupportText = initialSupportText,
                    remainingAuthAttempts = remainingAuthAttempts,
                    isLoading = isLoading,
                    onTextFieldValueChange = onTextFieldValueChange,
                    onCheckPassphrase = onCheckPassphrase
                )
            },
        )
    }
    LoadingOverlay(isLoading)
}

@Composable
private fun CompactContent(
    enableBiometrics: Boolean,
    textFieldValue: TextFieldValue,
    passphraseInputFieldState: PassphraseInputFieldState,
    initialSupportText: Boolean,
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
                    enableBiometrics = enableBiometrics,
                    initialSupportText = initialSupportText,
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
    enableBiometrics: Boolean,
    textFieldValue: TextFieldValue,
    passphraseInputFieldState: PassphraseInputFieldState,
    isPassphraseValid: Boolean,
    initialSupportText: Boolean,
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
                        enableBiometrics = enableBiometrics,
                        initialSupportText = initialSupportText,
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
        BottomButton(
            enabled = isPassphraseValid,
            onCheckPassphrase = onCheckPassphrase
        )
    }
}

@Composable
private fun Label(
    passphraseInputFieldState: PassphraseInputFieldState,
) = WalletTexts.BodyLarge(
    text = stringResource(R.string.settings_general_securityPrivacy_changePassword_currentPassword_note),
    color = if (passphraseInputFieldState is PassphraseInputFieldState.Error) {
        WalletTheme.colorScheme.error
    } else {
        WalletTheme.colorScheme.onSurfaceVariant
    }
)

@Composable
private fun SupportingText(
    enableBiometrics: Boolean,
    initialSupportText: Boolean,
    remainingAuthAttempts: Int,
    passphraseInputFieldState: PassphraseInputFieldState,
) = WalletTexts.BodySmall(
    text = if (initialSupportText) {
        if (enableBiometrics) {
            stringResource(R.string.settings_general_securityPrivacy_biometrics_enable_note)
        } else {
            stringResource(R.string.settings_general_securityPrivacy_biometrics_disable_note)
        }
    } else {
        errorMessage(remainingAuthAttempts, passphraseInputFieldState)
    },
    color = if (initialSupportText) WalletTheme.colorScheme.onSurfaceVariant else WalletTheme.colorScheme.error
)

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
    id = R.plurals.tk_settings_securityPrivacy_currentPassword_remainingAttempts,
    count = attemptsLeft,
    attemptsLeft,
)

@Composable
private fun errorMessageText(
    attemptsLeft: Int,
    errorCode: String,
): String = pluralStringResource(
    id = R.plurals.settings_general_securityPrivacy_changePassword_currentPassword_error_note,
    count = attemptsLeft,
    attemptsLeft,
    errorCode
)

@Composable
private fun BottomButton(
    enabled: Boolean,
    onCheckPassphrase: () -> Unit
) = Buttons.FilledPrimary(
    modifier = Modifier.testTag(TestTags.CONTINUE_BUTTON.name),
    text = stringResource(R.string.global_continue_body),
    enabled = enabled,
    onClick = onCheckPassphrase
)

@WalletAllScreenPreview
@Composable
private fun AuthWithPassphraseScreenPreview() {
    WalletTheme {
        AuthWithPassphraseScreenContent(
            enableBiometrics = true,
            textFieldValue = TextFieldValue("abc123"),
            passphraseInputFieldState = PassphraseInputFieldState.Error("XY123-1234"),
            isPassphraseValid = true,
            initialSupportText = false,
            remainingAuthAttempts = 4,
            isLoading = false,
            onTextFieldValueChange = {},
            onCheckPassphrase = {},
        )
    }
}
