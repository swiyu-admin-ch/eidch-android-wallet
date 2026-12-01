package ch.admin.foitt.wallet.feature.passwordMeter.di

import ch.admin.foitt.swiyu.shared.passwordstrengthestimator.PasswordEvaluator
import ch.admin.foitt.wallet.feature.passwordMeter.domain.EvaluatePassword
import ch.admin.foitt.wallet.feature.passwordMeter.domain.implementation.EvaluatePasswordImpl
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ActivityRetainedComponent

@Module
@InstallIn(ActivityRetainedComponent::class)
internal interface PasswordMeterModule {

    @Binds
    fun bindEvaluatePassword(
        useCase: EvaluatePasswordImpl
    ): EvaluatePassword

    companion object {
        @Provides
        fun providePasswordEvaluator(): PasswordEvaluator = PasswordEvaluator()
    }
}
