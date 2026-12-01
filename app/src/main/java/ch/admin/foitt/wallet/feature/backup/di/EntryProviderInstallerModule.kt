package ch.admin.foitt.wallet.feature.backup.di

import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import ch.admin.foitt.wallet.feature.backup.presentation.AuthenticateWithPassphraseScreen
import ch.admin.foitt.wallet.feature.backup.presentation.AuthenticateWithPassphraseViewModel
import ch.admin.foitt.wallet.feature.backup.presentation.BackupScreen
import ch.admin.foitt.wallet.feature.backup.presentation.BackupViewModel
import ch.admin.foitt.wallet.feature.backup.presentation.ConfirmRecoveryKeyScreen
import ch.admin.foitt.wallet.feature.backup.presentation.ConfirmRecoveryKeyViewModel
import ch.admin.foitt.wallet.feature.backup.presentation.RecoveryKeyScreen
import ch.admin.foitt.wallet.feature.backup.presentation.RecoveryKeyViewModel
import ch.admin.foitt.wallet.platform.navigation.domain.model.Destination
import ch.admin.foitt.wallet.platform.navigation.domain.model.EntryProviderInstaller
import ch.admin.foitt.wallet.platform.scaffold.presentation.SyncedScaffoldScreen
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ActivityRetainedComponent
import dagger.multibindings.IntoSet

@Module
@InstallIn(ActivityRetainedComponent::class)
object EntryProviderInstallerModule {

    @IntoSet
    @Provides
    fun provideEntryProviderInstaller(): EntryProviderInstaller = {
        entry<Destination.BackupScreen> {
            val viewModel = hiltViewModel<BackupViewModel>()
            SyncedScaffoldScreen(viewModel = viewModel) {
                BackupScreen(viewModel)
            }
        }
        entry<Destination.AuthenticateWithPassphraseScreen> { navKey ->
            val viewModel =
                hiltViewModel<AuthenticateWithPassphraseViewModel, AuthenticateWithPassphraseViewModel.Factory>(
                    creationCallback = { factory ->
                        factory.create(backupFlow = navKey.backupFlow)
                    }
                )
            SyncedScaffoldScreen(viewModel = viewModel) {
                AuthenticateWithPassphraseScreen(viewModel)
            }
        }
        entry<Destination.RecoveryKeyScreen> { navKey ->
            val viewModel = hiltViewModel<RecoveryKeyViewModel, RecoveryKeyViewModel.Factory>(
                creationCallback = { factory ->
                    factory.create(backupFlow = navKey.backupFlow)
                }
            )
            SyncedScaffoldScreen(viewModel = viewModel) {
                RecoveryKeyScreen(viewModel)
            }
        }
        entry<Destination.ConfirmRecoveryKeyScreen> {
            val viewModel = hiltViewModel<ConfirmRecoveryKeyViewModel>()
            SyncedScaffoldScreen(viewModel = viewModel) {
                ConfirmRecoveryKeyScreen(viewModel)
            }
        }
    }
}
