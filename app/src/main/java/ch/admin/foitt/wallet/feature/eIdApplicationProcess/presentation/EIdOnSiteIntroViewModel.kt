package ch.admin.foitt.wallet.feature.eIdApplicationProcess.presentation

import android.content.Context
import ch.admin.foitt.wallet.R
import ch.admin.foitt.wallet.platform.navigation.NavigationManager
import ch.admin.foitt.wallet.platform.navigation.domain.model.Destination
import ch.admin.foitt.wallet.platform.scaffold.domain.model.TopBarAction
import ch.admin.foitt.wallet.platform.scaffold.domain.model.TopBarBackground
import ch.admin.foitt.wallet.platform.scaffold.domain.model.TopBarState
import ch.admin.foitt.wallet.platform.scaffold.domain.usecase.SetTopBarState
import ch.admin.foitt.wallet.platform.scaffold.presentation.ScreenViewModel
import ch.admin.foitt.wallet.platform.utils.UiString
import ch.admin.foitt.wallet.platform.utils.openLink
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

@HiltViewModel
internal class EIdOnSiteIntroViewModel @Inject constructor(
    @param:ApplicationContext private val appContext: Context,
    private val navManager: NavigationManager,
    setTopBarState: SetTopBarState,
) : ScreenViewModel(setTopBarState) {
    override val topBarState = TopBarState.Custom(
        title = UiString.Resource(R.string.eidRequest_onSiteIntro_screenTitle),
        onUp = navManager::popBackStack,
        actions = listOf(
            TopBarAction.Close(onClose = ::navigateBackToHome)
        ),
        topBarBackground = TopBarBackground.CLUSTER
    )

    fun onOpenRequestForm() {
        appContext.openLink(R.string.eidRequest_onSiteIntro_onSiteRequest_linkValue)
    }
    fun onSkip() = navigateBackToHome()

    private fun navigateBackToHome() {
        navManager.navigateBackToHomeScreen(popUntil = Destination.EIdIntroScreen::class)
    }
}
