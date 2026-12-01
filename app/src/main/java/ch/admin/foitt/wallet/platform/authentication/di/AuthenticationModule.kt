package ch.admin.foitt.wallet.platform.authentication.di

import ch.admin.foitt.wallet.platform.authentication.domain.usecase.AuthenticateWithBiometrics
import ch.admin.foitt.wallet.platform.authentication.domain.usecase.AuthenticateWithPassphrase
import ch.admin.foitt.wallet.platform.authentication.domain.usecase.implementation.AuthenticateWithBiometricsImpl
import ch.admin.foitt.wallet.platform.authentication.domain.usecase.implementation.AuthenticateWithPassphraseImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ActivityRetainedComponent

@Module
@InstallIn(ActivityRetainedComponent::class)
class AuthenticationModule

@Module
@InstallIn(ActivityRetainedComponent::class)
internal interface AuthenticationBindingsModule {
    @Binds
    fun bindAuthenticateWithPassphrase(
        useCase: AuthenticateWithPassphraseImpl,
    ): AuthenticateWithPassphrase

    @Binds
    fun bindAuthenticateWithBiometrics(
        useCase: AuthenticateWithBiometricsImpl,
    ): AuthenticateWithBiometrics
}
