package ch.admin.foitt.wallet.feature.eIdApplicationProcess.presentation

import android.content.Context
import ch.admin.foitt.wallet.platform.eIdApplicationProcess.domain.model.EIdUnsupportedDeviceReason
import ch.admin.foitt.wallet.platform.navigation.NavigationManager
import ch.admin.foitt.wallet.platform.navigation.domain.model.Destination
import ch.admin.foitt.wallet.platform.navigation.domain.model.Destination.EIdNotSupportedDeviceScreen
import ch.admin.foitt.wallet.platform.scaffold.domain.model.TopBarState
import ch.admin.foitt.wallet.platform.scaffold.domain.usecase.SetTopBarState
import ch.admin.foitt.wallet.platform.scaffold.presentation.ScreenViewModel
import ch.admin.foitt.wallet.platform.utils.hasGyroscope
import ch.admin.foitt.wallet.platform.utils.hasNFCHardware
import ch.admin.foitt.wallet.platform.utils.isUsbImageDeviceDetected
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

@HiltViewModel
class EIdIntroViewModel @Inject constructor(
    @param:ApplicationContext private val appContext: Context,
    private val navManager: NavigationManager,
    setTopBarState: SetTopBarState,
) : ScreenViewModel(setTopBarState) {
    override val topBarState = TopBarState.Details(
        titleId = null,
        onUp = ::onBack,
    )

    val hasGyroscope = appContext.hasGyroscope()
    val hasNfc = appContext.hasNFCHardware()

    fun onRequestEId() {
        when {
            appContext.isUsbImageDeviceDetected -> navManager.navigateTo(Destination.EIdExternalDeviceDetectedScreen)
            !hasGyroscope -> navManager.navigateTo(
                EIdNotSupportedDeviceScreen(
                    reason = EIdUnsupportedDeviceReason.NoGyroscope
                )
            )
            !hasNfc -> navManager.navigateTo(
                EIdNotSupportedDeviceScreen(
                    reason = EIdUnsupportedDeviceReason.NoNFC
                )
            )
            else -> navManager.navigateTo(Destination.EIdDocumentTypeSelectionScreen)
        }
    }

    fun onSkip() = navManager.popBackStackOrToRoot()

    fun onBack() = navManager.popBackStackOrToRoot()
}
