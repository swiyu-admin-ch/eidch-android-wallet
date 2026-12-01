package ch.admin.foitt.wallet.feature.eIdApplicationProcess.presentation

import ch.admin.foitt.wallet.platform.eIdApplicationProcess.domain.model.EIdDocumentSelection
import ch.admin.foitt.wallet.platform.eIdApplicationProcess.domain.usecase.GetDocumentSelection
import ch.admin.foitt.wallet.platform.navigation.NavigationManager
import ch.admin.foitt.wallet.platform.navigation.domain.model.Destination
import ch.admin.foitt.wallet.platform.scaffold.domain.model.TopBarBackground
import ch.admin.foitt.wallet.platform.scaffold.domain.model.TopBarState
import ch.admin.foitt.wallet.platform.scaffold.domain.usecase.SetTopBarState
import ch.admin.foitt.wallet.platform.scaffold.presentation.ScreenViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

@HiltViewModel
class EIdNfcLogoInfoViewModel @Inject constructor(
    private val navManager: NavigationManager,
    getDocumentSelection: GetDocumentSelection,
    setTopBarState: SetTopBarState,
) : ScreenViewModel(setTopBarState = setTopBarState) {

    override val topBarState: TopBarState = TopBarState.Custom(
        onUp = ::onBack,
        topBarBackground = TopBarBackground.CLUSTER
    )

    val documentSelection: StateFlow<EIdDocumentSelection> = getDocumentSelection()

    fun onBack() {
        navManager.popBackStack()
    }

    fun onPositiveClick() {
        navManager.navigateTo(Destination.EIdPrivacyPolicyScreen)
    }

    fun onNegativeClick() {
        navManager.navigateTo(Destination.EIdOnSiteProcessScreen)
    }
}
