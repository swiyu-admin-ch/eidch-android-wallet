package ch.admin.foitt.wallet.feature.eIdApplicationProcess.presentation

import ch.admin.foitt.wallet.feature.eIdApplicationProcess.presentation.model.NoChipDocumentUiState
import ch.admin.foitt.wallet.platform.eIdApplicationProcess.domain.model.EIdDocumentSelection
import ch.admin.foitt.wallet.platform.eIdApplicationProcess.domain.usecase.GetDocumentSelection
import ch.admin.foitt.wallet.platform.eIdApplicationProcess.domain.usecase.SetDocumentSelection
import ch.admin.foitt.wallet.platform.navigation.NavigationManager
import ch.admin.foitt.wallet.platform.navigation.domain.model.Destination
import ch.admin.foitt.wallet.platform.scaffold.domain.model.TopBarState
import ch.admin.foitt.wallet.platform.scaffold.domain.usecase.SetTopBarState
import ch.admin.foitt.wallet.platform.scaffold.presentation.ScreenViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

@HiltViewModel
internal class EIdNoChipDocumentViewModel @Inject constructor(
    private val navManager: NavigationManager,
    private val setDocumentSelection: SetDocumentSelection,
    getDocumentSelection: GetDocumentSelection,
    setTopBarState: SetTopBarState
) : ScreenViewModel(setTopBarState = setTopBarState) {

    override val topBarState: TopBarState = TopBarState.WithCloseButton(
        onClose = ::onClose
    )

    val uiState: StateFlow<NoChipDocumentUiState> = getDocumentSelection()
        .map { documentSelection ->
            when (documentSelection) {
                EIdDocumentSelection.IDENTITY_CARD,
                EIdDocumentSelection.PASSPORT -> NoChipDocumentUiState.SwissIdCard

                EIdDocumentSelection.EU_EFTA_RESIDENT_PERMIT,
                EIdDocumentSelection.NON_EU_EFTA_RESIDENT_PERMIT,
                EIdDocumentSelection.LEGITIMATION_CARD -> NoChipDocumentUiState.ResidentPermit
            }
        }.toStateFlow(NoChipDocumentUiState.ResidentPermit)

    fun onClose() = navManager.navigateBackToHomeScreen(Destination.EIdGuardianshipScreen::class)

    fun onOpenOnSiteRequest() {
        navManager.navigateTo(Destination.EIdOnSiteIntroScreen)
    }

    fun onUseSwissPassport() {
        setDocumentSelection(EIdDocumentSelection.PASSPORT)
        navManager.popUpToAndNavigate(
            popToInclusive = Destination.EIdNfcLogoInfoScreen::class,
            destination = Destination.EIdPrivacyPolicyScreen,
        )
    }
}
