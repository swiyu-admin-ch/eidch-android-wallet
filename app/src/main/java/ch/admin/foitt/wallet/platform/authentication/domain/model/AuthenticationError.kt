package ch.admin.foitt.wallet.platform.authentication.domain.model

import ch.admin.foitt.errorhandling.domain.model.AppError
import ch.admin.foitt.errorhandling.domain.model.ErrorOccurrence
import ch.admin.foitt.errorhandling.domain.model.mapTo
import ch.admin.foitt.wallet.platform.biometricPrompt.domain.model.BiometricAuthenticationError
import ch.admin.foitt.wallet.platform.biometrics.domain.model.BiometricsError
import ch.admin.foitt.wallet.platform.biometrics.domain.model.GetBiometricsCipherError
import ch.admin.foitt.wallet.platform.database.domain.model.DatabaseError
import ch.admin.foitt.wallet.platform.database.domain.model.OpenDatabaseError
import ch.admin.foitt.wallet.platform.passphrase.domain.model.HashPassphraseError
import ch.admin.foitt.wallet.platform.passphrase.domain.model.LoadAndDecryptPassphraseError
import ch.admin.foitt.wallet.platform.passphrase.domain.model.PassphraseError
import ch.admin.foitt.wallet.platform.passphrase.domain.model.PepperPassphraseError

sealed interface AuthenticationError : AppError {
    data class InvalidPassphrase(override val errorOccurrence: ErrorOccurrence) : AuthenticateWithPassphraseError
    data class BiometricsInvalid(override val errorOccurrence: ErrorOccurrence) : AuthenticateWithBiometricsError
    data class Cancelled(override val errorOccurrence: ErrorOccurrence) : AuthenticateWithBiometricsError
    data class BiometricsLocked(override val errorOccurrence: ErrorOccurrence) : AuthenticateWithBiometricsError
    data class General(override val errorOccurrence: ErrorOccurrence) :
        AuthenticateWithPassphraseError,
        AuthenticateWithBiometricsError
}
sealed interface AuthenticateWithPassphraseError : AuthenticationError
sealed interface AuthenticateWithBiometricsError : AuthenticationError

fun HashPassphraseError.toAuthenticateWithPassphraseError(): AuthenticateWithPassphraseError = when (this) {
    is PassphraseError.General -> mapTo(AuthenticationError::General)
}

fun PepperPassphraseError.toAuthenticateWithPassphraseError(): AuthenticateWithPassphraseError = when (this) {
    is PassphraseError.General -> mapTo(AuthenticationError::General)
}

fun OpenDatabaseError.toAuthenticateWithPassphraseError(): AuthenticateWithPassphraseError = when (this) {
    is DatabaseError.WrongPassphrase -> mapTo(AuthenticationError::InvalidPassphrase)
    is DatabaseError.AlreadyOpen,
    is DatabaseError.SetupFailed -> mapTo(AuthenticationError::General)
}

fun GetBiometricsCipherError.toAuthenticateWithBiometricsError(): AuthenticateWithBiometricsError = when (this) {
    is BiometricsError.InvalidatedKey -> mapTo(AuthenticationError::BiometricsInvalid)
    is BiometricsError.General -> mapTo(AuthenticationError::General)
}

fun BiometricAuthenticationError.toAuthenticateWithBiometricsError(): AuthenticateWithBiometricsError = when (this) {
    is BiometricAuthenticationError.PromptCancelled -> mapTo(AuthenticationError::Cancelled)
    is BiometricAuthenticationError.PromptFailure -> mapTo(AuthenticationError::General)
    is BiometricAuthenticationError.PromptLocked -> mapTo(AuthenticationError::BiometricsLocked)
    is BiometricAuthenticationError.BiometricsUnavailable,
    is BiometricAuthenticationError.General -> mapTo(AuthenticationError::General)
}

fun LoadAndDecryptPassphraseError.toAuthenticateWithBiometricsError(): AuthenticateWithBiometricsError = when (this) {
    is PassphraseError.General -> mapTo(AuthenticationError::General)
}

fun OpenDatabaseError.toAuthenticateWithBiometricsError(): AuthenticateWithBiometricsError = when (this) {
    is DatabaseError.AlreadyOpen,
    is DatabaseError.SetupFailed,
    is DatabaseError.WrongPassphrase -> mapTo(AuthenticationError::General)
}
