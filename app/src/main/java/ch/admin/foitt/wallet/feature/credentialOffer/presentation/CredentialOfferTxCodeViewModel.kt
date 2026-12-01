package ch.admin.foitt.wallet.feature.credentialOffer.presentation

import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import androidx.lifecycle.viewModelScope
import ch.admin.foitt.errorhandling.domain.model.ViewmodelPrefixes
import ch.admin.foitt.errorhandling.domain.model.util.log
import ch.admin.foitt.openid4vc.domain.model.credentialoffer.CredentialOffer
import ch.admin.foitt.openid4vc.domain.model.credentialoffer.TxCode
import ch.admin.foitt.openid4vc.domain.model.credentialoffer.TxCodeInputMode
import ch.admin.foitt.wallet.R
import ch.admin.foitt.wallet.platform.appLifecycleRepository.domain.model.AppLifecycleState
import ch.admin.foitt.wallet.platform.appLifecycleRepository.domain.usecase.GetAppLifecycleState
import ch.admin.foitt.wallet.platform.credential.domain.model.CredentialError
import ch.admin.foitt.wallet.platform.credential.domain.model.FetchCredentialError
import ch.admin.foitt.wallet.platform.credential.domain.model.FetchCredentialResult
import ch.admin.foitt.wallet.platform.credential.domain.model.PreparedIssuance
import ch.admin.foitt.wallet.platform.credential.domain.usecase.ExecuteCredentialIssuance
import ch.admin.foitt.wallet.platform.credential.domain.usecase.GetPreparedIssuance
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
import ch.admin.foitt.wallet.platform.utils.UiString
import com.github.michaelbull.result.Ok
import com.github.michaelbull.result.Result
import com.github.michaelbull.result.andThen
import com.github.michaelbull.result.onErr
import com.github.michaelbull.result.onOk
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

@HiltViewModel(assistedFactory = CredentialOfferTxCodeViewModel.Factory::class)
class CredentialOfferTxCodeViewModel @AssistedInject constructor(
    private val getPreparedIssuance: GetPreparedIssuance,
    private val setPreparedIssuance: SetPreparedIssuance,
    private val prepareCredentialIssuance: PrepareCredentialIssuance,
    private val executeCredentialIssuance: ExecuteCredentialIssuance,
    private val credentialEventRepository: CredentialEventRepository,
    private val navManager: NavigationManager,
    private val getAppLifecycleState: GetAppLifecycleState,
    @Assisted private val credentialOffer: CredentialOffer,
    private val setTopBarState: SetTopBarState,
) : ScreenViewModel(setTopBarState) {
    override val topBarState: TopBarState get() = when (uiState.value) {
        // Hide the back button for TalkBack
        CredentialOfferTxCodeUiState.Loading -> TopBarState.Empty
        else -> TopBarState.Custom(
            title = UiString.Resource(R.string.credentialOffer_txCode_screenTitle),
            onUp = ::onBack,
        )
    }

    @AssistedFactory
    interface Factory {
        fun create(credentialOffer: CredentialOffer): CredentialOfferTxCodeViewModel
    }

    val txCode: TxCode = requireNotNull(credentialOffer.grants.preAuthorizedCode?.txCode) {
        "CredentialOfferTxCodeScreen requires a credential offer with a tx_code"
    }

    private val _textFieldValue = MutableStateFlow(TextFieldValue(""))
    val textFieldValue: StateFlow<TextFieldValue> = _textFieldValue.asStateFlow()

    private val _uiState = MutableStateFlow<CredentialOfferTxCodeUiState>(CredentialOfferTxCodeUiState.Initial)
    val uiState: StateFlow<CredentialOfferTxCodeUiState> = _uiState.asStateFlow()

    val isContinueEnabled: StateFlow<Boolean> = combine(textFieldValue, uiState) { textFieldValue, uiState ->
        uiState != CredentialOfferTxCodeUiState.Loading && isComplete(textFieldValue.text)
    }.toStateFlow(false)

    private var issuanceJob: Job? = null

    init {
        viewModelScope.launch {
            getAppLifecycleState().collect { appLifecycleState ->
                if (appLifecycleState is AppLifecycleState.Background && issuanceJob?.isActive == true) {
                    issuanceJob?.cancel()
                    issuanceJob = null
                    // The user can continue again after unlocking.
                    _uiState.value = CredentialOfferTxCodeUiState.Initial
                }
            }
        }
    }

    fun onTextFieldValueChange(textFieldValue: TextFieldValue) {
        if (uiState.value == CredentialOfferTxCodeUiState.Loading) return

        val filtered = when (txCode.inputMode) {
            TxCodeInputMode.NUMERIC -> textFieldValue.text.filter(Char::isDigit)
            TxCodeInputMode.TEXT -> textFieldValue.text
        }
        val maxLength = txCode.requiredLength
        val currentText = _textFieldValue.value.text
        if (maxLength != null && filtered.length > maxLength && currentText.length >= maxLength) return
        val allowedText = maxLength?.let(filtered::take) ?: filtered

        val isTextChanged = allowedText != currentText
        _textFieldValue.value = if (allowedText == textFieldValue.text) {
            textFieldValue
        } else {
            TextFieldValue(text = allowedText, selection = TextRange(allowedText.length))
        }

        if (uiState.value == CredentialOfferTxCodeUiState.InvalidCode && isTextChanged) {
            _uiState.value = CredentialOfferTxCodeUiState.Initial
        }
    }

    fun onContinue() {
        val code = textFieldValue.value.text
        if (uiState.value == CredentialOfferTxCodeUiState.Loading || !isComplete(code)) return

        issuanceJob = viewModelScope.launch {
            _uiState.value = CredentialOfferTxCodeUiState.Loading
            setTopBarState(topBarState)

            val issuanceResult = getOrPrepareIssuance()
                .andThen { preparedIssuance -> executeCredentialIssuance(preparedIssuance, txCode = code) }
            // A canceled issuance must never navigate, the lock screen may be on top
            currentCoroutineContext().ensureActive()
            issuanceResult
                .onOk(::navigateToResult)
                .onErr(::handleIssuanceError)
        }
    }

    fun onBack() {
        if (uiState.value == CredentialOfferTxCodeUiState.Loading) return
        navManager.navigateBackToHomeScreen(popUntil = Destination.CredentialOfferTxCodeScreen::class)
    }

    private suspend fun getOrPrepareIssuance(): Result<PreparedIssuance, FetchCredentialError> =
        getPreparedIssuance()?.let { Ok(it) }
            ?: prepareCredentialIssuance(credentialOffer).onOk {
                currentCoroutineContext().ensureActive()
                setPreparedIssuance(it)
            }

    private fun handleIssuanceError(error: FetchCredentialError) {
        if (error is CredentialError.InvalidTxCode) {
            _uiState.value = CredentialOfferTxCodeUiState.InvalidCode
            setTopBarState(topBarState)
        } else {
            navigateToError(error)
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
        invitationError.log(ViewmodelPrefixes.CREDENTIAL_OFFER_TX_CODE)
        navManager.replaceCurrentWith(invitationError.toErrorDestination(uri = null, state = null))
    }

    private fun isComplete(code: String) = txCode.requiredLength?.let { code.length == it } ?: code.isNotEmpty()
}
