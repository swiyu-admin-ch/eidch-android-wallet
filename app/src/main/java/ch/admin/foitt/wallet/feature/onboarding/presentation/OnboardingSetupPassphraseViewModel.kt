package ch.admin.foitt.wallet.feature.onboarding.presentation

import androidx.compose.ui.text.input.TextFieldValue
import ch.admin.foitt.swiyu.shared.passwordstrengthestimator.model.PasswordStrength
import ch.admin.foitt.wallet.R
import ch.admin.foitt.wallet.feature.passwordMeter.domain.EvaluatePassword
import ch.admin.foitt.wallet.platform.navigation.NavigationManager
import ch.admin.foitt.wallet.platform.navigation.domain.model.Destination
import ch.admin.foitt.wallet.platform.passphraseInput.domain.model.PassphraseConstraints
import ch.admin.foitt.wallet.platform.passphraseInput.domain.model.PassphraseInputFieldState
import ch.admin.foitt.wallet.platform.passphraseInput.domain.model.PassphraseValidationState
import ch.admin.foitt.wallet.platform.passphraseInput.domain.usecase.ValidatePassphrase
import ch.admin.foitt.wallet.platform.scaffold.domain.model.TopBarState
import ch.admin.foitt.wallet.platform.scaffold.domain.usecase.SetTopBarState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.mapLatest
import javax.inject.Inject

@HiltViewModel
class OnboardingSetupPassphraseViewModel @Inject constructor(
    private val navManager: NavigationManager,
    private val validatePassphrase: ValidatePassphrase,
    private val evaluatePassword: EvaluatePassword,
    private val passphraseConstraints: PassphraseConstraints,
    setTopBarState: SetTopBarState,
) : OnboardingViewModel(setTopBarState) {

    override val topBarState = TopBarState.Details(
        titleId = R.string.tk_onboarding_password_title,
        onUp = navManager::popBackStack,
        onAXDown = {
            tryEmitFocusEvents()
        }
    )

    private val _textFieldValue = MutableStateFlow(TextFieldValue(""))
    val textFieldValue = _textFieldValue.asStateFlow()

    private var _passphraseInputFieldState: MutableStateFlow<PassphraseInputFieldState> =
        MutableStateFlow(PassphraseInputFieldState.Typing)
    val passphraseInputFieldState = _passphraseInputFieldState.asStateFlow()

    val isPassphraseValid: StateFlow<Boolean> = textFieldValue.map { textField ->
        validatePassphrase(textField.text) == PassphraseValidationState.VALID
    }.toStateFlow(false, 0)

    @OptIn(ExperimentalCoroutinesApi::class, FlowPreview::class)
    val passwordStrength: StateFlow<PasswordStrength?> = textFieldValue
        .map { it.text }
        .distinctUntilChanged()
        .debounce { text ->
            if (text.length < passphraseConstraints.minLength) 0L else STRENGTH_DEBOUNCE_MS
        }
        .mapLatest { text -> evaluatePassword(text) }
        .toStateFlow(null)

    fun onTextFieldValueChange(textFieldValue: TextFieldValue) {
        _passphraseInputFieldState.value = PassphraseInputFieldState.Typing
        _textFieldValue.value = textFieldValue
    }

    fun onCheckPassphrase() {
        if (isPassphraseValid.value) {
            _passphraseInputFieldState.value = PassphraseInputFieldState.Success
            navigateToConfirmPassphraseScreen()
            _textFieldValue.value = TextFieldValue("")
        }
    }

    private fun navigateToConfirmPassphraseScreen() =
        navManager.navigateTo(Destination.OnboardingConfirmPassphraseScreen(passphrase = textFieldValue.value.text))

    private companion object {
        const val STRENGTH_DEBOUNCE_MS = 250L
    }
}
