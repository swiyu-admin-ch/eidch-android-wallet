package ch.admin.foitt.wallet.feature.onboarding.presentation

import android.annotation.SuppressLint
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.TextFieldValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ch.admin.foitt.swiyu.shared.passwordstrengthestimator.model.PasswordStrength
import ch.admin.foitt.wallet.R
import ch.admin.foitt.wallet.feature.onboarding.presentation.composables.CollectFocusEvents
import ch.admin.foitt.wallet.feature.passphraseInput.presentation.PasswordRecommendations
import ch.admin.foitt.wallet.platform.composables.AdaptiveButtonContainer
import ch.admin.foitt.wallet.platform.composables.Buttons
import ch.admin.foitt.wallet.platform.composables.Callouts
import ch.admin.foitt.wallet.platform.composables.PasswordStrengthMeter
import ch.admin.foitt.wallet.platform.composables.presentation.ClusterCard
import ch.admin.foitt.wallet.platform.composables.presentation.RequestViewFocusOnResume
import ch.admin.foitt.wallet.platform.composables.presentation.WindowWidthClass
import ch.admin.foitt.wallet.platform.composables.presentation.bottomSafeDrawing
import ch.admin.foitt.wallet.platform.composables.presentation.layout.WalletLayouts
import ch.admin.foitt.wallet.platform.composables.presentation.windowWidthClass
import ch.admin.foitt.wallet.platform.passphraseInput.domain.model.PassphraseInputFieldState
import ch.admin.foitt.wallet.platform.passphraseInput.presentation.DisableAutofill
import ch.admin.foitt.wallet.platform.passphraseInput.presentation.PassphraseInputComponent
import ch.admin.foitt.wallet.platform.preview.WalletAllScreenPreview
import ch.admin.foitt.wallet.platform.utils.TestTags
import ch.admin.foitt.wallet.theme.Sizes
import ch.admin.foitt.wallet.theme.WalletTexts
import ch.admin.foitt.wallet.theme.WalletTheme

@Composable
fun OnboardingSetupPassphraseScreen(
    viewModel: OnboardingSetupPassphraseViewModel,
) {
    RequestViewFocusOnResume()
    val passwordFocusRequester = remember { FocusRequester() }
    CollectFocusEvents(viewModel.focusEvents) {
        passwordFocusRequester.requestFocus()
    }

    DisableAutofill()

    OnboardingPassphraseScreenContent(
        textFieldValue = viewModel.textFieldValue.collectAsStateWithLifecycle().value,
        passphraseInputFieldState = viewModel.passphraseInputFieldState.collectAsStateWithLifecycle().value,
        passwordStrength = viewModel.passwordStrength.collectAsStateWithLifecycle().value,
        isPassphraseValid = viewModel.isPassphraseValid.collectAsStateWithLifecycle().value,
        onTextFieldValueChange = viewModel::onTextFieldValueChange,
        onCheckPassphrase = viewModel::onCheckPassphrase,
        passwordFocusRequester = passwordFocusRequester
    )
}

@Composable
private fun OnboardingPassphraseScreenContent(
    textFieldValue: TextFieldValue,
    passphraseInputFieldState: PassphraseInputFieldState,
    passwordStrength: PasswordStrength?,
    isPassphraseValid: Boolean,
    onTextFieldValueChange: (TextFieldValue) -> Unit,
    onCheckPassphrase: () -> Unit,
    passwordFocusRequester: FocusRequester
) {
    when (currentWindowAdaptiveInfoV2().windowWidthClass()) {
        WindowWidthClass.COMPACT -> WalletLayouts.CompactContainerFloatingBottom(
            modifier = Modifier.background(WalletTheme.colorScheme.surfaceContainerLow),
            verticalArrangement = Arrangement.Top,
            shouldScrollUnderTopBar = false,
            content = {
                CompactContent(
                    textFieldValue = textFieldValue,
                    passphraseInputFieldState = passphraseInputFieldState,
                    onTextFieldValueChange = onTextFieldValueChange,
                    passwordStrength = passwordStrength,
                    onCheckPassphrase = onCheckPassphrase,
                    passwordFocusRequester = passwordFocusRequester
                )
            },
            stickyBottomContent = {
                AdaptiveButtonContainer(
                    buttons = listOf(
                        {
                            BottomButton(
                                isEnabled = isPassphraseValid,
                                onCheckPassphrase = onCheckPassphrase,
                            )
                        }
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .bottomSafeDrawing()
                        .padding(Sizes.s04)
                )
            },
        )

        else -> WalletLayouts.LargeContainerFloatingBottom(
            modifier = Modifier.background(WalletTheme.colorScheme.surfaceContainerLow),
            verticalArrangement = Arrangement.Top,
            shouldScrollUnderTopBar = false,
            content = {
                LargeContent(
                    textFieldValue = textFieldValue,
                    passphraseInputFieldState = passphraseInputFieldState,
                    isPassphraseValid = isPassphraseValid,
                    onTextFieldValueChange = onTextFieldValueChange,
                    passwordStrength = passwordStrength,
                    onCheckPassphrase = onCheckPassphrase,
                    passwordFocusRequester = passwordFocusRequester
                )
            },
        )
    }
}

@Composable
private fun CompactContent(
    textFieldValue: TextFieldValue,
    passphraseInputFieldState: PassphraseInputFieldState,
    passwordStrength: PasswordStrength?,
    onTextFieldValueChange: (TextFieldValue) -> Unit,
    onCheckPassphrase: () -> Unit,
    passwordFocusRequester: FocusRequester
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
            modifier = Modifier
                .fillMaxWidth()
                .focusRequester(passwordFocusRequester),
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
private fun LargeContent(
    textFieldValue: TextFieldValue,
    passphraseInputFieldState: PassphraseInputFieldState,
    isPassphraseValid: Boolean,
    passwordStrength: PasswordStrength?,
    onTextFieldValueChange: (TextFieldValue) -> Unit,
    onCheckPassphrase: () -> Unit,
    passwordFocusRequester: FocusRequester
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
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(passwordFocusRequester),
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
            isEnabled = isPassphraseValid,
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
private fun BottomButton(
    isEnabled: Boolean,
    onCheckPassphrase: () -> Unit,
) = Buttons.FilledPrimary(
    enabled = isEnabled,
    modifier = Modifier.testTag(TestTags.CONTINUE_BUTTON.name),
    text = stringResource(R.string.global_continue_body),
    onClick = onCheckPassphrase
)

@SuppressLint("RememberInComposition")
@WalletAllScreenPreview
@Composable
private fun OnboardingPassphraseScreenPreview() {
    WalletTheme {
        OnboardingPassphraseScreenContent(
            textFieldValue = TextFieldValue("abc123"),
            passphraseInputFieldState = PassphraseInputFieldState.Error("XY123-1234"),
            onTextFieldValueChange = {},
            isPassphraseValid = true,
            onCheckPassphrase = {},
            passwordFocusRequester = FocusRequester(),
            passwordStrength = PasswordStrength.MODERATE
        )
    }
}
