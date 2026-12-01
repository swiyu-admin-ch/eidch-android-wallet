package ch.admin.foitt.wallet.feature.changePassphrase.presentation

import androidx.compose.ui.text.input.TextFieldValue
import androidx.lifecycle.viewModelScope
import ch.admin.foitt.swiyu.shared.passwordstrengthestimator.model.PasswordStrength
import ch.admin.foitt.wallet.R
import ch.admin.foitt.wallet.feature.passwordMeter.domain.EvaluatePassword
import ch.admin.foitt.wallet.platform.messageEvents.domain.model.PassphraseFailedEvent
import ch.admin.foitt.wallet.platform.messageEvents.domain.repository.PassphraseFailedEventRepository
import ch.admin.foitt.wallet.platform.navigation.NavigationManager
import ch.admin.foitt.wallet.platform.navigation.domain.model.Destination
import ch.admin.foitt.wallet.platform.passphraseInput.domain.model.PassphraseConstraints
import ch.admin.foitt.wallet.platform.passphraseInput.domain.model.PassphraseInputFieldState
import ch.admin.foitt.wallet.platform.passphraseInput.domain.model.PassphraseValidationState
import ch.admin.foitt.wallet.platform.passphraseInput.domain.usecase.ValidatePassphrase
import ch.admin.foitt.wallet.platform.scaffold.domain.model.TopBarState
import ch.admin.foitt.wallet.platform.scaffold.domain.usecase.SetTopBarState
import ch.admin.foitt.wallet.platform.scaffold.presentation.ScreenViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.time.Duration.Companion.milliseconds

@HiltViewModel
class EnterNewPassphraseViewModel @Inject constructor(
    private val navManager: NavigationManager,
    private val validatePassphrase: ValidatePassphrase,
    private val passphraseFailedEventRepository: PassphraseFailedEventRepository,
    private val evaluatePassword: EvaluatePassword,
    private val passphraseConstraints: PassphraseConstraints,
    setTopBarState: SetTopBarState,
) : ScreenViewModel(setTopBarState) {
    override val topBarState = TopBarState.Details(
        navManager::popBackStack,
        R.string.settings_general_securityPrivacy_changePassword_newPassword_screenTitle
    )

    private val _textFieldValue = MutableStateFlow(TextFieldValue(""))
    val textFieldValue = _textFieldValue.asStateFlow()

    private var _passphraseInputFieldState: MutableStateFlow<PassphraseInputFieldState> =
        MutableStateFlow(PassphraseInputFieldState.Typing)
    val passphraseInputFieldState = _passphraseInputFieldState.asStateFlow()

    val isPassphraseValid: StateFlow<Boolean> = textFieldValue.map { textField ->
        validatePassphrase(textField.text) == PassphraseValidationState.VALID
    }.toStateFlow(false, 0)

    private val _isToastVisible = MutableStateFlow(false)
    val isToastVisible = _isToastVisible.asStateFlow()

    private var toastJob: Job? = null

    init {
        viewModelScope.launch {
            passphraseFailedEventRepository.event.collect { event ->
                when (event) {
                    PassphraseFailedEvent.FAILED -> {
                        _isToastVisible.value = true
                        toastJob?.cancel()
                        toastJob = launch {
                            delay(TOAST_DISPLAY_TIME_MILLIS.milliseconds)
                            passphraseFailedEventRepository.resetEvent()
                        }
                    }
                    PassphraseFailedEvent.NONE -> {
                        toastJob?.cancel()
                        _isToastVisible.value = false
                    }
                }
            }
        }
    }

    fun hidePassphraseFailedToast() {
        _isToastVisible.value = false
        toastJob?.cancel()
        passphraseFailedEventRepository.resetEvent()
    }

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
            navigateToConfirmNewPassphraseScreen()
            _textFieldValue.value = TextFieldValue("")
        }
    }

    private fun navigateToConfirmNewPassphraseScreen() =
        navManager.navigateTo(
            Destination.ConfirmNewPassphraseScreen(originalPassphrase = textFieldValue.value.text)
        )

    companion object {
        private const val TOAST_DISPLAY_TIME_MILLIS = 4000L
        const val STRENGTH_DEBOUNCE_MS = 250L
    }
}
