package ch.admin.foitt.wallet.feature.passwordMeter.domain.implementation

import ch.admin.foitt.openid4vc.di.DefaultDispatcher
import ch.admin.foitt.swiyu.shared.passwordstrengthestimator.PasswordEvaluator
import ch.admin.foitt.swiyu.shared.passwordstrengthestimator.model.PasswordStrength
import ch.admin.foitt.wallet.feature.passwordMeter.domain.EvaluatePassword
import ch.admin.foitt.wallet.platform.passphraseInput.domain.model.PassphraseConstraints
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import javax.inject.Inject

class EvaluatePasswordImpl @Inject constructor(
    private val passwordEvaluator: PasswordEvaluator,
    private val passphraseConstraints: PassphraseConstraints,
    @param:DefaultDispatcher private val dispatcher: CoroutineDispatcher,
) : EvaluatePassword {
    override suspend operator fun invoke(password: String): PasswordStrength? {
        if (password.length < passphraseConstraints.minLength) {
            return null
        }

        return withContext(dispatcher) {
            passwordEvaluator.evaluate(password)
        }
    }
}
