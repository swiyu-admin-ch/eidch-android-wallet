package ch.admin.foitt.wallet.feature.qr.presentation.qrscan

import android.content.Context
import androidx.camera.view.PreviewView
import androidx.lifecycle.viewModelScope
import ch.admin.foitt.errorhandling.domain.model.ViewmodelPrefixes
import ch.admin.foitt.errorhandling.domain.model.util.log
import ch.admin.foitt.wallet.BuildConfig
import ch.admin.foitt.wallet.feature.qr.domain.model.qrscan.FlashLightState
import ch.admin.foitt.wallet.feature.qr.infra.qrscan.QrScanner
import ch.admin.foitt.wallet.platform.appSetupState.domain.usecase.GetFirstCredentialWasAdded
import ch.admin.foitt.wallet.platform.environmentSetup.domain.repository.EnvironmentSetupRepository
import ch.admin.foitt.wallet.platform.invitation.domain.model.InvitationError
import ch.admin.foitt.wallet.platform.invitation.domain.model.ProcessInvitationError
import ch.admin.foitt.wallet.platform.invitation.domain.model.toErrorDestination
import ch.admin.foitt.wallet.platform.invitation.domain.usecase.HandleInvitationProcessingSuccess
import ch.admin.foitt.wallet.platform.invitation.domain.usecase.ProcessInvitation
import ch.admin.foitt.wallet.platform.navigation.NavigationManager
import ch.admin.foitt.wallet.platform.permission.domain.model.CameraState
import ch.admin.foitt.wallet.platform.permission.presentation.bluetooth.BluetoothPermissionViewModel
import ch.admin.foitt.wallet.platform.proximity.domain.usecase.GetProximityRepositoryForScope
import ch.admin.foitt.wallet.platform.scaffold.domain.model.TopBarState
import ch.admin.foitt.wallet.platform.scaffold.domain.usecase.SetTopBarState
import ch.admin.foitt.wallet.platform.scaffold.extension.hasCameraPermission
import ch.admin.foitt.wallet.platform.userInteraction.domain.usecase.UserInteraction
import com.github.michaelbull.result.onErr
import com.github.michaelbull.result.onOk
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.net.URI
import javax.inject.Inject
import kotlin.time.Duration.Companion.milliseconds

@HiltViewModel
class QrScannerViewModel @Inject constructor(
    @param:ApplicationContext private val appContext: Context,
    private val processInvitation: ProcessInvitation,
    private val handleInvitationProcessingSuccess: HandleInvitationProcessingSuccess,
    private val qrScanner: QrScanner,
    private val navManager: NavigationManager,
    private val getFirstCredentialWasAdded: GetFirstCredentialWasAdded,
    private val userInteraction: UserInteraction,
    getProximityRepositoryForScope: GetProximityRepositoryForScope,
    environmentSetupRepository: EnvironmentSetupRepository,
    setTopBarState: SetTopBarState,
) : BluetoothPermissionViewModel(setTopBarState) {

    private val proximityRepository = getProximityRepositoryForScope()

    val isProximityEngagementEnabled = environmentSetupRepository.isProximityEngagementEnabled

    private val cameraStateMutable = MutableStateFlow(
        CameraState(isPermissionGranted = hasCameraPermission(appContext))
    )

    private val isBluetoothPermissionRequiredMutable = MutableStateFlow(false)
    val isBluetoothPermissionRequired = isBluetoothPermissionRequiredMutable.asStateFlow()

    val isCameraRunning = combine(cameraStateMutable, isBluetoothPermissionRequiredMutable) { cameraState, isBloothPermissionRequired ->
        cameraState.isPermissionGranted && isBloothPermissionRequired.not()
    }.toStateFlow(false)

    private var pendingProximityInvitationUri: String? = null

    override val topBarState
        get() = when {
            isCameraRunning.value -> TopBarState.None
            else -> TopBarState.Details(onUp = ::onUp, titleId = null)
        }

    val flashLightState = qrScanner.flashLightState

    private val _infoState = MutableStateFlow<QrInfoState>(QrInfoState.Empty)
    val infoState = _infoState.asStateFlow()

    private val _hapticEvent = MutableSharedFlow<QrScannerEvent>()
    val hapticEvent = _hapticEvent.asSharedFlow()

    private var job: Job? = null

    val scanIsRunning = qrScanner.isRunning

    fun initProximity() {
        proximityRepository.reset()
    }

    fun reset() {
        job?.cancel()
        pendingProximityInvitationUri = null
        isBluetoothPermissionRequiredMutable.value = false
        proximityRepository.reset()
        viewModelScope.launch {
            if (flashLightState.value == FlashLightState.ON) {
                qrScanner.toggleFlashLight()
            }
            qrScanner.unRegisterScanner()
        }
    }

    fun onInitScan(previewView: PreviewView) {
        qrScanner.registerScanner(previewView).onErr { error ->
            error.log(ViewmodelPrefixes.QR_SCANNER)
            _infoState.update { QrInfoState.UnexpectedError(errorCode = error.errorOccurrence.errorCode.value) }
        }
    }

    private fun onQrScanSuccess(barcodesContent: List<String>) {
        userInteraction()
        if (job?.isActive == true) {
            return
        }

        val invitationUri = barcodesContent.firstOrNull() ?: ""

        if (isProximityEngagementEnabled && isProximityScheme(invitationUri) && !bluetoothState.value.isReady()) {
            qrScanner.pauseScanner()
            pendingProximityInvitationUri = invitationUri
            isBluetoothPermissionRequiredMutable.value = true
            return
        }

        viewModelScope.launch {
            _hapticEvent.emit(QrScannerEvent.ScanSuccess)
        }

        qrScanner.pauseScanner()
        _infoState.update { QrInfoState.Loading }
        job = viewModelScope.launch {
            processInvitation(invitationUri = invitationUri)
                .onOk { invitation ->
                    job?.ensureActive()
                    handleInvitationProcessingSuccess(invitation).navigate()
                }
                .onErr { invitationError ->
                    job?.ensureActive()
                    invitationError.log(ViewmodelPrefixes.QR_SCANNER)
                    handleProcessingFailure(invitationError)
                }
        }.apply {
            invokeOnCompletion {
                this@QrScannerViewModel.job = null
                if (infoState.value is QrInfoState.Loading) {
                    _infoState.update { QrInfoState.Empty }
                }
            }
        }
    }

    private fun isProximityScheme(uri: String): Boolean {
        return try {
            URI(uri).scheme == BuildConfig.SCHEME_PRESENTATION_REQUEST_PROXIMITY
        } catch (_: Exception) {
            false
        }
    }

    private suspend fun handleProcessingFailure(failureResult: ProcessInvitationError) {
        _infoState.update { failureResult.toQrInfoState() }

        if (proximityRepository.isPresentationStarted) {
            handleProximityError(failureResult)
        } else {
            handleQrError(failureResult)
        }

        delay(DELAY_SCANNING_IN_MS.milliseconds)
        if (infoState.value !is QrInfoState.Loading) {
            qrScanner.resumeScanner()
        }
    }

    private fun handleProximityError(failureResult: ProcessInvitationError) = when (failureResult) {
        is InvitationError.NoCompatibleCredential,
        is InvitationError.EmptyWallet -> navigateToInvitationFailureError(failureResult = failureResult, responseUri = null, state = null)

        else -> proximityRepository.decline()
    }

    private fun handleQrError(failureResult: ProcessInvitationError) = when (failureResult) {
        is InvitationError.InvalidPresentation -> navigateToInvitationFailureError(
            failureResult = failureResult,
            responseUri = failureResult.responseUri,
            state = failureResult.state
        )

        is InvitationError.InvalidTransactionData -> navigateToInvitationFailureError(
            failureResult = failureResult,
            responseUri = failureResult.responseUri,
            state = failureResult.state
        )

        is InvitationError.InvalidClientPresentation -> navigateToInvitationFailureError(
            failureResult = failureResult,
            responseUri = failureResult.responseUri,
            state = failureResult.state
        )

        is InvitationError.EmptyWallet -> navigateToInvitationFailureError(
            failureResult = failureResult,
            responseUri = failureResult.responseUri,
            state = failureResult.state
        )
        is InvitationError.NoCompatibleCredential -> navigateToInvitationFailureError(
            failureResult = failureResult,
            responseUri = failureResult.responseUri,
            state = failureResult.state
        )

        is InvitationError.CredentialRequestDenied,
        is InvitationError.InsufficientScope,
        is InvitationError.InvalidClient,
        is InvitationError.InvalidCredentialRequest,
        is InvitationError.InvalidEncryptionParameters,
        is InvitationError.InvalidNonce,
        is InvitationError.InvalidProof,
        is InvitationError.InvalidRequest,
        is InvitationError.InvalidRequestBearerToken,
        is InvitationError.InvalidToken,
        is InvitationError.UnauthorizedClient,
        is InvitationError.UnauthorizedGrantType,
        is InvitationError.UnknownCredentialIdentifier,
        is InvitationError.UnknownCredentialConfiguration -> navigateToInvitationFailureError(
            failureResult = failureResult,
            responseUri = null,
            state = null
        )

        is InvitationError.UnverifiedIssuer,
        is InvitationError.UnauthorizedIssuance -> navigateToInvitationFailureError(
            failureResult = failureResult,
            responseUri = null,
            state = null
        )

        is InvitationError.UnverifiedVerifier -> navigateToInvitationFailureError(
            failureResult = failureResult,
            responseUri = failureResult.responseUri,
            state = failureResult.state
        )

        is InvitationError.UnknownRegistry -> navigateToInvitationFailureError(
            failureResult = failureResult,
            responseUri = failureResult.responseUri,
            state = failureResult.state
        )

        else -> {}
    }

    private fun navigateToInvitationFailureError(failureResult: ProcessInvitationError, responseUri: String?, state: String?) {
        val destination = failureResult.toErrorDestination(uri = responseUri, state = state)
        navManager.replaceCurrentWith(destination)
    }

    private fun initAnalyser() {
        qrScanner.initAnalyser(onBarcodesScanned = ::onQrScanSuccess)
    }

    fun onFlashLight() {
        viewModelScope.launch {
            qrScanner.toggleFlashLight()
        }
    }

    fun onUp() = navManager.popBackStack()

    fun onCloseToast() {
        _infoState.update { QrInfoState.Empty }
        job?.cancel()
        qrScanner.resumeScanner()
    }

    private suspend fun initQrInfoHint() {
        if (getFirstCredentialWasAdded().not()) {
            _infoState.value = QrInfoState.Hint
        }
    }

    @Suppress("CyclomaticComplexMethod")
    private fun ProcessInvitationError.toQrInfoState(): QrInfoState {
        val errorCode = errorOccurrence.errorCode.value
        return when (this) {
            is InvitationError.InvalidInput -> QrInfoState.InvalidQr(errorCode)
            is InvitationError.MetadataMisconfiguration,
            is InvitationError.InvalidCredentialOffer -> QrInfoState.InvalidCredentialOffer(errorCode)
            is InvitationError.CredentialOfferExpired -> QrInfoState.ExpiredCredentialOffer(errorCode)
            is InvitationError.NetworkError -> QrInfoState.NetworkError(errorCode)

            // unexpected error when fetching presentation request
            is InvitationError.InvalidPresentationRequest -> QrInfoState.InvalidPresentation(errorCode)

            // real presentation request errors
            is InvitationError.NoCompatibleCredential,
            is InvitationError.EmptyWallet -> QrInfoState.Empty // -> go to grey error screen
            is InvitationError.InvalidClientPresentation,
            is InvitationError.InvalidTransactionData -> QrInfoState.Empty // -> go to spec error screen
            is InvitationError.InvalidPresentation -> QrInfoState.InvalidPresentation(errorCode) // -> Show invalid presentation toast

            is InvitationError.General -> QrInfoState.UnexpectedError(errorCode)
            is InvitationError.UnknownIssuer -> QrInfoState.UnknownIssuer(errorCode)
            is InvitationError.UnknownVerifier -> QrInfoState.UnknownVerifier(errorCode)
            is InvitationError.UnsupportedKeyStorageSecurityLevel -> QrInfoState.UnsupportedKeyStorageSecurityLevel(errorCode)
            is InvitationError.IncompatibleDeviceKeyStorage -> QrInfoState.IncompatibleDeviceKeyStorage(errorCode)

            is InvitationError.CredentialRequestDenied,
            is InvitationError.InsufficientScope,
            is InvitationError.InvalidClient,
            is InvitationError.InvalidCredentialRequest,
            is InvitationError.InvalidEncryptionParameters,
            is InvitationError.InvalidNonce,
            is InvitationError.InvalidProof,
            is InvitationError.InvalidRequest,
            is InvitationError.InvalidRequestBearerToken,
            is InvitationError.InvalidToken,
            is InvitationError.UnauthorizedClient,
            is InvitationError.UnauthorizedGrantType,
            is InvitationError.UnknownCredentialConfiguration,
            is InvitationError.UnknownCredentialIdentifier -> QrInfoState.Empty

            is InvitationError.UnverifiedIssuer,
            is InvitationError.UnverifiedVerifier,
            is InvitationError.UnauthorizedIssuance,
            is InvitationError.UnknownRegistry -> QrInfoState.Empty // -> go to generic error screen
        }
    }

    fun onCameraStateChange() {
        cameraStateMutable.value = CameraState(isPermissionGranted = hasCameraPermission(appContext))
    }

    init {
        updateBluetoothState(appContext)
        viewModelScope.launch {
            isCameraRunning.collect { isReady ->
                if (isReady) {
                    initAnalyser()
                }
            }
        }
        viewModelScope.launch {
            initQrInfoHint()
        }
        viewModelScope.launch {
            bluetoothState.collect { state ->
                if (state.isReady() && isBluetoothPermissionRequired.value && pendingProximityInvitationUri != null) {
                    val uri = pendingProximityInvitationUri!!
                    pendingProximityInvitationUri = null
                    isBluetoothPermissionRequiredMutable.value = false
                    retryProximityInvitation(uri)
                }
            }
        }
    }

    private fun retryProximityInvitation(invitationUri: String) {
        if (job?.isActive == true) {
            return
        }
        viewModelScope.launch {
            _hapticEvent.emit(QrScannerEvent.ScanSuccess)
        }
        _infoState.update { QrInfoState.Loading }
        job = viewModelScope.launch {
            processInvitation(invitationUri = invitationUri)
                .onOk { invitation ->
                    job?.ensureActive()
                    handleInvitationProcessingSuccess(invitation).navigate()
                }
                .onErr { invitationError ->
                    job?.ensureActive()
                    invitationError.log(ViewmodelPrefixes.QR_SCANNER)
                    handleProcessingFailure(invitationError)
                }
        }.apply {
            invokeOnCompletion {
                this@QrScannerViewModel.job = null
                if (infoState.value is QrInfoState.Loading) {
                    _infoState.update { QrInfoState.Empty }
                }
            }
        }
    }

    override fun onCleared() {
        qrScanner.unRegisterScanner()
        super.onCleared()
    }

    companion object {
        private const val DELAY_SCANNING_IN_MS = 1500L
    }
}
