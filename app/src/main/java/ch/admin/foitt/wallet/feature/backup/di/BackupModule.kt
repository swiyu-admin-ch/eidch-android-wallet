package ch.admin.foitt.wallet.feature.backup.di

import ch.admin.foitt.wallet.feature.backup.data.repository.BackupMetadataRepositoryImpl
import ch.admin.foitt.wallet.feature.backup.domain.repository.BackupMetadataRepository
import ch.admin.foitt.wallet.feature.backup.domain.usecase.CreateRecoveryKey
import ch.admin.foitt.wallet.feature.backup.domain.usecase.GetLastBackupFlow
import ch.admin.foitt.wallet.feature.backup.domain.usecase.GetOrCreateRecoveryKey
import ch.admin.foitt.wallet.feature.backup.domain.usecase.GetRecoveryKey
import ch.admin.foitt.wallet.feature.backup.domain.usecase.implementation.CreateRecoveryKeyImpl
import ch.admin.foitt.wallet.feature.backup.domain.usecase.implementation.GetLastBackupFlowImpl
import ch.admin.foitt.wallet.feature.backup.domain.usecase.implementation.GetOrCreateRecoveryKeyImpl
import ch.admin.foitt.wallet.feature.backup.domain.usecase.implementation.GetRecoveryKeyImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ActivityRetainedComponent

@Module
@InstallIn(ActivityRetainedComponent::class)
internal interface BackupModule {
    @Binds
    fun bindBackupMetadataRepository(
        repo: BackupMetadataRepositoryImpl
    ): BackupMetadataRepository

    @Binds
    fun bindGetRecoveryKey(
        useCase: GetRecoveryKeyImpl
    ): GetRecoveryKey

    @Binds
    fun bindCreateRecoveryKey(
        useCase: CreateRecoveryKeyImpl
    ): CreateRecoveryKey

    @Binds
    fun bindGetOrCreateRecoveryKey(
        useCase: GetOrCreateRecoveryKeyImpl
    ): GetOrCreateRecoveryKey

    @Binds
    fun bindGetLastBackupFlow(
        useCase: GetLastBackupFlowImpl
    ): GetLastBackupFlow
}
