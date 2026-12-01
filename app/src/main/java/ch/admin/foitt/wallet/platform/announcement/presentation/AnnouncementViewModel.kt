package ch.admin.foitt.wallet.platform.announcement.presentation

import ch.admin.foitt.wallet.platform.announcement.domain.model.Announcement
import ch.admin.foitt.wallet.platform.announcement.domain.model.announcements
import ch.admin.foitt.wallet.platform.navigation.NavigationManager
import ch.admin.foitt.wallet.platform.scaffold.domain.model.TopBarState
import ch.admin.foitt.wallet.platform.scaffold.domain.usecase.SetTopBarState
import ch.admin.foitt.wallet.platform.scaffold.presentation.ScreenViewModel
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import timber.log.Timber

@HiltViewModel(assistedFactory = AnnouncementViewModel.Factory::class)
class AnnouncementViewModel @AssistedInject constructor(
    private val navManager: NavigationManager,
    setTopBarState: SetTopBarState,
    @Assisted val announcementId: String,
) : ScreenViewModel(setTopBarState) {
    override val topBarState = TopBarState.None

    val announcement: Announcement? = announcements.find { it.id == announcementId }

    init {
        if (announcement == null) {
            navManager.popBackStack()
            Timber.w("Announcement id $announcementId not found")
        }
    }

    @AssistedFactory
    interface Factory {
        fun create(announcementId: String): AnnouncementViewModel
    }

    fun onClose() {
        navManager.popBackStack()
    }
}
