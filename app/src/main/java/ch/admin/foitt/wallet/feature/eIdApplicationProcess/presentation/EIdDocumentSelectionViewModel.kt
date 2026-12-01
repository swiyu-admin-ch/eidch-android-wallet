package ch.admin.foitt.wallet.feature.eIdApplicationProcess.presentation

import ch.admin.foitt.wallet.R
import ch.admin.foitt.wallet.platform.eIdApplicationProcess.domain.model.EIdDocumentSelection
import ch.admin.foitt.wallet.platform.eIdApplicationProcess.domain.model.IdDocumentNfcCapability
import ch.admin.foitt.wallet.platform.eIdApplicationProcess.domain.usecase.SetDocumentSelection
import ch.admin.foitt.wallet.platform.environmentSetup.domain.repository.EnvironmentSetupRepository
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
class EIdDocumentSelectionViewModel @Inject constructor(
    private val navManager: NavigationManager,
    private val setDocumentSelection: SetDocumentSelection,
    environmentSetupRepository: EnvironmentSetupRepository,
    setTopBarState: SetTopBarState,
) : ScreenViewModel(setTopBarState) {
    override val topBarState = TopBarState.Custom(
        title = UiString.Resource(R.string.eidRequest_documentSelection_screenTitle),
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

    val showEIdMockMrzButton = environmentSetupRepository.eIdMockMrzEnabled

    fun onDocumentSelected(documentSelection: EIdDocumentSelection) {
        setDocumentSelection(documentSelection)

        val destination = when (documentSelection.nfcCapability) {
            IdDocumentNfcCapability.ALWAYS -> Destination.EIdPrivacyPolicyScreen
            IdDocumentNfcCapability.MAYBE -> Destination.EIdNfcLogoInfoScreen
            IdDocumentNfcCapability.NEVER -> Destination.EIdOnSiteProcessScreen
        }
        navManager.navigateTo(destination)
    }

    fun onClickMock() {
        navManager.navigateTo(Destination.MrzChooserScreen)
    }
}
