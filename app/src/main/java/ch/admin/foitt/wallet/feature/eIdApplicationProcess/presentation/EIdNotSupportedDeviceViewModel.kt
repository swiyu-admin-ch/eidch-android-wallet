package ch.admin.foitt.wallet.feature.eIdApplicationProcess.presentation

import ch.admin.foitt.wallet.platform.eIdApplicationProcess.domain.model.EIdUnsupportedDeviceReason
import ch.admin.foitt.wallet.platform.navigation.NavigationManager
import ch.admin.foitt.wallet.platform.navigation.domain.model.Destination
import ch.admin.foitt.wallet.platform.scaffold.domain.model.TopBarState
import ch.admin.foitt.wallet.platform.scaffold.domain.usecase.SetTopBarState
import ch.admin.foitt.wallet.platform.scaffold.presentation.ScreenViewModel
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import timber.log.Timber

@HiltViewModel(assistedFactory = EIdNotSupportedDeviceViewModel.Factory::class)
internal class EIdNotSupportedDeviceViewModel @AssistedInject constructor(
    private val navManager: NavigationManager,
    @Assisted val reason: EIdUnsupportedDeviceReason,
    setTopBarState: SetTopBarState,
) : ScreenViewModel(setTopBarState) {

    @AssistedFactory
    interface Factory {
        fun create(reason: EIdUnsupportedDeviceReason): EIdNotSupportedDeviceViewModel
    }

    override val topBarState = TopBarState.DetailsWithCloseButton(
        titleId = null,
        onUp = navManager::popBackStack,
        onClose = ::onClose
    )

    fun onClose() = navManager.navigateBackToHomeScreen(Destination.EIdIntroScreen::class)

    init {
        Timber.w("Device is not supported because of $reason")
    }
}
