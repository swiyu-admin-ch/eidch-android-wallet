package ch.admin.foitt.wallet.feature.login.presentation

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ch.admin.foitt.wallet.R
import ch.admin.foitt.wallet.platform.composables.AdaptiveButtonContainer
import ch.admin.foitt.wallet.platform.composables.Buttons
import ch.admin.foitt.wallet.platform.composables.LoadingOverlay
import ch.admin.foitt.wallet.platform.composables.PassphraseValidationErrorToastFixed
import ch.admin.foitt.wallet.platform.composables.presentation.WindowWidthClass
import ch.admin.foitt.wallet.platform.composables.presentation.bottomSafeDrawing
import ch.admin.foitt.wallet.platform.composables.presentation.centerHorizontallyOnFullscreen
import ch.admin.foitt.wallet.platform.composables.presentation.layout.WalletLayouts
import ch.admin.foitt.wallet.platform.composables.presentation.windowWidthClass
import ch.admin.foitt.wallet.platform.passphraseInput.domain.model.PassphraseInputFieldState
import ch.admin.foitt.wallet.platform.passphraseInput.presentation.DisableAutofill
import ch.admin.foitt.wallet.platform.passphraseInput.presentation.PassphraseInputComponent
import ch.admin.foitt.wallet.platform.preview.WalletAllScreenPreview
import ch.admin.foitt.wallet.platform.scaffold.presentation.FullscreenGradient
import ch.admin.foitt.wallet.platform.utils.LocalActivity
import ch.admin.foitt.wallet.platform.utils.OnResumeEventHandler
import ch.admin.foitt.wallet.theme.Sizes
import ch.admin.foitt.wallet.theme.WalletTextFieldColors
import ch.admin.foitt.wallet.theme.WalletTexts
import ch.admin.foitt.wallet.theme.WalletTheme

@Composable
fun PassphraseLoginScreen(
    viewModel: PassphraseLoginViewModel,
) {
    OnResumeEventHandler {
        viewModel.canUseBiometrics()
    }

    DisableAutofill()

    val activity = LocalActivity.current
    BackHandler {
        viewModel.navigateBack(activity)
    }

    val keyboardController = LocalSoftwareKeyboardController.current
    val isLoading = viewModel.isLoading.collectAsStateWithLifecycle().value

    LaunchedEffect(isLoading) {
        when (isLoading) {
            true -> keyboardController?.hide()
            false -> keyboardController?.show()
        }
    }

    PassphraseLoginScreenContent(
        textFieldValue = viewModel.textFieldValue.collectAsStateWithLifecycle().value,
        passphraseInputFieldState = viewModel.passphraseInputFieldState.collectAsStateWithLifecycle().value,
        attemptsLeft = viewModel.loginAttemptsLeft.collectAsStateWithLifecycle().value,
        showSupportText = viewModel.showSupportText.collectAsStateWithLifecycle().value,
        showPassphraseErrorToast = viewModel.showPassphraseErrorToast.collectAsStateWithLifecycle().value,
        showBiometricsLoginButton = viewModel.showBiometricLoginButton.collectAsStateWithLifecycle().value,
        isLoading = isLoading,
        onTextFieldValueChange = viewModel::onTextFieldValueChange,
        onLoginWithPassphrase = viewModel::onLoginWithPassphrase,
        onLoginWithBiometrics = viewModel::onLoginWithBiometrics,
        onClosePassphraseError = viewModel::onClosePassphraseError,
    )
}

@Composable
private fun PassphraseLoginScreenContent(
    textFieldValue: TextFieldValue,
    passphraseInputFieldState: PassphraseInputFieldState,
    attemptsLeft: Int,
    showSupportText: Boolean,
    showPassphraseErrorToast: Boolean,
    showBiometricsLoginButton: Boolean,
    isLoading: Boolean,
    onTextFieldValueChange: (TextFieldValue) -> Unit,
    onLoginWithPassphrase: () -> Unit,
    onLoginWithBiometrics: () -> Unit,
    onClosePassphraseError: () -> Unit,
) {
    FullscreenGradient()

    when (currentWindowAdaptiveInfoV2().windowWidthClass()) {
        WindowWidthClass.COMPACT -> WalletLayouts.CompactContainerFloatingBottom(
            verticalArrangement = Arrangement.Top,
            content = {
                CompactContent(
                    textFieldValue = textFieldValue,
                    passphraseInputFieldState = passphraseInputFieldState,
                    attemptsLeft = attemptsLeft,
                    showSupportText = showSupportText,
                    isLoading = isLoading,
                    onTextFieldValueChange = onTextFieldValueChange,
                    onLoginWithPassphrase = onLoginWithPassphrase,
                )
            },
            auxiliaryContent = {
                AuxiliaryContent(
                    passphraseInputFieldState = passphraseInputFieldState,
                    showPassphraseErrorToast = showPassphraseErrorToast,
                    isLoading = isLoading,
                    onClosePassphraseError = onClosePassphraseError,
                )
            },
            stickyBottomContent = {
                AdaptiveButtonContainer(
                    buttons = buildList {
                        add(
                            {
                                Buttons.FilledPrimaryFixed(
                                    text = stringResource(R.string.tk_global_login_primarybutton),
                                    onClick = onLoginWithPassphrase
                                )
                            }
                        )

                        if (showBiometricsLoginButton) {
                            add(
                                {
                                    Buttons.FilledSecondaryFixed(
                                        text = stringResource(R.string.tk_global_loginbiometric_primarybutton),
                                        startIcon = painterResource(R.drawable.ic_fingerprint),
                                        onClick = onLoginWithBiometrics
                                    )
                                }
                            )
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .bottomSafeDrawing()
                        .padding(Sizes.s04)
                )
            },
        )

        else -> WalletLayouts.LargeContainerFloatingBottom(
            content = {
                LargeContent(
                    textFieldValue = textFieldValue,
                    passphraseInputFieldState = passphraseInputFieldState,
                    attemptsLeft = attemptsLeft,
                    showSupportText = showSupportText,
                    showBiometricsLoginButton = showBiometricsLoginButton,
                    isLoading = isLoading,
                    onTextFieldValueChange = onTextFieldValueChange,
                    onLoginWithPassphrase = onLoginWithPassphrase,
                    onLoginWithBiometrics = onLoginWithBiometrics,
                )
            },
            auxiliaryContent = {
                AuxiliaryContent(
                    passphraseInputFieldState = passphraseInputFieldState,
                    showPassphraseErrorToast = showPassphraseErrorToast,
                    isLoading = isLoading,
                    onClosePassphraseError = onClosePassphraseError,
                )
            }
        )
    }
    LoadingOverlay(
        showOverlay = isLoading,
        color = WalletTheme.colorScheme.primaryFixed,
    )
}

@Composable
private fun CompactContent(
    textFieldValue: TextFieldValue,
    passphraseInputFieldState: PassphraseInputFieldState,
    attemptsLeft: Int,
    showSupportText: Boolean,
    isLoading: Boolean,
    onTextFieldValueChange: (TextFieldValue) -> Unit,
    onLoginWithPassphrase: () -> Unit,
) {
    Spacer(modifier = Modifier.height(Sizes.s12))
    Content()
    Spacer(modifier = Modifier.height(Sizes.s06))
    PassphraseInputComponent(
        modifier = Modifier.fillMaxWidth(),
        passphraseInputFieldState = passphraseInputFieldState,
        errorMessage = errorMessage(
            showSupportText = showSupportText,
            attemptsLeft = attemptsLeft,
        ),
        textFieldValue = textFieldValue,
        colors = WalletTextFieldColors.textFieldColorsFixed(),
        keyboardImeAction = ImeAction.Go,
        onKeyboardAction = onLoginWithPassphrase,
        onTextFieldValueChange = onTextFieldValueChange,
        placeholder = {
            Placeholder()
        },
        supportingText = {
            if (showSupportText && !isLoading) {
                SupportingText(
                    attemptsLeft = attemptsLeft,
                    isError = passphraseInputFieldState is PassphraseInputFieldState.Error,
                )
            }
        },
        onAnimationFinished = {},
    )
}

@Composable
private fun LargeContent(
    textFieldValue: TextFieldValue,
    passphraseInputFieldState: PassphraseInputFieldState,
    attemptsLeft: Int,
    showSupportText: Boolean,
    showBiometricsLoginButton: Boolean,
    isLoading: Boolean,
    onTextFieldValueChange: (TextFieldValue) -> Unit,
    onLoginWithPassphrase: () -> Unit,
    onLoginWithBiometrics: () -> Unit,
) {
    Content()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = Sizes.s04),
    ) {
        PassphraseInputComponent(
            modifier = Modifier.weight(1f),
            passphraseInputFieldState = passphraseInputFieldState,
            errorMessage = errorMessage(
                showSupportText = showSupportText,
                attemptsLeft = attemptsLeft,
            ),
            textFieldValue = textFieldValue,
            colors = WalletTextFieldColors.textFieldColorsFixed(),
            keyboardImeAction = ImeAction.Go,
            onKeyboardAction = onLoginWithPassphrase,
            onTextFieldValueChange = onTextFieldValueChange,
            placeholder = {
                Placeholder()
            },
            supportingText = {
                if (showSupportText && !isLoading) {
                    SupportingText(
                        attemptsLeft = attemptsLeft,
                        isError = passphraseInputFieldState is PassphraseInputFieldState.Error,
                    )
                }
            },
            onAnimationFinished = {},
        )
        Spacer(modifier = Modifier.width(Sizes.s08))
        if (showBiometricsLoginButton) {
            Buttons.Icon(
                icon = R.drawable.ic_fingerprint,
                contentDescription = stringResource(R.string.tk_global_loginbiometric_primarybutton),
                onClick = onLoginWithBiometrics
            )
            Spacer(modifier = Modifier.width(Sizes.s02))
        }
        Buttons.FilledPrimaryFixed(
            text = stringResource(R.string.tk_global_login_primarybutton),
            onClick = onLoginWithPassphrase
        )
    }
}

@Composable
private fun Content() = Column(
    modifier = Modifier.centerHorizontallyOnFullscreen(),
    horizontalAlignment = Alignment.CenterHorizontally,
) {
    WalletTexts.TitleLarge(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = Sizes.s04),
        text = stringResource(R.string.tk_global_welcomeback),
        textAlign = TextAlign.Center,
        color = WalletTheme.colorScheme.onGradientFixed
    )
    Spacer(modifier = Modifier.height(Sizes.s02))
    WalletTexts.TitleSmall(
        modifier = Modifier.fillMaxWidth(),
        text = stringResource(R.string.tk_login_password_body),
        textAlign = TextAlign.Center,
        color = WalletTheme.colorScheme.onGradientFixed
    )
}

@Composable
private fun AuxiliaryContent(
    passphraseInputFieldState: PassphraseInputFieldState,
    showPassphraseErrorToast: Boolean,
    isLoading: Boolean,
    onClosePassphraseError: () -> Unit,
) {
    if (passphraseInputFieldState is PassphraseInputFieldState.Error && showPassphraseErrorToast && !isLoading) {
        PassphraseValidationErrorToastFixed(
            modifier = Modifier
                .padding(start = Sizes.s08, end = Sizes.s08, bottom = Sizes.s06),
            text = R.string.tk_login_passwordfailed_notification,
            errorCode = passphraseInputFieldState.errorCode,
            onIconEnd = onClosePassphraseError,
        )
    }
}

@Composable
private fun Placeholder() = WalletTexts.BodyLarge(
    text = stringResource(R.string.global_password_body),
    color = WalletTheme.colorScheme.onSurfaceVariantFixed
)

@Composable
private fun attemptsLeftText(
    attemptsLeft: Int,
): String = pluralStringResource(
    R.plurals.tk_login_input_error_numberOfTriesLeft,
    attemptsLeft,
    attemptsLeft
)

@Composable
private fun errorMessage(
    showSupportText: Boolean,
    attemptsLeft: Int,
): String? {
    val passwordFailed = stringResource(R.string.tk_login_passwordfailed_notification)
    return when {
        showSupportText -> "$passwordFailed ${attemptsLeftText(attemptsLeft)}"
        else -> passwordFailed
    }
}

@Composable
private fun SupportingText(
    attemptsLeft: Int,
    isError: Boolean,
) = WalletTexts.BodySmall(
    // In the error state the attempts-left info is already announced via the field's
    // error() semantics (see errorMessage), so clear semantics here to avoid a double
    // announcement. When not in error (e.g. arriving with attempts already reduced), the
    // error() semantics is absent, so keep this readable as the only carrier of the info.
    modifier = if (isError) Modifier.clearAndSetSemantics {} else Modifier,
    text = attemptsLeftText(attemptsLeft),
    color = WalletTheme.colorScheme.onGradientFixed
)

@WalletAllScreenPreview
@Composable
private fun PassphraseLoginScreenPreview() {
    WalletTheme {
        PassphraseLoginScreenContent(
            textFieldValue = TextFieldValue("abc123"),
            passphraseInputFieldState = PassphraseInputFieldState.Error("XY123-1234"),
            attemptsLeft = 4,
            showSupportText = true,
            showPassphraseErrorToast = true,
            showBiometricsLoginButton = true,
            isLoading = false,
            onTextFieldValueChange = {},
            onLoginWithPassphrase = {},
            onLoginWithBiometrics = {},
            onClosePassphraseError = {},
        )
    }
}
