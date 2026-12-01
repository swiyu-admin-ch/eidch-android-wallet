package ch.admin.foitt.wallet.platform.authentication.domain.usecase

import androidx.annotation.CheckResult
import ch.admin.foitt.wallet.platform.authentication.domain.model.AuthenticateWithBiometricsError
import ch.admin.foitt.wallet.platform.biometricPrompt.domain.model.BiometricPromptWrapper
import com.github.michaelbull.result.Result

fun interface AuthenticateWithBiometrics {
    @CheckResult
    suspend operator fun invoke(promptWrapper: BiometricPromptWrapper): Result<Unit, AuthenticateWithBiometricsError>
}
