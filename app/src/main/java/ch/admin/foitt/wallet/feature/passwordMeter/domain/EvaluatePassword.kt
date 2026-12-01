package ch.admin.foitt.wallet.feature.passwordMeter.domain

import ch.admin.foitt.swiyu.shared.passwordstrengthestimator.model.PasswordStrength

interface EvaluatePassword {
    suspend operator fun invoke(password: String): PasswordStrength?
}
