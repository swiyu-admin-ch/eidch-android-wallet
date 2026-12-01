@file:Suppress("TooManyFunctions")

package ch.admin.foitt.wallet.platform.eIdApplicationProcess.domain.model

import ch.admin.foitt.openid4vc.domain.model.GetKeyPairError
import ch.admin.foitt.openid4vc.domain.model.KeyPairError
import ch.admin.foitt.openid4vc.domain.model.credentialoffer.CreateDPoPProofJwtError
import ch.admin.foitt.openid4vc.domain.model.credentialoffer.CredentialOfferError
import ch.admin.foitt.openid4vc.domain.model.jwe.DecryptJWEError
import ch.admin.foitt.openid4vc.domain.model.jwe.JWEError
import ch.admin.foitt.wallet.platform.appAttestation.domain.model.AttestationError
import ch.admin.foitt.wallet.platform.appAttestation.domain.model.GenerateProofOfPossessionError
import ch.admin.foitt.wallet.platform.appAttestation.domain.model.RequestClientAttestationError
import ch.admin.foitt.wallet.platform.eIdApplicationProcess.domain.model.EIdRequestError.InsufficientKeyStorageResistance
import ch.admin.foitt.wallet.platform.eIdApplicationProcess.domain.model.EIdRequestError.InvalidClientAttestation
import ch.admin.foitt.wallet.platform.eIdApplicationProcess.domain.model.EIdRequestError.InvalidDeferredCredentialOffer
import ch.admin.foitt.wallet.platform.eIdApplicationProcess.domain.model.EIdRequestError.InvalidKeyAttestation
import ch.admin.foitt.wallet.platform.eIdApplicationProcess.domain.model.EIdRequestError.NetworkError
import ch.admin.foitt.wallet.platform.eIdApplicationProcess.domain.model.EIdRequestError.NoEMRTD
import ch.admin.foitt.wallet.platform.eIdApplicationProcess.domain.model.EIdRequestError.RequestInWrongState
import ch.admin.foitt.wallet.platform.eIdApplicationProcess.domain.model.EIdRequestError.Unexpected
import ch.admin.foitt.wallet.platform.invitation.domain.model.InvitationError
import ch.admin.foitt.wallet.platform.invitation.domain.model.ProcessInvitationError
import ch.admin.foitt.wallet.platform.utils.JsonError
import ch.admin.foitt.wallet.platform.utils.JsonParsingError
import com.github.michaelbull.result.coroutines.runSuspendCatching
import com.github.michaelbull.result.getOrElse
import io.ktor.client.call.body
import io.ktor.client.plugins.ClientRequestException
import io.ktor.http.HttpStatusCode
import timber.log.Timber
import java.io.IOException

interface EIdRequestError {
    data object NetworkError :
        SIdRepositoryError,
        ValidateAttestationsError,
        ApplyRequestError,
        StateRequestError,
        GuardianVerificationError,
        StartOnlineSessionError,
        PairWalletError,
        PairCurrentWalletError,
        StartAutoVerificationError,
        AvRepositoryError,
        AvUploadFilesError,
        AvSubmitCaseError,
        WalletPairingStateError,
        SetEIdPeerPushIdError,
        AbortSIdProcessError,
        VerifyWalletPairingError,
        SIdAPIError

    data object InvalidClientAttestation :
        ValidateAttestationsError,
        ApplyRequestError,
        GuardianVerificationError,
        StateRequestError,
        PairWalletError,
        PairCurrentWalletError,
        StartAutoVerificationError,
        StartOnlineSessionError,
        WalletPairingStateError,
        SIdAPIError

    data object InvalidKeyAttestation : ValidateAttestationsError, SIdAPIError
    data object InsufficientKeyStorageResistance : ValidateAttestationsError, SIdAPIError
    data class DeclinedProcessData(val cause: String?) :
        AvRepositoryError,
        AvUploadFilesError,
        AvSubmitCaseError
    data class FileNotFound(val fileName: String) : AvUploadFilesError

    data object InvalidDeferredCredentialOffer : PairCurrentWalletError

    data object RequestInWrongState : SIdAPIError, PairWalletError, PairCurrentWalletError

    data object NoEMRTD : ApplyRequestError, SIdAPIError

    data object UnauthorizedPairing : VerifyWalletPairingError, StartAutoVerificationError

    data class Unexpected(val cause: Throwable?) :
        EIdRequestCaseRepositoryError,
        EIdRequestStateRepositoryError,
        EIdRequestCaseWithStateRepositoryError,
        SIdRepositoryError,
        ApplyRequestError,
        StateRequestError,
        GuardianVerificationError,
        ValidateAttestationsError,
        EIdRequestFileRepositoryError,
        StartOnlineSessionError,
        PairWalletError,
        PairCurrentWalletError,
        StartAutoVerificationError,
        AvRepositoryError,
        AvUploadFilesError,
        AvSubmitCaseError,
        WalletPairingStateError,
        SetEIdPeerPushIdError,
        AbortSIdProcessError,
        VerifyWalletPairingError,
        SIdAPIError,
        CreateAutoVerificationDPoPError
}

sealed interface EIdRequestCaseRepositoryError
sealed interface EIdRequestStateRepositoryError
sealed interface EIdRequestCaseWithStateRepositoryError
sealed interface ApplyRequestError
sealed interface StateRequestError
sealed interface GuardianVerificationError
sealed interface SIdRepositoryError
sealed interface ValidateAttestationsError
sealed interface EIdRequestFileRepositoryError
sealed interface StartOnlineSessionError
sealed interface PairWalletError
sealed interface PairCurrentWalletError
sealed interface StartAutoVerificationError
sealed interface AvRepositoryError
sealed interface AvUploadFilesError
sealed interface AvSubmitCaseError
sealed interface WalletPairingStateError
sealed interface SetEIdPeerPushIdError
sealed interface SIdAPIError
sealed interface CreateAutoVerificationDPoPError
sealed interface AbortSIdProcessError
sealed interface VerifyWalletPairingError : StartAutoVerificationError

internal fun SIdRepositoryError.toAbortSIdProcessError(): AbortSIdProcessError = when (this) {
    is NetworkError -> this
    is Unexpected -> this
}

internal fun RequestClientAttestationError.toAbortSIdProcessError(): AbortSIdProcessError = when (this) {
    is AttestationError.NetworkError,
    is AttestationError.SocketTimeoutError -> NetworkError
    is AttestationError.General -> Unexpected(errorOccurrence.throwable)
    is AttestationError.ValidationError -> Unexpected(Exception(errorOccurrence.details))
}

internal fun GenerateProofOfPossessionError.toAbortSIdProcessError(): AbortSIdProcessError = when (this) {
    is AttestationError.General -> Unexpected(errorOccurrence.throwable)
}

internal fun EIdRequestCaseRepositoryError.toVerifyWalletPairingError(): VerifyWalletPairingError = when (this) {
    is Unexpected -> this
}

internal fun SIdRepositoryError.toStartOnlineSessionError(): StartOnlineSessionError = when (this) {
    is Unexpected -> this
    is NetworkError -> this
}

internal fun RequestClientAttestationError.toStartOnlineSessionError(): StartOnlineSessionError = when (this) {
    is AttestationError.NetworkError -> NetworkError
    is AttestationError.ValidationError -> InvalidClientAttestation
    is AttestationError.SocketTimeoutError -> Unexpected(null)
    is AttestationError.General -> Unexpected(errorOccurrence.throwable)
}

internal fun SIdRepositoryError.toApplyRequestError(): ApplyRequestError = when (this) {
    is Unexpected -> this
    is NetworkError -> this
}

internal fun SIdRepositoryError.toStartAutoVerificationError(): StartAutoVerificationError = when (this) {
    is Unexpected -> this
    is NetworkError -> this
}

internal fun RequestClientAttestationError.toStartAutoVerificationError(): StartAutoVerificationError = when (this) {
    is AttestationError.NetworkError -> NetworkError
    is AttestationError.ValidationError -> InvalidClientAttestation
    is AttestationError.SocketTimeoutError -> Unexpected(null)
    is AttestationError.General -> Unexpected(errorOccurrence.throwable)
}

internal fun SIdRepositoryError.toPairWalletError(): PairWalletError = when (this) {
    is Unexpected -> this
    is NetworkError -> this
}

internal fun SIdRepositoryError.toWalletPairingStateError(): WalletPairingStateError = when (this) {
    is Unexpected -> this
    is NetworkError -> this
}

internal fun SIdRepositoryError.toSetEIdPeerPushIdError(): SetEIdPeerPushIdError = when (this) {
    NetworkError -> NetworkError
    is Unexpected -> Unexpected(cause)
}

internal fun RequestClientAttestationError.toSetEIdPeerPushIdError(): SetEIdPeerPushIdError = when (this) {
    is AttestationError.NetworkError -> NetworkError
    is AttestationError.ValidationError -> Unexpected(null)
    is AttestationError.SocketTimeoutError -> Unexpected(null)
    is AttestationError.General -> Unexpected(errorOccurrence.throwable)
}

internal fun GenerateProofOfPossessionError.toSetEIdPeerPushIdError(): SetEIdPeerPushIdError = when (this) {
    is AttestationError.General -> Unexpected(errorOccurrence.throwable)
}

internal fun JsonParsingError.toSetEIdPeerPushIdError(): SetEIdPeerPushIdError = when (this) {
    is JsonError.General -> Unexpected(errorOccurrence.throwable)
}

internal fun RequestClientAttestationError.toPairWalletError(): PairWalletError = when (this) {
    is AttestationError.NetworkError -> NetworkError
    is AttestationError.ValidationError -> InvalidClientAttestation
    is AttestationError.SocketTimeoutError -> Unexpected(null)
    is AttestationError.General -> Unexpected(errorOccurrence.throwable)
}

internal fun RequestClientAttestationError.toWalletPairingStateError(): WalletPairingStateError = when (this) {
    is AttestationError.NetworkError -> NetworkError
    is AttestationError.ValidationError -> InvalidClientAttestation
    is AttestationError.SocketTimeoutError -> Unexpected(null)
    is AttestationError.General -> Unexpected(errorOccurrence.throwable)
}

internal fun EIdRequestCaseRepositoryError.toPairCurrentWalletError(): PairCurrentWalletError = when (this) {
    is Unexpected -> this
}

internal fun PairWalletError.toPairCurrentWalletError(): PairCurrentWalletError = when (this) {
    is InvalidClientAttestation -> this
    is NetworkError -> this
    is RequestInWrongState -> this
    is Unexpected -> this
}

internal fun ProcessInvitationError.toPairCurrentWalletError(): PairCurrentWalletError = when (this) {
    is InvitationError.NetworkError -> NetworkError
    is InvitationError.CredentialOfferExpired,
    is InvitationError.EmptyWallet,
    is InvitationError.IncompatibleDeviceKeyStorage,
    is InvitationError.InvalidCredentialOffer,
    is InvitationError.InvalidInput,
    is InvitationError.InvalidPresentation,
    is InvitationError.InvalidClientPresentation,
    is InvitationError.InvalidTransactionData,
    is InvitationError.InvalidPresentationRequest,
    is InvitationError.NoCompatibleCredential,
    is InvitationError.General,
    is InvitationError.UnknownIssuer,
    is InvitationError.UnknownVerifier,
    is InvitationError.MetadataMisconfiguration,
    is InvitationError.CredentialRequestDenied,
    is InvitationError.InsufficientScope,
    is InvitationError.InvalidCredentialOffer,
    is InvitationError.InvalidCredentialRequest,
    is InvitationError.InvalidEncryptionParameters,
    is InvitationError.InvalidClient,
    is InvitationError.InvalidNonce,
    is InvitationError.InvalidProof,
    is InvitationError.InvalidRequest,
    is InvitationError.InvalidToken,
    is InvitationError.InvalidRequestBearerToken,
    is InvitationError.UnauthorizedClient,
    is InvitationError.UnauthorizedGrantType,
    is InvitationError.UnknownCredentialConfiguration,
    is InvitationError.UnknownCredentialIdentifier,
    is InvitationError.UnsupportedKeyStorageSecurityLevel -> InvalidDeferredCredentialOffer
    is InvitationError.UnverifiedIssuer,
    is InvitationError.UnverifiedVerifier,
    is InvitationError.UnauthorizedIssuance,
    is InvitationError.UnknownRegistry -> InvalidDeferredCredentialOffer
}

internal fun AvRepositoryError.toAvUploadFilesError(): AvUploadFilesError = when (this) {
    is Unexpected -> this
    is EIdRequestError.DeclinedProcessData -> this
    is NetworkError -> this
}

internal fun AvRepositoryError.toAvSubmitCaseError(): AvSubmitCaseError = when (this) {
    is Unexpected -> this
    is EIdRequestError.DeclinedProcessData -> this
    is NetworkError -> this
}

internal fun EIdRequestCaseRepositoryError.toAvSubmitCaseError(): AvSubmitCaseError = when (this) {
    is Unexpected -> this
}

internal fun EIdRequestFileRepositoryError.toAvSubmitCaseError(): AvSubmitCaseError = when (this) {
    is Unexpected -> this
}

internal fun JsonParsingError.toAvSubmitCaseError(): AvSubmitCaseError = when (this) {
    is JsonError.General -> Unexpected(errorOccurrence.throwable)
}

internal fun RequestClientAttestationError.toApplyRequestError(): ApplyRequestError = when (this) {
    is AttestationError.NetworkError -> NetworkError
    is AttestationError.ValidationError -> InvalidClientAttestation
    is AttestationError.SocketTimeoutError -> Unexpected(null)
    is AttestationError.General -> Unexpected(errorOccurrence.throwable)
}

internal fun GenerateProofOfPossessionError.toApplyRequestError(): ApplyRequestError = when (this) {
    is AttestationError.General -> Unexpected(errorOccurrence.throwable)
}

internal fun GenerateProofOfPossessionError.toStartOnlineSessionError(): StartOnlineSessionError = when (this) {
    is AttestationError.General -> Unexpected(errorOccurrence.throwable)
}

internal fun GenerateProofOfPossessionError.toPairWalletError(): PairWalletError = when (this) {
    is AttestationError.General -> Unexpected(errorOccurrence.throwable)
}

internal fun GenerateProofOfPossessionError.toStartAutoVerificationError(): StartAutoVerificationError = when (this) {
    is AttestationError.General -> Unexpected(errorOccurrence.throwable)
}

internal fun RequestClientAttestationError.toStateRequestError(): StateRequestError = when (this) {
    is AttestationError.NetworkError -> NetworkError
    is AttestationError.ValidationError -> InvalidClientAttestation
    is AttestationError.SocketTimeoutError -> Unexpected(null)
    is AttestationError.General -> Unexpected(errorOccurrence.throwable)
}

internal fun SIdRepositoryError.toStateRequestError(): StateRequestError = when (this) {
    is Unexpected -> this
    is NetworkError -> this
}

internal fun RequestClientAttestationError.toGuardianVerificationError(): GuardianVerificationError = when (this) {
    is AttestationError.NetworkError -> NetworkError
    is AttestationError.ValidationError -> InvalidClientAttestation
    is AttestationError.SocketTimeoutError -> Unexpected(null)
    is AttestationError.General -> Unexpected(errorOccurrence.throwable)
}

internal fun SIdRepositoryError.toGuardianVerificationError(): GuardianVerificationError = when (this) {
    is Unexpected -> this
    is NetworkError -> this
}

internal fun EIdRequestStateRepositoryError.toUpdateEIdRequestStateError() = when (this) {
    is Unexpected -> this
}

internal fun JsonParsingError.toApplyRequestError(): ApplyRequestError = when (this) {
    is JsonError.General -> Unexpected(errorOccurrence.throwable)
}

internal fun Throwable.toEIdRequestCaseRepositoryError(message: String): EIdRequestCaseRepositoryError {
    Timber.e(t = this, message = message)
    return Unexpected(this)
}

internal fun Throwable.toEIdRequestStateRepositoryError(message: String): EIdRequestStateRepositoryError {
    Timber.e(t = this, message = message)
    return Unexpected(this)
}

internal fun Throwable.toEIdRequestCaseWithStateRepositoryError(message: String): EIdRequestCaseWithStateRepositoryError {
    Timber.e(t = this, message = message)
    return Unexpected(this)
}

internal fun Throwable.toEIdRequestFileError(message: String): EIdRequestFileRepositoryError {
    Timber.e(t = this, message = message)
    return Unexpected(this)
}

internal fun Throwable.toSIdRepositoryError(message: String): SIdRepositoryError {
    Timber.e(t = this, message = message)
    return when (this) {
        is IOException -> NetworkError
        else -> Unexpected(this)
    }
}

internal fun Throwable.toAvRepositoryError(message: String): AvRepositoryError {
    Timber.e(t = this, message = message)
    return when (this) {
        is IOException -> NetworkError
        else -> Unexpected(this)
    }
}

internal suspend fun Throwable.toSIdClientError(message: String): SIdAPIError {
    Timber.e(t = this, message = message)
    return when (this) {
        is ClientRequestException -> this.toSIdClientError()
        is IOException -> NetworkError
        else -> Unexpected(this)
    }
}

@Suppress("CyclomaticComplexMethod")
private suspend fun ClientRequestException.toSIdClientError(): SIdAPIError {
    val statusCode = this.response.status.value
    val errors = runSuspendCatching { this.response.body<SIdErrorResponse>() }
        .getOrElse {
            return Unexpected(this)
        }

    return when (statusCode) {
        HttpStatusCode.UnprocessableEntity.value -> {
            when {
                errors.contains(SIdError.NO_EMRTD) -> NoEMRTD
                errors.contains(SIdError.INSUFFICIENT_KEY_STORAGE_RESISTANCE) -> InsufficientKeyStorageResistance
                errors.contains(SIdError.INVALID_KEY_ATTESTATION) -> InvalidKeyAttestation
                errors.contains(SIdError.INVALID_CLIENT_ATTESTATION) -> InvalidClientAttestation
                else -> Unexpected(this)
            }
        }
        HttpStatusCode.BadRequest.value -> {
            when {
                errors.contains(SIdError.REQUEST_IN_WRONG_STATE) -> RequestInWrongState
                else -> Unexpected(this)
            }
        }
        HttpStatusCode.Unauthorized.value -> {
            when {
                errors.contains(SIdError.INVALID_KEY_ATTESTATION) -> InvalidKeyAttestation
                errors.contains(SIdError.INVALID_CLIENT_ATTESTATION) -> InvalidClientAttestation
                else -> Unexpected(this)
            }
        }
        else -> Unexpected(this)
    }
}

suspend fun Throwable.toValidateAttestationsError(message: String): ValidateAttestationsError = when (
    val apiError = this.toSIdClientError(message)
) {
    is InsufficientKeyStorageResistance,
    is InvalidClientAttestation,
    is InvalidKeyAttestation,
    is Unexpected,
    is NetworkError -> apiError
    is RequestInWrongState -> Unexpected(IllegalStateException("Request in wrong state"))
    is NoEMRTD -> Unexpected(IllegalStateException("No eMRTD"))
}

suspend fun Throwable.toApplyRequestError(): ApplyRequestError = when (
    val apiError = this.toSIdClientError("fetchSIdCase error")
) {
    is InsufficientKeyStorageResistance -> Unexpected(IllegalStateException("Insufficient key storage resistance"))
    is InvalidKeyAttestation -> Unexpected(IllegalStateException("Invalid key attestation"))
    is RequestInWrongState -> Unexpected(IllegalStateException("Request in wrong state"))
    is InvalidClientAttestation,
    is NoEMRTD,
    is NetworkError,
    is Unexpected -> apiError
}

suspend fun Throwable.toPairWalletError(): PairWalletError = when (
    val apiError = this.toSIdClientError("pairWallet error")
) {
    is InsufficientKeyStorageResistance -> Unexpected(IllegalStateException("Insufficient key storage resistance"))
    is InvalidKeyAttestation -> Unexpected(IllegalStateException("Invalid key attestation"))
    is NoEMRTD -> Unexpected(IllegalStateException("No eMRTD"))
    is InvalidClientAttestation,
    is RequestInWrongState,
    is NetworkError,
    is Unexpected -> apiError
}

internal fun CreateAutoVerificationDPoPError.toAvRepositoryError(): AvRepositoryError = when (this) {
    is Unexpected -> this
}

internal fun CreateAutoVerificationDPoPError.toAvSubmitCaseError(): AvSubmitCaseError = when (this) {
    is Unexpected -> this
}

internal fun GetKeyPairError.toPairWalletError(): PairWalletError = when (this) {
    is KeyPairError.NotFound -> {
        val throwable = IllegalStateException("pairWallet: client attestation key pair not found")
        Timber.e(t = throwable)
        Unexpected(throwable)
    }
    is KeyPairError.General -> Unexpected(cause = errorOccurrence.throwable)
}

internal fun EIdRequestCaseRepositoryError.toPairWalletError(): PairWalletError = when (this) {
    is Unexpected -> this
}

internal fun JsonParsingError.toPairWalletError(): PairWalletError = when (this) {
    is JsonError.General -> Unexpected(errorOccurrence.throwable)
}

internal fun DecryptJWEError.toPairWalletError(): PairWalletError = when (this) {
    is JWEError.PayloadSizeExceeded -> {
        val throwable = IllegalStateException("pairWallet: decrypted payload exceeds the size limit")
        Timber.e(t = throwable)
        Unexpected(throwable)
    }
    is JWEError.UnsupportedHeader -> {
        val throwable = IllegalStateException("pairWallet: unsupported JWE header: ${errorOccurrence.details}")
        Timber.e(t = throwable)
        Unexpected(throwable)
    }
    is JWEError.General -> Unexpected(cause = errorOccurrence.throwable)
}

internal fun GetKeyPairError.toCreateAutoVerificationDPoPError(): CreateAutoVerificationDPoPError = when (this) {
    is KeyPairError.NotFound -> {
        val throwable = IllegalStateException("DPoP: get key pair failed with not found")
        Timber.e(t = throwable)
        Unexpected(throwable)
    }
    is KeyPairError.General -> Unexpected(cause = errorOccurrence.throwable)
}

internal fun CreateDPoPProofJwtError.toCreateAutoVerificationDPoPError(): CreateAutoVerificationDPoPError = when (this) {
    is CredentialOfferError.General -> Unexpected(errorOccurrence.throwable)
    is CredentialOfferError.UnsupportedCryptographicSuite -> {
        val throwable = Exception("DPoP: unsupported cryptographic suite")
        Timber.e(t = throwable)
        Unexpected(throwable)
    }
}

private fun SIdErrorResponse.contains(errorCode: String) = errors.any { error -> error.code == errorCode }
