package ch.admin.foitt.wallet.platform.announcement.di

import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import ch.admin.foitt.wallet.platform.announcement.presentation.AnnouncementScreen
import ch.admin.foitt.wallet.platform.announcement.presentation.AnnouncementViewModel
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
        entry<Destination.AnnouncementScreen> { navKey ->
            val viewModel = hiltViewModel<AnnouncementViewModel, AnnouncementViewModel.Factory>(
                creationCallback = { factory ->
                    factory.create(navKey.announcementId)
                }
            )
            SyncedScaffoldScreen(viewModel = viewModel) {
                AnnouncementScreen(viewModel = viewModel)
            }
        }
    }
}
