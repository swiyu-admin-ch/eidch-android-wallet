package ch.admin.foitt.wallet.feature.backup.presentation

import android.content.Context
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.viewModelScope
import ch.admin.foitt.errorhandling.domain.model.ViewmodelPrefixes
import ch.admin.foitt.errorhandling.domain.model.util.log
import ch.admin.foitt.wallet.R
import ch.admin.foitt.wallet.feature.backup.domain.usecase.GetLastBackupFlow
import ch.admin.foitt.wallet.platform.authentication.domain.model.AuthenticationError
import ch.admin.foitt.wallet.platform.authentication.domain.usecase.AuthenticateWithBiometrics
import ch.admin.foitt.wallet.platform.backup.domain.model.BackupFlow
import ch.admin.foitt.wallet.platform.biometricPrompt.domain.model.BiometricPromptType
import ch.admin.foitt.wallet.platform.biometricPrompt.presentation.AndroidBiometricPrompt
import ch.admin.foitt.wallet.platform.biometrics.domain.usecase.ResetBiometrics
import ch.admin.foitt.wallet.platform.locale.domain.usecase.GetCurrentAppLocale
import ch.admin.foitt.wallet.platform.login.domain.model.CanUseBiometricsForLoginResult
import ch.admin.foitt.wallet.platform.login.domain.usecase.CanUseBiometricsForLogin
import ch.admin.foitt.wallet.platform.login.domain.usecase.ResetLockout
import ch.admin.foitt.wallet.platform.navigation.NavigationManager
import ch.admin.foitt.wallet.platform.navigation.domain.model.Destination
import ch.admin.foitt.wallet.platform.scaffold.domain.model.TopBarState
import ch.admin.foitt.wallet.platform.scaffold.domain.usecase.SetTopBarState
import ch.admin.foitt.wallet.platform.scaffold.presentation.ScreenViewModel
import ch.admin.foitt.wallet.platform.utils.asDayMonthYearHoursMinutes
import ch.admin.foitt.wallet.platform.utils.epochSecondsToZonedDateTime
import ch.admin.foitt.wallet.platform.utils.openLink
import com.github.michaelbull.result.mapBoth
import com.github.michaelbull.result.onErr
import com.github.michaelbull.result.onOk
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

@HiltViewModel
class BackupViewModel @Inject constructor(
    setTopBarState: SetTopBarState,
    private val navManager: NavigationManager,
    getLastBackupFlow: GetLastBackupFlow,
    private val getCurrentAppLocale: GetCurrentAppLocale,
    @param:ApplicationContext private val appContext: Context,
    private val canUseBiometricsForLogin: CanUseBiometricsForLogin,
    private val authenticateWithBiometrics: AuthenticateWithBiometrics,
    private val resetLockout: ResetLockout,
    private val resetBiometrics: ResetBiometrics,
) : ScreenViewModel(setTopBarState) {
    override val topBarState = TopBarState.Details(navManager::popBackStack, R.string.tk_settings_backup_title)

    private val initialTimestamp: String? = null
    val lastBackup = getLastBackupFlow().map { result ->
        result.mapBoth(
            success = {
                it?.epochSecondsToZonedDateTime()?.asDayMonthYearHoursMinutes(getCurrentAppLocale())
            },
            failure = { error ->
                error.log(ViewmodelPrefixes.BACKUP)
                null
            }
        )
    }.toStateFlow(initialTimestamp)

    fun onMoreInformation() = appContext.openLink(R.string.tk_settings_backup_swiyuBackup_moreInformation_link_value)

    fun onExport(activity: FragmentActivity) = viewModelScope.launch {
        canUseBiometricsForLogin().let { result ->
            if (result == CanUseBiometricsForLoginResult.Usable) {
                tryLoginWithBiometric(activity)
            } else {
                Timber.d("Biometrics cannot be used for login: $result")
                resetBiometrics().onErr { error -> error.log(ViewmodelPrefixes.BACKUP) }
                navigateToLoginWithPassphrase()
                return@launch
            }
        }
    }

    private suspend fun tryLoginWithBiometric(activity: FragmentActivity) {
        val biometricPromptWrapper = AndroidBiometricPrompt(
            activity = activity,
            promptType = BiometricPromptType.Login,
        )

        authenticateWithBiometrics(biometricPromptWrapper)
            .onOk {
                resetLockout()
                navManager.navigateTo(Destination.RecoveryKeyScreen(getBackupFlow()))
            }.onErr { authError ->
                when (authError) {
                    is AuthenticationError.Cancelled -> {}
                    is AuthenticationError.BiometricsInvalid -> {
                        authError.log(ViewmodelPrefixes.BACKUP)
                        resetBiometrics().onErr { error -> error.log(ViewmodelPrefixes.BACKUP) }
                        navigateToLoginWithPassphrase()
                    }
                    is AuthenticationError.BiometricsLocked,
                    is AuthenticationError.General -> {
                        authError.log(ViewmodelPrefixes.BACKUP)
                        navigateToLoginWithPassphrase()
                    }
                }
            }
    }

    private fun getBackupFlow(): BackupFlow = when (lastBackup.value) {
        null -> BackupFlow.FIRST_BACKUP
        else -> BackupFlow.NEW_BACKUP
    }

    fun navigateToLoginWithPassphrase() = navManager.navigateTo(Destination.AuthenticateWithPassphraseScreen(getBackupFlow()))

    fun onShowRecoveryKey() = navManager.navigateTo(Destination.RecoveryKeyScreen(BackupFlow.SHOW_RECOVERY_KEY))
}
