package ch.admin.foitt.wallet.platform.authentication.domain.usecase.implementation

import androidx.annotation.CheckResult
import ch.admin.foitt.wallet.platform.authentication.domain.model.AuthenticateWithBiometricsError
import ch.admin.foitt.wallet.platform.authentication.domain.model.AuthenticationError
import ch.admin.foitt.wallet.platform.authentication.domain.model.toAuthenticateWithBiometricsError
import ch.admin.foitt.wallet.platform.authentication.domain.usecase.AuthenticateWithBiometrics
import ch.admin.foitt.wallet.platform.biometricPrompt.domain.model.BiometricAuthenticationError
import ch.admin.foitt.wallet.platform.biometricPrompt.domain.model.BiometricPromptWrapper
import ch.admin.foitt.wallet.platform.biometricPrompt.domain.usecase.LaunchBiometricPrompt
import ch.admin.foitt.wallet.platform.biometrics.domain.model.GetBiometricsCipherError
import ch.admin.foitt.wallet.platform.biometrics.domain.usecase.GetBiometricsCipher
import ch.admin.foitt.wallet.platform.biometrics.domain.usecase.ResetBiometrics
import ch.admin.foitt.wallet.platform.database.domain.model.OpenDatabaseError
import ch.admin.foitt.wallet.platform.database.domain.usecase.CheckDatabasePassphrase
import ch.admin.foitt.wallet.platform.passphrase.domain.model.LoadAndDecryptPassphraseError
import ch.admin.foitt.wallet.platform.passphrase.domain.usecase.LoadAndDecryptPassphrase
import ch.admin.foitt.wallet.platform.userInteraction.domain.usecase.UserInteraction
import com.github.michaelbull.result.Result
import com.github.michaelbull.result.coroutines.coroutineBinding
import com.github.michaelbull.result.mapError
import com.github.michaelbull.result.onErr
import timber.log.Timber
import javax.inject.Inject

class AuthenticateWithBiometricsImpl @Inject constructor(
    private val loadAndDecryptPassphrase: LoadAndDecryptPassphrase,
    private val launchBiometricPrompt: LaunchBiometricPrompt,
    private val getBiometricsCipher: GetBiometricsCipher,
    private val checkDatabasePassphrase: CheckDatabasePassphrase,
    private val userInteraction: UserInteraction,
    private val resetBiometrics: ResetBiometrics,
) : AuthenticateWithBiometrics {
    @CheckResult
    override suspend fun invoke(promptWrapper: BiometricPromptWrapper): Result<Unit, AuthenticateWithBiometricsError> {
        val result = coroutineBinding {
            val decryptionCipher = getBiometricsCipher()
                .mapError(GetBiometricsCipherError::toAuthenticateWithBiometricsError).bind()

            val initializedDecryptionCipher = launchBiometricPrompt(
                promptWrapper = promptWrapper,
                cipher = decryptionCipher,
            ).mapError(BiometricAuthenticationError::toAuthenticateWithBiometricsError).bind()

            val decryptedPassphrase = loadAndDecryptPassphrase(
                decryptionCipher = initializedDecryptionCipher
            ).mapError(LoadAndDecryptPassphraseError::toAuthenticateWithBiometricsError).bind()

            checkDatabasePassphrase(
                passphrase = decryptedPassphrase
            ).mapError(OpenDatabaseError::toAuthenticateWithBiometricsError).bind()

            Timber.d("Biometric Authentication succeeded")
        }.onErr { authWithBiometricsError ->
            onAuthFailure(authWithBiometricsError)
        }

        // completing the biometric prompt does apparently not count as a user interaction
        // -> trigger it manually
        userInteraction()

        return result
    }

    private suspend fun onAuthFailure(authError: AuthenticateWithBiometricsError) {
        when (authError) {
            is AuthenticationError.BiometricsInvalid -> resetBiometrics()
            is AuthenticationError.BiometricsLocked,
            is AuthenticationError.Cancelled,
            is AuthenticationError.General -> {}
        }
    }
}
