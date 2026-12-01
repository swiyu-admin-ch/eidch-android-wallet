package ch.admin.foitt.wallet.feature.backup.presentation

import android.app.Activity
import android.content.Context
import android.content.MutableContextWrapper
import androidx.credentials.CreatePasswordRequest
import androidx.credentials.CredentialManager
import androidx.credentials.exceptions.CreateCredentialCancellationException
import androidx.lifecycle.viewModelScope
import ch.admin.foitt.errorhandling.domain.model.ErrorCode
import ch.admin.foitt.errorhandling.domain.model.ViewmodelPrefixes
import ch.admin.foitt.errorhandling.domain.model.util.log
import ch.admin.foitt.wallet.R
import ch.admin.foitt.wallet.feature.backup.domain.model.BackupError
import ch.admin.foitt.wallet.feature.backup.domain.usecase.CreateRecoveryKey
import ch.admin.foitt.wallet.feature.backup.domain.usecase.GetOrCreateRecoveryKey
import ch.admin.foitt.wallet.platform.backup.domain.model.BackupFlow
import ch.admin.foitt.wallet.platform.genericScreens.domain.model.GenericErrorScreenState
import ch.admin.foitt.wallet.platform.navigation.NavigationManager
import ch.admin.foitt.wallet.platform.navigation.domain.model.Destination
import ch.admin.foitt.wallet.platform.scaffold.domain.model.TopBarState
import ch.admin.foitt.wallet.platform.scaffold.domain.usecase.SetTopBarState
import ch.admin.foitt.wallet.platform.scaffold.presentation.ScreenViewModel
import ch.admin.foitt.wallet.platform.utils.openLink
import com.github.michaelbull.result.mapBoth
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.seconds

@HiltViewModel(assistedFactory = RecoveryKeyViewModel.Factory::class)
class RecoveryKeyViewModel @AssistedInject constructor(
    setTopBarState: SetTopBarState,
    private val navManager: NavigationManager,
    @param:ApplicationContext private val appContext: Context,
    private val getOrCreateRecoveryKey: GetOrCreateRecoveryKey,
    private val createRecoveryKey: CreateRecoveryKey,
    @Assisted val backupFlow: BackupFlow,
) : ScreenViewModel(setTopBarState) {
    override val topBarState = TopBarState.Details(navManager::popBackStack, R.string.tk_backup_recoveryKey_title)

    @AssistedFactory
    interface Factory {
        fun create(backupFlow: BackupFlow): RecoveryKeyViewModel
    }

    private val _recoveryKey = MutableStateFlow("ZKU-N4o!rDt-GuV% (hardcoded)")
    val recoveryKey = _recoveryKey.asStateFlow()

    private val _isToastVisible = MutableStateFlow(false)
    val isToastVisible = _isToastVisible.asStateFlow()

    init {
        viewModelScope.launch {
            _recoveryKey.value = getOrCreateRecoveryKey().mapBoth(
                success = {
                    it
                },
                failure = { error ->
                    error.log(ViewmodelPrefixes.RECOVERY_KEY)
                    navigateToErrorScreen(error.errorOccurrence.errorCode)
                    ""
                }
            )
        }
    }

    private fun navigateToErrorScreen(errorCode: ErrorCode) =
        navManager.navigateTo(Destination.GenericErrorScreen(GenericErrorScreenState.generic(errorCode = errorCode.value)))

    fun onMoreInformation() = appContext.openLink(R.string.tk_backup_recoveryKey_moreInformation_link_value)

    fun onSaveToPasswordManager(activity: Activity) = viewModelScope.launch {
        val credentialManager = CredentialManager.create(appContext)
        val request = CreatePasswordRequest(
            id = appContext.getString(R.string.tk_backup_recoveryKey_id),
            password = recoveryKey.value,
        )
        try {
            credentialManager.createCredential(context = MutableContextWrapper(activity), request = request)
        } catch (_: CreateCredentialCancellationException) {
            // user dismissed the prompt -> do nothing
        } catch (e: Exception) {
            val error = BackupError.createGeneralError(e)
            error.log(ViewmodelPrefixes.RECOVERY_KEY)
        }
    }

    fun onCopy() = viewModelScope.launch {
        _isToastVisible.value = true
        delay(4.seconds)
        _isToastVisible.value = false
    }

    fun onContinue() = if (backupFlow == BackupFlow.SHOW_RECOVERY_KEY) {
        navManager.popBackStack()
    } else {
        navManager.navigateTo(Destination.ConfirmRecoveryKeyScreen)
    }

    fun onNewRecoveryKey() = viewModelScope.launch {
        _recoveryKey.value = createRecoveryKey().mapBoth(
            success = {
                it
            },
            failure = { error ->
                error.log(ViewmodelPrefixes.RECOVERY_KEY)
                navigateToErrorScreen(error.errorOccurrence.errorCode)
                ""
            }
        )
    }
}
