package ch.admin.foitt.wallet.feature.backup.presentation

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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.TextFieldValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ch.admin.foitt.wallet.R
import ch.admin.foitt.wallet.platform.composables.AdaptiveBottomButtonBar
import ch.admin.foitt.wallet.platform.composables.Buttons
import ch.admin.foitt.wallet.platform.composables.presentation.WindowWidthClass
import ch.admin.foitt.wallet.platform.composables.presentation.layout.WalletLayouts
import ch.admin.foitt.wallet.platform.composables.presentation.windowWidthClass
import ch.admin.foitt.wallet.platform.passphraseInput.domain.model.PassphraseInputFieldState
import ch.admin.foitt.wallet.platform.passphraseInput.presentation.PassphraseInputComponent
import ch.admin.foitt.wallet.platform.preview.WalletAllScreenPreview
import ch.admin.foitt.wallet.platform.utils.LocalActivity
import ch.admin.foitt.wallet.platform.utils.OnResumeEventHandler
import ch.admin.foitt.wallet.theme.Sizes
import ch.admin.foitt.wallet.theme.WalletTextFieldColors
import ch.admin.foitt.wallet.theme.WalletTexts
import ch.admin.foitt.wallet.theme.WalletTheme

@Composable
fun ConfirmRecoveryKeyScreen(viewModel: ConfirmRecoveryKeyViewModel) {
    val activity = LocalActivity.current
    OnResumeEventHandler {
        viewModel.getSavedPassword(activity)
    }

    ConfirmRecoveryKeyScreenContent(
        textFieldValue = viewModel.textFieldValue.collectAsStateWithLifecycle().value,
        inputFieldState = viewModel.recoveryKeyInputFieldState.collectAsStateWithLifecycle().value,
        isConfirmEnabled = viewModel.isConfirmEnabled.collectAsStateWithLifecycle().value,
        onTextFieldValueChange = viewModel::onTextFieldValueChange,
        onConfirm = viewModel::onConfirm,
    )
}

@Composable
private fun ConfirmRecoveryKeyScreenContent(
    textFieldValue: TextFieldValue,
    inputFieldState: PassphraseInputFieldState,
    isConfirmEnabled: Boolean,
    onTextFieldValueChange: (TextFieldValue) -> Unit,
    onConfirm: () -> Unit,
) {
    when (currentWindowAdaptiveInfoV2().windowWidthClass()) {
        WindowWidthClass.COMPACT -> WalletLayouts.CompactContainerFloatingBottom(
            modifier = Modifier.background(WalletTheme.colorScheme.surfaceContainerLow),
            shouldScrollUnderTopBar = false,
            verticalArrangement = Arrangement.Top,
            content = {
                CompactContent(
                    textFieldValue = textFieldValue,
                    inputFieldState = inputFieldState,
                    onTextFieldValueChange = onTextFieldValueChange,
                    onConfirm = onConfirm,
                )
            },
            stickyBottomContent = {
                AdaptiveBottomButtonBar(
                    buttons = listOf(
                        {
                            ConfirmButton(
                                enabled = isConfirmEnabled,
                                onConfirm = onConfirm,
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
                    inputFieldState = inputFieldState,
                    isConfirmEnabled = isConfirmEnabled,
                    onTextFieldValueChange = onTextFieldValueChange,
                    onConfirm = onConfirm,
                )
            },
        )
    }
}

@Composable
private fun CompactContent(
    textFieldValue: TextFieldValue,
    inputFieldState: PassphraseInputFieldState,
    onTextFieldValueChange: (TextFieldValue) -> Unit,
    onConfirm: () -> Unit,
) {
    Spacer(modifier = Modifier.height(Sizes.s04))
    RecoveryKeyInput(
        modifier = Modifier.fillMaxWidth(),
        textFieldValue = textFieldValue,
        inputFieldState = inputFieldState,
        onTextFieldValueChange = onTextFieldValueChange,
        onConfirm = onConfirm,
    )
}

@Composable
private fun LargeContent(
    textFieldValue: TextFieldValue,
    inputFieldState: PassphraseInputFieldState,
    isConfirmEnabled: Boolean,
    onTextFieldValueChange: (TextFieldValue) -> Unit,
    onConfirm: () -> Unit,
) {
    Spacer(modifier = Modifier.height(Sizes.s04))
    Row(
        modifier = Modifier.fillMaxWidth()
    ) {
        RecoveryKeyInput(
            modifier = Modifier.weight(1f),
            textFieldValue = textFieldValue,
            inputFieldState = inputFieldState,
            onTextFieldValueChange = onTextFieldValueChange,
            onConfirm = onConfirm,
        )
        Spacer(modifier = Modifier.width(Sizes.s08))
        ConfirmButton(
            enabled = isConfirmEnabled,
            onConfirm = onConfirm,
        )
    }
}

@Composable
private fun RecoveryKeyInput(
    modifier: Modifier,
    textFieldValue: TextFieldValue,
    inputFieldState: PassphraseInputFieldState,
    onTextFieldValueChange: (TextFieldValue) -> Unit,
    onConfirm: () -> Unit,
) = PassphraseInputComponent(
    modifier = modifier,
    passphraseInputFieldState = inputFieldState,
    errorMessage = errorMessage(inputFieldState),
    textFieldValue = textFieldValue,
    isMaskable = false,
    colors = WalletTextFieldColors.textFieldColors(),
    keyboardImeAction = ImeAction.Go,
    onKeyboardAction = onConfirm,
    label = {
        RecoveryKeyInputLabel(inputFieldState = inputFieldState)
    },
    supportingText = {
        RecoveryKeyInputSupportingText(inputFieldState)
    },
    onTextFieldValueChange = onTextFieldValueChange,
    onAnimationFinished = {},
)

@Composable
private fun errorMessage(
    inputFieldState: PassphraseInputFieldState,
): String? = when (inputFieldState) {
    is PassphraseInputFieldState.Typing,
    is PassphraseInputFieldState.Success -> null

    is PassphraseInputFieldState.Error -> stringResource(R.string.tk_backup_confirmRecoveryKey_inputError, inputFieldState.errorCode)
}

@Composable
private fun RecoveryKeyInputLabel(
    inputFieldState: PassphraseInputFieldState,
) = WalletTexts.BodyLarge(
    text = stringResource(R.string.tk_backup_confirmRecoveryKey_label),
    color = if (inputFieldState is PassphraseInputFieldState.Error) {
        WalletTheme.colorScheme.error
    } else {
        WalletTheme.colorScheme.onSurfaceVariant
    }
)

@Composable
private fun RecoveryKeyInputSupportingText(
    inputFieldState: PassphraseInputFieldState,
) {
    val errorMessage = errorMessage(inputFieldState)
    WalletTexts.BodySmall(
        modifier = if (errorMessage != null) Modifier.clearAndSetSemantics {} else Modifier,
        text = errorMessage ?: stringResource(R.string.tk_backup_confirmRecoveryKey_body),
        color = if (errorMessage != null) WalletTheme.colorScheme.error else WalletTheme.colorScheme.onSurfaceVariant,
    )
}

@Composable
private fun ConfirmButton(
    enabled: Boolean,
    onConfirm: () -> Unit,
) = Buttons.FilledPrimary(
    text = stringResource(R.string.tk_global_continue_button),
    enabled = enabled,
    onClick = onConfirm,
)

@WalletAllScreenPreview
@Composable
private fun ConfirmRecoveryKeyScreenPreview() {
    WalletTheme {
        ConfirmRecoveryKeyScreenContent(
            textFieldValue = TextFieldValue("ZKU-N4o!rDt-GuV%"),
            inputFieldState = PassphraseInputFieldState.Error("BU400-1234"),
            isConfirmEnabled = true,
            onTextFieldValueChange = {},
            onConfirm = {},
        )
    }
}
