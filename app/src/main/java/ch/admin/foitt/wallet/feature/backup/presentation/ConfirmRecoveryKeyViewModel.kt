package ch.admin.foitt.wallet.feature.backup.presentation

import android.app.Activity
import android.content.Context
import android.content.MutableContextWrapper
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import androidx.credentials.GetPasswordOption
import androidx.credentials.PasswordCredential
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import androidx.lifecycle.viewModelScope
import ch.admin.foitt.errorhandling.domain.model.ErrorCode
import ch.admin.foitt.errorhandling.domain.model.ErrorCodes
import ch.admin.foitt.errorhandling.domain.model.ViewmodelPrefixes
import ch.admin.foitt.errorhandling.domain.model.util.log
import ch.admin.foitt.wallet.R
import ch.admin.foitt.wallet.feature.backup.domain.model.BackupError
import ch.admin.foitt.wallet.feature.backup.domain.usecase.GetRecoveryKey
import ch.admin.foitt.wallet.platform.genericScreens.domain.model.GenericErrorScreenState
import ch.admin.foitt.wallet.platform.navigation.NavigationManager
import ch.admin.foitt.wallet.platform.navigation.domain.model.Destination
import ch.admin.foitt.wallet.platform.passphraseInput.domain.model.PassphraseInputFieldState
import ch.admin.foitt.wallet.platform.scaffold.domain.model.TopBarState
import ch.admin.foitt.wallet.platform.scaffold.domain.usecase.SetTopBarState
import ch.admin.foitt.wallet.platform.scaffold.presentation.ScreenViewModel
import com.github.michaelbull.result.mapBoth
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ConfirmRecoveryKeyViewModel @Inject constructor(
    setTopBarState: SetTopBarState,
    private val navManager: NavigationManager,
    private val getRecoveryKey: GetRecoveryKey,
    @param:ApplicationContext private val appContext: Context,
) : ScreenViewModel(setTopBarState) {
    override val topBarState = TopBarState.Details(navManager::popBackStack, R.string.tk_backup_confirmRecoveryKey_title)

    private var recoveryKey: String? = null

    private var triedToGetRecoveryKeyFromPasswordManager = false

    private val _textFieldValue = MutableStateFlow(TextFieldValue(""))
    val textFieldValue = _textFieldValue.asStateFlow()

    private val _recoveryKeyInputFieldState: MutableStateFlow<PassphraseInputFieldState> =
        MutableStateFlow(PassphraseInputFieldState.Typing)
    val recoveryKeyInputFieldState = _recoveryKeyInputFieldState.asStateFlow()

    val isConfirmEnabled: StateFlow<Boolean> = textFieldValue.map { textFieldValue ->
        textFieldValue.text.length == recoveryKey?.length
    }.toStateFlow(false, 0)

    init {
        viewModelScope.launch {
            getRecoveryKey().mapBoth(
                success = { key ->
                    if (key == null) {
                        val error = BackupError.createGeneralError()
                        error.log(ViewmodelPrefixes.CONFIRM_RECOVERY_KEY)
                        navigateToErrorScreen(error.errorOccurrence.errorCode)
                    }
                    recoveryKey = key
                },
                failure = { error ->
                    error.log(ViewmodelPrefixes.CONFIRM_RECOVERY_KEY)
                    navigateToErrorScreen(error.errorOccurrence.errorCode)
                }
            )
        }
    }

    private fun navigateToErrorScreen(errorCode: ErrorCode) =
        navManager.navigateTo(Destination.GenericErrorScreen(GenericErrorScreenState.generic(errorCode = errorCode.value)))

    fun getSavedPassword(activity: Activity) {
        if (!triedToGetRecoveryKeyFromPasswordManager) {
            triedToGetRecoveryKeyFromPasswordManager = true
            viewModelScope.launch {
                val credentialManager = CredentialManager.create(appContext)
                val getPasswordOption = GetPasswordOption(
                    allowedUserIds = setOf(appContext.getString(R.string.tk_backup_recoveryKey_id)),
                    isAutoSelectAllowed = false,
                )
                val request = GetCredentialRequest.Builder()
                    .addCredentialOption(getPasswordOption)
                    .build()

                val result = try {
                    val response = credentialManager.getCredential(context = MutableContextWrapper(activity), request = request)
                    response.credential as? PasswordCredential
                } catch (_: GetCredentialCancellationException) {
                    // user dismissed the sheet
                    null
                } catch (_: NoCredentialException) {
                    // nothing saved
                    null
                } catch (e: GetCredentialException) {
                    val error = BackupError.createGeneralError(e)
                    error.log(ViewmodelPrefixes.CONFIRM_RECOVERY_KEY)
                    null
                }

                result?.let {
                    val password = it.password
                    _textFieldValue.value = TextFieldValue(text = password, selection = TextRange(password.length, password.length))
                }
            }
        }
    }

    fun onTextFieldValueChange(textFieldValue: TextFieldValue) {
        val recoveryKeyLength = recoveryKey?.length ?: return
        if (textFieldValue.text.length > recoveryKeyLength) return

        _recoveryKeyInputFieldState.value = PassphraseInputFieldState.Typing
        _textFieldValue.value = textFieldValue
    }

    fun onConfirm() {
        if (!isConfirmEnabled.value) return

        if (textFieldValue.value.text == recoveryKey) {
            _recoveryKeyInputFieldState.value = PassphraseInputFieldState.Success
            navManager.popBackStack()
        } else {
            _recoveryKeyInputFieldState.value = PassphraseInputFieldState.Error(ErrorCodes.Backup.recoveryKeyMismatchError().value)
        }
    }
}
