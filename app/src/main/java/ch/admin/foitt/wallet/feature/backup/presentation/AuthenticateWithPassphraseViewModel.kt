package ch.admin.foitt.wallet.feature.backup.presentation

import androidx.compose.ui.text.input.TextFieldValue
import androidx.lifecycle.viewModelScope
import ch.admin.foitt.errorhandling.domain.model.ViewmodelPrefixes
import ch.admin.foitt.errorhandling.domain.model.util.log
import ch.admin.foitt.wallet.R
import ch.admin.foitt.wallet.platform.authentication.domain.model.AuthenticateWithPassphraseError
import ch.admin.foitt.wallet.platform.authentication.domain.model.AuthenticationError
import ch.admin.foitt.wallet.platform.authentication.domain.usecase.AuthenticateWithPassphrase
import ch.admin.foitt.wallet.platform.backup.domain.model.BackupFlow
import ch.admin.foitt.wallet.platform.login.domain.usecase.GetLockoutDuration
import ch.admin.foitt.wallet.platform.login.domain.usecase.GetRemainingLoginAttempts
import ch.admin.foitt.wallet.platform.login.domain.usecase.IncreaseFailedLoginAttemptsCounter
import ch.admin.foitt.wallet.platform.login.domain.usecase.ResetLockout
import ch.admin.foitt.wallet.platform.navigation.NavigationManager
import ch.admin.foitt.wallet.platform.navigation.domain.model.Destination
import ch.admin.foitt.wallet.platform.passphraseInput.domain.model.PassphraseInputFieldState
import ch.admin.foitt.wallet.platform.passphraseInput.domain.model.PassphraseValidationState
import ch.admin.foitt.wallet.platform.passphraseInput.domain.usecase.ValidatePassphrase
import ch.admin.foitt.wallet.platform.scaffold.domain.model.TopBarState
import ch.admin.foitt.wallet.platform.scaffold.domain.usecase.SetTopBarState
import ch.admin.foitt.wallet.platform.scaffold.presentation.ScreenViewModel
import ch.admin.foitt.wallet.platform.utils.trackCompletion
import com.github.michaelbull.result.mapBoth
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.Duration

@HiltViewModel(assistedFactory = AuthenticateWithPassphraseViewModel.Factory::class)
class AuthenticateWithPassphraseViewModel @AssistedInject constructor(
    private val navManager: NavigationManager,
    private val getLockoutDuration: GetLockoutDuration,
    private val validatePassphrase: ValidatePassphrase,
    private val authenticateWithPassphrase: AuthenticateWithPassphrase,
    private val getRemainingLoginAttempts: GetRemainingLoginAttempts,
    private val resetLockout: ResetLockout,
    private val increaseFailedLoginAttemptsCounter: IncreaseFailedLoginAttemptsCounter,
    setTopBarState: SetTopBarState,
    @Assisted val backupFlow: BackupFlow,
) : ScreenViewModel(setTopBarState) {
    override val topBarState = TopBarState.Details(navManager::popBackStack, R.string.tk_backup_swiyuPassword_passphrase_title)

    @AssistedFactory
    interface Factory {
        fun create(
            backupFlow: BackupFlow,
        ): AuthenticateWithPassphraseViewModel
    }

    private val _textFieldValue = MutableStateFlow(TextFieldValue(""))
    val textFieldValue = _textFieldValue.asStateFlow()

    private var _passphraseInputFieldState: MutableStateFlow<PassphraseInputFieldState> =
        MutableStateFlow(PassphraseInputFieldState.Typing)
    val passphraseInputFieldState = _passphraseInputFieldState.asStateFlow()

    private var _isPassphraseValid = MutableStateFlow(
        validatePassphrase(textFieldValue.value.text) == PassphraseValidationState.VALID
    )
    val isPassphraseValid = _isPassphraseValid.asStateFlow()

    private val _remainingAuthAttempts = MutableStateFlow(getRemainingLoginAttempts())
    val remainingAuthAttempts = _remainingAuthAttempts.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading.asStateFlow()

    private val _initialSupportText = MutableStateFlow(true)
    val initialSupportText = _initialSupportText.asStateFlow()

    init {
        checkForLockout()
    }

    private fun checkForLockout() {
        val lockoutDuration = getLockoutDuration()
        if (lockoutDuration > Duration.ZERO) {
            navManager.replaceCurrentWith(Destination.LockoutScreen)
        }
    }

    fun onTextFieldValueChange(textFieldValue: TextFieldValue) {
        _passphraseInputFieldState.value = PassphraseInputFieldState.Typing
        _textFieldValue.value = textFieldValue
        _isPassphraseValid.value = validatePassphrase(textFieldValue.text) == PassphraseValidationState.VALID
    }

    fun onCheckPassphrase() {
        _passphraseInputFieldState.value = PassphraseInputFieldState.Typing
        if (isPassphraseValid.value) {
            viewModelScope.launch {
                authenticateWithPassphrase(passphrase = textFieldValue.value.text).mapBoth(
                    success = {
                        handlePassphraseSuccess()
                    },
                    failure = { error ->
                        handlePassphraseFailure(error)
                    }
                )
            }.trackCompletion(_isLoading)
        }
    }

    private fun handlePassphraseSuccess() {
        resetLockout()
        _passphraseInputFieldState.value = PassphraseInputFieldState.Success

        navManager.replaceCurrentWith(Destination.RecoveryKeyScreen(backupFlow))
    }

    private fun handlePassphraseFailure(error: AuthenticateWithPassphraseError) {
        increaseFailedLoginAttemptsCounter()
        when (error) {
            is AuthenticationError.InvalidPassphrase -> {}
            is AuthenticationError.General -> error.log(ViewmodelPrefixes.AUTHENTICATE_WITH_PASSPHRASE)
        }
        _passphraseInputFieldState.value = PassphraseInputFieldState.Error(error.errorOccurrence.errorCode.value)
        _initialSupportText.value = false
        checkRemainingAttempts()
    }

    fun checkRemainingAttempts() {
        _remainingAuthAttempts.value = getRemainingLoginAttempts()
        if (remainingAuthAttempts.value <= 0) {
            navigateToLockoutScreen()
        }
    }

    private fun navigateToLockoutScreen() = viewModelScope.launch {
        navManager.replaceCurrentWith(Destination.LockoutScreen)
    }
}
