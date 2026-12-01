package ch.admin.foitt.wallet.platform.contentHash.di

import ch.admin.foitt.wallet.platform.contentHash.domain.usecase.ComputeContentHash
import ch.admin.foitt.wallet.platform.contentHash.domain.usecase.implementation.ComputeContentHashImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ActivityRetainedComponent

@Module
@InstallIn(ActivityRetainedComponent::class)
interface ContentHashModule {
    @Binds
    fun bindComputeContentHash(
        useCase: ComputeContentHashImpl
    ): ComputeContentHash
}
