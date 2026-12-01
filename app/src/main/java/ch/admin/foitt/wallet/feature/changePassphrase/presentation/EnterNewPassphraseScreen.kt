package ch.admin.foitt.wallet.feature.changePassphrase.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.TextFieldValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ch.admin.foitt.swiyu.shared.passwordstrengthestimator.model.PasswordStrength
import ch.admin.foitt.wallet.R
import ch.admin.foitt.wallet.feature.passphraseInput.presentation.PasswordRecommendations
import ch.admin.foitt.wallet.platform.composables.AdaptiveBottomButtonBar
import ch.admin.foitt.wallet.platform.composables.Buttons
import ch.admin.foitt.wallet.platform.composables.Callouts
import ch.admin.foitt.wallet.platform.composables.PasswordStrengthMeter
import ch.admin.foitt.wallet.platform.composables.ToastAnimated
import ch.admin.foitt.wallet.platform.composables.presentation.ClusterCard
import ch.admin.foitt.wallet.platform.composables.presentation.WindowWidthClass
import ch.admin.foitt.wallet.platform.composables.presentation.layout.WalletLayouts
import ch.admin.foitt.wallet.platform.composables.presentation.windowWidthClass
import ch.admin.foitt.wallet.platform.passphraseInput.domain.model.PassphraseInputFieldState
import ch.admin.foitt.wallet.platform.passphraseInput.presentation.DisableAutofill
import ch.admin.foitt.wallet.platform.passphraseInput.presentation.PassphraseInputComponent
import ch.admin.foitt.wallet.platform.preview.WalletAllScreenPreview
import ch.admin.foitt.wallet.platform.utils.TestTags
import ch.admin.foitt.wallet.theme.Sizes
import ch.admin.foitt.wallet.theme.WalletTextFieldColors
import ch.admin.foitt.wallet.theme.WalletTexts
import ch.admin.foitt.wallet.theme.WalletTheme

@Composable
fun EnterNewPassphraseScreen(viewModel: EnterNewPassphraseViewModel) {
    DisableAutofill()

    EnterNewPassphraseScreenContent(
        textFieldValue = viewModel.textFieldValue.collectAsStateWithLifecycle().value,
        passphraseInputFieldState = viewModel.passphraseInputFieldState.collectAsStateWithLifecycle().value,
        passwordStrength = viewModel.passwordStrength.collectAsStateWithLifecycle().value,
        isPassphraseValid = viewModel.isPassphraseValid.collectAsStateWithLifecycle().value,
        isToastVisible = viewModel.isToastVisible.collectAsStateWithLifecycle().value,
        onTextFieldValueChange = viewModel::onTextFieldValueChange,
        onCheckPassphrase = viewModel::onCheckPassphrase,
        onCloseToast = viewModel::hidePassphraseFailedToast,
    )
}

@Composable
private fun EnterNewPassphraseScreenContent(
    textFieldValue: TextFieldValue,
    passphraseInputFieldState: PassphraseInputFieldState,
    passwordStrength: PasswordStrength?,
    isPassphraseValid: Boolean,
    isToastVisible: Boolean,
    onTextFieldValueChange: (TextFieldValue) -> Unit,
    onCheckPassphrase: () -> Unit,
    onCloseToast: () -> Unit,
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
                    passwordStrength = passwordStrength,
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
                    passwordStrength = passwordStrength,
                    isPassphraseValid = isPassphraseValid,
                    onTextFieldValueChange = onTextFieldValueChange,
                    onCheckPassphrase = onCheckPassphrase
                )
            },
        )
    }
    ToastAnimated(
        modifier = Modifier
            .fillMaxSize()
            .imePadding(),
        isVisible = isToastVisible,
        isSnackBarDesign = true,
        message = R.string.settings_general_securityPrivacy_changePassword_tooMany_attempts,
        iconEnd = R.drawable.wallet_ic_cross,
        onCloseToast = onCloseToast,
        contentBottomPadding = Sizes.s24
    )
}

@Composable
private fun CompactContent(
    textFieldValue: TextFieldValue,
    passphraseInputFieldState: PassphraseInputFieldState,
    passwordStrength: PasswordStrength?,
    onTextFieldValueChange: (TextFieldValue) -> Unit,
    onCheckPassphrase: () -> Unit,
) {
    Spacer(modifier = Modifier.height(Sizes.s04))

    Callouts.WarningCallout(
        modifier = Modifier.fillMaxWidth(),
        label = R.string.changepassword_warning_remember,
    )

    Spacer(modifier = Modifier.height(Sizes.s04))

    ClusterCard(
        modifier = Modifier.fillMaxWidth()
    ) {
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
            keyboardImeAction = ImeAction.Next,
            onKeyboardAction = onCheckPassphrase,
            onTextFieldValueChange = onTextFieldValueChange,
            onAnimationFinished = {},
        )
        PasswordStrengthMeter(
            strength = passwordStrength,
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = Sizes.s04, end = Sizes.s04, bottom = Sizes.s04)
        )
    }
    Spacer(modifier = Modifier.height(Sizes.s02))
    SupportingText(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = Sizes.s04)
    )

    Spacer(modifier = Modifier.height(Sizes.s02))
    PasswordRecommendations(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = Sizes.s04)
    )
}

@Composable
private fun LargeContent(
    textFieldValue: TextFieldValue,
    passphraseInputFieldState: PassphraseInputFieldState,
    isPassphraseValid: Boolean,
    passwordStrength: PasswordStrength?,
    onTextFieldValueChange: (TextFieldValue) -> Unit,
    onCheckPassphrase: () -> Unit,
) {
    Spacer(modifier = Modifier.height(Sizes.s04))

    Callouts.WarningCallout(
        modifier = Modifier.fillMaxWidth(),
        label = R.string.changepassword_warning_remember,
    )

    Spacer(modifier = Modifier.height(Sizes.s04))

    Row(
        modifier = Modifier.fillMaxWidth()
    ) {
        ClusterCard(
            modifier = Modifier.weight(1f)
        ) {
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
                keyboardImeAction = ImeAction.Next,
                onKeyboardAction = onCheckPassphrase,
                onTextFieldValueChange = onTextFieldValueChange,
                onAnimationFinished = {},
            )
            PasswordStrengthMeter(
                strength = passwordStrength,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = Sizes.s04, end = Sizes.s04, bottom = Sizes.s04)
            )
        }
        Spacer(modifier = Modifier.width(Sizes.s08))
        BottomButton(
            enabled = isPassphraseValid,
            onCheckPassphrase = onCheckPassphrase
        )
    }

    Spacer(modifier = Modifier.height(Sizes.s02))
    SupportingText(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = Sizes.s04)
    )

    Spacer(modifier = Modifier.height(Sizes.s02))
    PasswordRecommendations(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = Sizes.s04)
    )
}

@Composable
private fun Label(
    passphraseInputFieldState: PassphraseInputFieldState,
) = WalletTexts.BodyLarge(
    text = stringResource(R.string.settings_general_securityPrivacy_changePassword_newPassword_screenTitle),
    color = if (passphraseInputFieldState is PassphraseInputFieldState.Error) {
        WalletTheme.colorScheme.error
    } else {
        WalletTheme.colorScheme.onSurfaceVariant
    }
)

@Composable
private fun SupportingText(
    modifier: Modifier = Modifier
) = WalletTexts.BodySmall(
    modifier = modifier,
    text = stringResource(R.string.settings_general_securityPrivacy_changePassword_newPassword_length_note),
    color = WalletTheme.colorScheme.onSurfaceVariant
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
private fun EnterNewPassphraseScreenPreview() {
    WalletTheme {
        EnterNewPassphraseScreenContent(
            textFieldValue = TextFieldValue("abc123"),
            passphraseInputFieldState = PassphraseInputFieldState.Typing,
            isPassphraseValid = true,
            onTextFieldValueChange = {},
            onCheckPassphrase = {},
            isToastVisible = true,
            onCloseToast = {},
            passwordStrength = PasswordStrength.MODERATE,
        )
    }
}
