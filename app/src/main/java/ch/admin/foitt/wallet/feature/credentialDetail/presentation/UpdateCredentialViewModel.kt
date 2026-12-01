package ch.admin.foitt.wallet.feature.credentialDetail.presentation

import androidx.lifecycle.viewModelScope
import ch.admin.foitt.errorhandling.domain.model.ViewmodelPrefixes
import ch.admin.foitt.errorhandling.domain.model.util.log
import ch.admin.foitt.wallet.R
import ch.admin.foitt.wallet.feature.credentialDetail.presentation.model.RefreshToastEvent
import ch.admin.foitt.wallet.platform.composables.presentation.adapter.GetDrawableFromImageData
import ch.admin.foitt.wallet.platform.credential.domain.usecase.GetIssuerDisplay
import ch.admin.foitt.wallet.platform.credential.domain.usecase.RefreshCredential
import ch.admin.foitt.wallet.platform.credentialRefresh.domain.usecase.IsCredentialRefreshable
import ch.admin.foitt.wallet.platform.credentialRefresh.domain.usecase.IsCredentialRevoked
import ch.admin.foitt.wallet.platform.credentialStatus.domain.usecase.UpdateCredentialStatus
import ch.admin.foitt.wallet.platform.locale.domain.usecase.GetLocalizedDisplay
import ch.admin.foitt.wallet.platform.navigation.NavigationManager
import ch.admin.foitt.wallet.platform.scaffold.domain.model.TopBarBackground
import ch.admin.foitt.wallet.platform.scaffold.domain.model.TopBarState
import ch.admin.foitt.wallet.platform.scaffold.domain.usecase.SetTopBarState
import ch.admin.foitt.wallet.platform.scaffold.presentation.ScreenViewModel
import ch.admin.foitt.wallet.platform.ssi.domain.repository.VerifiableCredentialRepository
import ch.admin.foitt.wallet.platform.utils.UiString
import ch.admin.foitt.wallet.platform.utils.epochSecondsToZonedDateTime
import ch.admin.foitt.wallet.platform.utils.toPainter
import ch.admin.foitt.wallet.platform.utils.trackCompletion
import com.github.michaelbull.result.get
import com.github.michaelbull.result.onErr
import com.github.michaelbull.result.onOk
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.scan
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import timber.log.Timber
import java.time.ZonedDateTime

@HiltViewModel(assistedFactory = UpdateCredentialViewModel.Factory::class)
internal class UpdateCredentialViewModel @AssistedInject constructor(
    private val navManager: NavigationManager,
    private val getDrawableFromImageData: GetDrawableFromImageData,
    private val verifiableCredentialRepository: VerifiableCredentialRepository,
    private val refreshCredential: RefreshCredential,
    private val updateCredentialStatus: UpdateCredentialStatus,
    private val isCredentialRefreshable: IsCredentialRefreshable,
    private val isCredentialRevoked: IsCredentialRevoked,
    getLocalizedDisplay: GetLocalizedDisplay,
    getCredentialIssuerDisplaysFlow: GetIssuerDisplay,
    setTopBarState: SetTopBarState,
    @Assisted val credentialId: Long,
) : ScreenViewModel(setTopBarState) {
    override val topBarState = TopBarState.Custom(
        onUp = navManager::popBackStack,
        title = UiString.Resource(R.string.credentialUpdate_title),
        topBarBackground = TopBarBackground.CLUSTER
    )

    @AssistedFactory
    interface Factory {
        fun create(credentialId: Long): UpdateCredentialViewModel
    }

    private val _toastEvents = MutableStateFlow<RefreshToastEvent>(RefreshToastEvent.None)
    val toastEvents = _toastEvents.asStateFlow()

    val isRefreshed = toastEvents.scan(false) { currentValue, event ->
        when (event) {
            is RefreshToastEvent.None -> currentValue
            is RefreshToastEvent.Success -> true
            is RefreshToastEvent.Failure -> false
        }
    }.toStateFlow(false)

    private val _isUpdating = MutableStateFlow(false)
    private val isUpdating = _isUpdating.asStateFlow()

    data class RefreshDetails(
        val isRefreshable: Boolean,
        val isRevoked: Boolean,
        val wasRefreshedOnce: Boolean,
        val lastRenewal: ZonedDateTime?,
    )

    private val _refreshDetails = MutableStateFlow<RefreshDetails?>(null)
    val refreshDetails = _refreshDetails.asStateFlow()

    val isLoading: StateFlow<Boolean> = combine(
        refreshDetails,
        isUpdating,
    ) { isRefreshable, isUpdating ->
        isRefreshable == null || isUpdating
    }.toStateFlow(true)

    private val credentialIssuerDisplay = getCredentialIssuerDisplaysFlow(credentialId).map { displaysResult ->
        displaysResult
            .onErr { error -> error.log(ViewmodelPrefixes.UPDATE_CREDENTIAL) }
            .get()?.let { getLocalizedDisplay(it) }
    }.distinctUntilChanged()

    val issuerName = credentialIssuerDisplay.map { issuerDisplay ->
        issuerDisplay?.name
    }.toStateFlow(null)

    val issuerPainter = credentialIssuerDisplay.map { issuerDisplay ->
        issuerDisplay?.image.let { getDrawableFromImageData(it)?.toPainter() }
    }.toStateFlow(null)

    init {
        viewModelScope.launch {
            toastEvents.collectLatest { event ->
                when (event) {
                    is RefreshToastEvent.None -> {}
                    is RefreshToastEvent.Success,
                    is RefreshToastEvent.Failure -> {
                        delay(RefreshToastEvent.delay)
                        _toastEvents.update { RefreshToastEvent.None }
                    }
                }
            }
        }
        viewModelScope.launch {
            loadRefreshDetails()
        }
    }

    private suspend fun loadRefreshDetails() {
        val credential = verifiableCredentialRepository.getById(credentialId)
            .onErr { error -> error.log(ViewmodelPrefixes.UPDATE_CREDENTIAL) }
            .get()
        val isRefreshable = isCredentialRefreshable(credentialId)
        val isRevoked = isCredentialRevoked(credentialId)
        val wasRefreshedOnce = credential?.refreshedAt != null
        val lastRenewal = (credential?.refreshedAt ?: credential?.createdAt)
            ?.epochSecondsToZonedDateTime()

        _refreshDetails.value = RefreshDetails(
            isRefreshable = isRefreshable,
            isRevoked = isRevoked,
            wasRefreshedOnce = wasRefreshedOnce,
            lastRenewal = lastRenewal,
        )
    }

    fun onUpdate() {
        viewModelScope.launch {
            val refreshResult = refreshCredential(credentialId)
            updateCredentialStatus(credentialId).onErr { error -> error.log(ViewmodelPrefixes.UPDATE_CREDENTIAL) }
            loadRefreshDetails()

            refreshResult
                .onOk {
                    Timber.d("Credential update succeeded")
                    _toastEvents.value = RefreshToastEvent.Success(
                        R.string.credentialUpdate_toast_success
                    )
                }
                .onErr { error ->
                    error.log(ViewmodelPrefixes.UPDATE_CREDENTIAL)
                    _toastEvents.value = RefreshToastEvent.Failure(
                        R.string.credentialUpdate_toast_failure
                    )
                }
        }.trackCompletion(_isUpdating)
    }
}
