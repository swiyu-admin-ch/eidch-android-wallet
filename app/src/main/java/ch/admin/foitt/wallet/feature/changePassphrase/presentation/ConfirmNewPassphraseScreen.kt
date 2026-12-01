package ch.admin.foitt.wallet.feature.changePassphrase.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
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
fun ConfirmNewPassphraseScreen(viewModel: ConfirmNewPassphraseViewModel) {
    OnResumeEventHandler {
        viewModel.checkRemainingConfirmationAttempts()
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

    ConfirmNewPassphraseScreenContent(
        textFieldValue = viewModel.textFieldValue.collectAsStateWithLifecycle().value,
        passphraseInputFieldState = viewModel.passphraseInputFieldState.collectAsStateWithLifecycle().value,
        isPassphraseValid = viewModel.isPassphraseValid.collectAsStateWithLifecycle().value,
        hideSupportText = viewModel.hideSupportText.collectAsStateWithLifecycle().value,
        remainingConfirmationAttempts = viewModel.remainingConfirmationAttempts.collectAsStateWithLifecycle().value,
        isLoading = isLoading,
        onTextFieldValueChange = viewModel::onTextFieldValueChange,
        onCheckPassphrase = viewModel::onCheckPassphrase,
    )
}

@Composable
private fun ConfirmNewPassphraseScreenContent(
    textFieldValue: TextFieldValue,
    passphraseInputFieldState: PassphraseInputFieldState,
    isPassphraseValid: Boolean,
    hideSupportText: Boolean,
    remainingConfirmationAttempts: Int,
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
                    hideSupportText = hideSupportText,
                    remainingConfirmationAttempts = remainingConfirmationAttempts,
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
                    textFieldValue = textFieldValue,
                    passphraseInputFieldState = passphraseInputFieldState,
                    isPassphraseValid = isPassphraseValid,
                    hideSupportText = hideSupportText,
                    remainingConfirmationAttempts = remainingConfirmationAttempts,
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
    textFieldValue: TextFieldValue,
    passphraseInputFieldState: PassphraseInputFieldState,
    hideSupportText: Boolean,
    remainingConfirmationAttempts: Int,
    onTextFieldValueChange: (TextFieldValue) -> Unit,
    onCheckPassphrase: () -> Unit,
) {
    Spacer(modifier = Modifier.height(Sizes.s04))
    PassphraseInputComponent(
        modifier = Modifier.fillMaxWidth(),
        colors = WalletTextFieldColors.textFieldColors(),
        passphraseInputFieldState = passphraseInputFieldState,
        errorMessage = errorMessage(
            hideSupportText = hideSupportText,
            passphraseInputFieldState = passphraseInputFieldState,
            attemptsLeft = remainingConfirmationAttempts,
        ),
        textFieldValue = textFieldValue,
        label = {
            Label(
                passphraseInputFieldState = passphraseInputFieldState,
            )
        },
        supportingText = {
            if (!hideSupportText) {
                SupportingText(
                    passphraseInputFieldState = passphraseInputFieldState,
                    attemptsLeft = remainingConfirmationAttempts,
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
    hideSupportText: Boolean,
    remainingConfirmationAttempts: Int,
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
            errorMessage = errorMessage(
                hideSupportText = hideSupportText,
                passphraseInputFieldState = passphraseInputFieldState,
                attemptsLeft = remainingConfirmationAttempts,
            ),
            textFieldValue = textFieldValue,
            label = {
                Label(
                    passphraseInputFieldState = passphraseInputFieldState,
                )
            },
            supportingText = {
                if (!hideSupportText) {
                    SupportingText(
                        passphraseInputFieldState = passphraseInputFieldState,
                        attemptsLeft = remainingConfirmationAttempts,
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
    text = stringResource(R.string.settings_general_securityPrivacy_changePassword_newPassword_confirmation_note),
    color = if (passphraseInputFieldState is PassphraseInputFieldState.Error) {
        WalletTheme.colorScheme.error
    } else {
        WalletTheme.colorScheme.onSurfaceVariant
    }
)

@Composable
private fun errorMessage(
    hideSupportText: Boolean,
    passphraseInputFieldState: PassphraseInputFieldState,
    attemptsLeft: Int,
): String? = if (hideSupportText) {
    null
} else {
    when (passphraseInputFieldState) {
        is PassphraseInputFieldState.Typing,
        is PassphraseInputFieldState.Success -> null
        is PassphraseInputFieldState.Error -> errorMessageText(attemptsLeft, passphraseInputFieldState.errorCode)
    }
}

@Composable
private fun errorMessageText(
    attemptsLeft: Int,
    errorCode: String,
): String = pluralStringResource(
    id = R.plurals.settings_general_securityPrivacy_changePassword_newPassword_error_note,
    count = attemptsLeft,
    attemptsLeft,
    errorCode
)

@Composable
private fun SupportingText(
    passphraseInputFieldState: PassphraseInputFieldState,
    attemptsLeft: Int,
) = WalletTexts.BodySmall(
    // In the error state the attempts-left info is already announced via the field's
    // error() semantics (see errorMessage), so clear semantics here to avoid a double
    // announcement. When not in error (e.g. arriving with attempts already reduced), the
    // error() semantics is absent, so keep this readable as the only carrier of the info.
    modifier = if (passphraseInputFieldState is PassphraseInputFieldState.Error) {
        Modifier.clearAndSetSemantics {}
    } else {
        Modifier
    },
    text = when (passphraseInputFieldState) {
        is PassphraseInputFieldState.Typing,
        is PassphraseInputFieldState.Success -> remainingAttemptsText(attemptsLeft)
        is PassphraseInputFieldState.Error -> errorMessageText(attemptsLeft, passphraseInputFieldState.errorCode)
    },
    color = WalletTheme.colorScheme.error
)

@Composable
private fun remainingAttemptsText(
    attemptsLeft: Int,
): String = pluralStringResource(
    id = R.plurals.tk_settings_securityPrivacy_confirmPassword_remainingAttempts,
    count = attemptsLeft,
    attemptsLeft,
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
private fun ConfirmNewPassphraseScreenPreview() {
    WalletTheme {
        ConfirmNewPassphraseScreenContent(
            textFieldValue = TextFieldValue("abc123"),
            passphraseInputFieldState = PassphraseInputFieldState.Error("XY123-1234"),
            isPassphraseValid = true,
            hideSupportText = false,
            remainingConfirmationAttempts = 4,
            isLoading = false,
            onTextFieldValueChange = {},
            onCheckPassphrase = {},
        )
    }
}
