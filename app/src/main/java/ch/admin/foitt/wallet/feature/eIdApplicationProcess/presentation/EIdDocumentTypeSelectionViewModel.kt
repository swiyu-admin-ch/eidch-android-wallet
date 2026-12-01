package ch.admin.foitt.wallet.feature.eIdApplicationProcess.presentation

import ch.admin.foitt.wallet.R
import ch.admin.foitt.wallet.platform.navigation.NavigationManager
import ch.admin.foitt.wallet.platform.navigation.domain.model.Destination
import ch.admin.foitt.wallet.platform.scaffold.domain.model.TopBarAction
import ch.admin.foitt.wallet.platform.scaffold.domain.model.TopBarBackground
import ch.admin.foitt.wallet.platform.scaffold.domain.model.TopBarState
import ch.admin.foitt.wallet.platform.scaffold.domain.usecase.SetTopBarState
import ch.admin.foitt.wallet.platform.scaffold.presentation.ScreenViewModel
import ch.admin.foitt.wallet.platform.utils.UiString
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class EIdDocumentTypeSelectionViewModel @Inject constructor(
    private val navManager: NavigationManager,
    setTopBarState: SetTopBarState,
) : ScreenViewModel(setTopBarState) {
    override val topBarState = TopBarState.Custom(
        title = UiString.Resource(R.string.eidRequest_documentTypeSelection_screenTitle),
        onUp = navManager::popBackStack,
        actions = listOf(
            TopBarAction.Close(
                onClose = {
                    navManager.navigateBackToHomeScreen(popUntil = Destination.EIdIntroScreen::class)
                }
            )
        ),
        topBarBackground = TopBarBackground.CLUSTER
    )

    fun onDocumentTypeSelected(useSwissDocuments: Boolean) {
        navManager.navigateTo(Destination.EIdDocumentSelectionScreen(useSwissDocuments = useSwissDocuments))
    }
}
