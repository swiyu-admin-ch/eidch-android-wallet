package ch.admin.foitt.wallet.feature.credentialOffer.presentation

import androidx.lifecycle.viewModelScope
import ch.admin.foitt.errorhandling.domain.model.ViewmodelPrefixes
import ch.admin.foitt.errorhandling.domain.model.util.log
import ch.admin.foitt.openid4vc.domain.model.credentialoffer.CredentialOffer
import ch.admin.foitt.wallet.platform.appLifecycleRepository.domain.model.AppLifecycleState
import ch.admin.foitt.wallet.platform.appLifecycleRepository.domain.usecase.GetAppLifecycleState
import ch.admin.foitt.wallet.platform.credential.domain.model.FetchCredentialError
import ch.admin.foitt.wallet.platform.credential.domain.model.FetchCredentialResult
import ch.admin.foitt.wallet.platform.credential.domain.model.PreparedIssuance
import ch.admin.foitt.wallet.platform.credential.domain.usecase.ExecuteCredentialIssuance
import ch.admin.foitt.wallet.platform.credential.domain.usecase.PrepareCredentialIssuance
import ch.admin.foitt.wallet.platform.credential.domain.usecase.SetPreparedIssuance
import ch.admin.foitt.wallet.platform.invitation.domain.model.toErrorDestination
import ch.admin.foitt.wallet.platform.invitation.domain.model.toProcessInvitationError
import ch.admin.foitt.wallet.platform.messageEvents.domain.model.CredentialEvent
import ch.admin.foitt.wallet.platform.messageEvents.domain.repository.CredentialEventRepository
import ch.admin.foitt.wallet.platform.navigation.NavigationManager
import ch.admin.foitt.wallet.platform.navigation.domain.model.Destination
import ch.admin.foitt.wallet.platform.scaffold.domain.model.TopBarState
import ch.admin.foitt.wallet.platform.scaffold.domain.usecase.SetTopBarState
import ch.admin.foitt.wallet.platform.scaffold.presentation.ScreenViewModel
import com.github.michaelbull.result.onErr
import com.github.michaelbull.result.onOk
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch

@HiltViewModel(assistedFactory = CredentialOfferLoadingViewModel.Factory::class)
class CredentialOfferLoadingViewModel @AssistedInject constructor(
    private val prepareCredentialIssuance: PrepareCredentialIssuance,
    private val executeCredentialIssuance: ExecuteCredentialIssuance,
    private val setPreparedIssuance: SetPreparedIssuance,
    private val credentialEventRepository: CredentialEventRepository,
    private val navManager: NavigationManager,
    private val getAppLifecycleState: GetAppLifecycleState,
    @Assisted private val credentialOffer: CredentialOffer,
    setTopBarState: SetTopBarState,
) : ScreenViewModel(setTopBarState) {
    override val topBarState = TopBarState.None

    @AssistedFactory
    interface Factory {
        fun create(credentialOffer: CredentialOffer): CredentialOfferLoadingViewModel
    }

    private var issuanceJob: Job? = null

    init {
        viewModelScope.launch {
            getAppLifecycleState().collect { appLifecycleState ->
                if (appLifecycleState is AppLifecycleState.Background && issuanceJob?.isActive == true) {
                    issuanceJob?.cancel()
                    issuanceJob = null
                }
            }
        }
    }

    fun startIssuance() {
        if (issuanceJob != null) return
        issuanceJob = viewModelScope.launch {
            prepareCredentialIssuance(credentialOffer)
                .onOk { preparedIssuance -> continueIssuance(preparedIssuance) }
                .onErr { error ->
                    // A canceled issuance must never navigate, the lock screen may be on top
                    currentCoroutineContext().ensureActive()
                    navigateToError(error)
                }
        }
    }

    private suspend fun continueIssuance(preparedIssuance: PreparedIssuance) {
        if (credentialOffer.grants.preAuthorizedCode?.txCode != null) {
            currentCoroutineContext().ensureActive()
            setPreparedIssuance(preparedIssuance)
            navManager.replaceCurrentWith(Destination.CredentialOfferTxCodeScreen(credentialOffer = credentialOffer))
        } else {
            val issuanceResult = executeCredentialIssuance(preparedIssuance, txCode = null)
            currentCoroutineContext().ensureActive()
            issuanceResult
                .onOk(::navigateToResult)
                .onErr(::navigateToError)
        }
    }

    private fun navigateToResult(fetchCredentialResult: FetchCredentialResult) = when (fetchCredentialResult) {
        is FetchCredentialResult.Credential -> navManager.replaceCurrentWith(
            Destination.CredentialOfferScreen(credentialId = fetchCredentialResult.credentialId)
        )
        is FetchCredentialResult.DeferredCredential -> {
            // Currently, receiving a deferred credential has a silent success
            credentialEventRepository.setEvent(CredentialEvent.ACCEPTED)
            navManager.navigateBackToHomeScreen(popUntil = navManager.currentDestination::class)
        }
    }

    private fun navigateToError(error: FetchCredentialError) {
        val invitationError = error.toProcessInvitationError()
        invitationError.log(ViewmodelPrefixes.CREDENTIAL_OFFER_LOADING)
        navManager.replaceCurrentWith(invitationError.toErrorDestination(uri = null, state = null))
    }
}
