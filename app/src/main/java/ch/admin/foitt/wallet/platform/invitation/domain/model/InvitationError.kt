@file:Suppress("TooManyFunctions")

package ch.admin.foitt.wallet.platform.invitation.domain.model

import ch.admin.foitt.errorhandling.domain.model.AppError
import ch.admin.foitt.errorhandling.domain.model.ErrorCodes
import ch.admin.foitt.errorhandling.domain.model.ErrorOccurrence
import ch.admin.foitt.errorhandling.domain.model.LogLevel
import ch.admin.foitt.errorhandling.domain.model.mapTo
import ch.admin.foitt.openid4vc.domain.model.presentationRequest.FetchPresentationRequestError
import ch.admin.foitt.openid4vc.domain.model.presentationRequest.PresentationRequestError
import ch.admin.foitt.wallet.platform.credential.domain.model.CredentialError
import ch.admin.foitt.wallet.platform.credential.domain.model.FetchCredentialError
import ch.admin.foitt.wallet.platform.credentialPresentation.domain.model.CredentialPresentationError
import ch.admin.foitt.wallet.platform.credentialPresentation.domain.model.ProcessPresentationRequestError
import ch.admin.foitt.wallet.platform.credentialPresentation.domain.model.ValidatePresentationRequestError
import ch.admin.foitt.wallet.platform.genericScreens.domain.model.GenericErrorScreenState
import ch.admin.foitt.wallet.platform.invitation.domain.model.InvitationError.CredentialOfferDeserializationFailed
import ch.admin.foitt.wallet.platform.invitation.domain.model.InvitationError.CredentialOfferExpired
import ch.admin.foitt.wallet.platform.invitation.domain.model.InvitationError.CredentialRequestDenied
import ch.admin.foitt.wallet.platform.invitation.domain.model.InvitationError.EmptyWallet
import ch.admin.foitt.wallet.platform.invitation.domain.model.InvitationError.General
import ch.admin.foitt.wallet.platform.invitation.domain.model.InvitationError.IncompatibleDeviceKeyStorage
import ch.admin.foitt.wallet.platform.invitation.domain.model.InvitationError.InsufficientScope
import ch.admin.foitt.wallet.platform.invitation.domain.model.InvitationError.InvalidClient
import ch.admin.foitt.wallet.platform.invitation.domain.model.InvitationError.InvalidClientPresentation
import ch.admin.foitt.wallet.platform.invitation.domain.model.InvitationError.InvalidCredentialOffer
import ch.admin.foitt.wallet.platform.invitation.domain.model.InvitationError.InvalidCredentialRequest
import ch.admin.foitt.wallet.platform.invitation.domain.model.InvitationError.InvalidEncryptionParameters
import ch.admin.foitt.wallet.platform.invitation.domain.model.InvitationError.InvalidInput
import ch.admin.foitt.wallet.platform.invitation.domain.model.InvitationError.InvalidNonce
import ch.admin.foitt.wallet.platform.invitation.domain.model.InvitationError.InvalidPresentation
import ch.admin.foitt.wallet.platform.invitation.domain.model.InvitationError.InvalidPresentationRequest
import ch.admin.foitt.wallet.platform.invitation.domain.model.InvitationError.InvalidProof
import ch.admin.foitt.wallet.platform.invitation.domain.model.InvitationError.InvalidRequest
import ch.admin.foitt.wallet.platform.invitation.domain.model.InvitationError.InvalidRequestBearerToken
import ch.admin.foitt.wallet.platform.invitation.domain.model.InvitationError.InvalidToken
import ch.admin.foitt.wallet.platform.invitation.domain.model.InvitationError.InvalidTransactionData
import ch.admin.foitt.wallet.platform.invitation.domain.model.InvitationError.InvalidUri
import ch.admin.foitt.wallet.platform.invitation.domain.model.InvitationError.MetadataMisconfiguration
import ch.admin.foitt.wallet.platform.invitation.domain.model.InvitationError.NetworkError
import ch.admin.foitt.wallet.platform.invitation.domain.model.InvitationError.NoCompatibleCredential
import ch.admin.foitt.wallet.platform.invitation.domain.model.InvitationError.NoCredentialsFound
import ch.admin.foitt.wallet.platform.invitation.domain.model.InvitationError.UnauthorizedClient
import ch.admin.foitt.wallet.platform.invitation.domain.model.InvitationError.UnauthorizedGrantType
import ch.admin.foitt.wallet.platform.invitation.domain.model.InvitationError.UnknownCredentialConfiguration
import ch.admin.foitt.wallet.platform.invitation.domain.model.InvitationError.UnknownCredentialIdentifier
import ch.admin.foitt.wallet.platform.invitation.domain.model.InvitationError.UnknownIssuer
import ch.admin.foitt.wallet.platform.invitation.domain.model.InvitationError.UnknownSchema
import ch.admin.foitt.wallet.platform.invitation.domain.model.InvitationError.UnknownVerifier
import ch.admin.foitt.wallet.platform.invitation.domain.model.InvitationError.UnsupportedGrantType
import ch.admin.foitt.wallet.platform.invitation.domain.model.InvitationError.UnsupportedKeyStorageSecurityLevel
import ch.admin.foitt.wallet.platform.navigation.domain.model.Destination
import ch.admin.foitt.wallet.platform.navigation.domain.model.Destination.GenericErrorScreen
import ch.admin.foitt.wallet.platform.navigation.domain.model.Destination.InvitationFailureScreen
import ch.admin.foitt.wallet.platform.utils.JsonError
import ch.admin.foitt.wallet.platform.utils.JsonParsingError
import java.net.URI

interface InvitationError : AppError {
    data class UnknownSchema(override val errorOccurrence: ErrorOccurrence) : ValidateInvitationError
    data class InvalidUri(override val errorOccurrence: ErrorOccurrence) : GetPresentationRequestError, ValidateInvitationError
    data class InvalidCredentialOffer(override val errorOccurrence: ErrorOccurrence) : ProcessInvitationError
    data class NoCredentialsFound(override val errorOccurrence: ErrorOccurrence) : GetCredentialOfferError, ValidateInvitationError
    data class UnsupportedGrantType(override val errorOccurrence: ErrorOccurrence) :
        GetCredentialOfferError, ValidateInvitationError

    data class CredentialOfferDeserializationFailed(override val errorOccurrence: ErrorOccurrence) :
        GetCredentialOfferError, ValidateInvitationError

    data class NetworkError(override val errorOccurrence: ErrorOccurrence) :
        ProcessInvitationError, GetPresentationRequestError, ValidateInvitationError

    data class EmptyWallet(
        val responseUri: String?,
        val state: String?,
        override val errorOccurrence: ErrorOccurrence,
    ) : ProcessInvitationError

    data class NoCompatibleCredential(
        val responseUri: String?,
        val state: String?,
        override val errorOccurrence: ErrorOccurrence,
    ) : ProcessInvitationError

    data class InvalidInput(override val errorOccurrence: ErrorOccurrence) : ProcessInvitationError
    data class InvalidPresentationRequest(override val errorOccurrence: ErrorOccurrence) :
        GetPresentationRequestError, ValidateInvitationError, ProcessInvitationError

    data class InvalidPresentation(
        val responseUri: String?,
        val state: String?,
        override val errorOccurrence: ErrorOccurrence,
    ) : ProcessInvitationError, GetPresentationRequestError, ValidateInvitationError

    data class InvalidClientPresentation(
        val responseUri: String?,
        val state: String?,
        override val errorOccurrence: ErrorOccurrence,
    ) : ProcessInvitationError,
        GetPresentationRequestError,
        ValidateInvitationError

    data class InvalidTransactionData(
        val responseUri: String?,
        val state: String?,
        override val errorOccurrence: ErrorOccurrence,
    ) : ProcessInvitationError,
        GetPresentationRequestError,
        ValidateInvitationError

    data class UnverifiedIssuer(override val errorOccurrence: ErrorOccurrence) :
        ProcessInvitationError,
        ValidateInvitationError

    data class UnverifiedVerifier(
        val responseUri: String?,
        val state: String?,
        override val errorOccurrence: ErrorOccurrence,
    ) : ProcessInvitationError,
        GetPresentationRequestError,
        ValidateInvitationError

    data class UnauthorizedIssuance(override val errorOccurrence: ErrorOccurrence) :
        ProcessInvitationError,
        ValidateInvitationError

    data class UnknownRegistry(
        val responseUri: String?,
        val state: String?,
        override val errorOccurrence: ErrorOccurrence,
    ) : ProcessInvitationError,
        ValidateInvitationError,
        GetPresentationRequestError

    data class CredentialOfferExpired(override val errorOccurrence: ErrorOccurrence) : ProcessInvitationError
    data class UnknownIssuer(override val errorOccurrence: ErrorOccurrence) : ProcessInvitationError
    data class UnknownVerifier(override val errorOccurrence: ErrorOccurrence) :
        ProcessInvitationError, GetPresentationRequestError, ValidateInvitationError

    data class UnsupportedKeyStorageSecurityLevel(override val errorOccurrence: ErrorOccurrence) : ProcessInvitationError
    data class IncompatibleDeviceKeyStorage(override val errorOccurrence: ErrorOccurrence) : ProcessInvitationError
    data class MetadataMisconfiguration(override val errorOccurrence: ErrorOccurrence) : ProcessInvitationError

    data class CredentialRequestDenied(override val errorOccurrence: ErrorOccurrence) : ProcessInvitationError
    data class InsufficientScope(override val errorOccurrence: ErrorOccurrence) : ProcessInvitationError
    data class InvalidClient(override val errorOccurrence: ErrorOccurrence) : ProcessInvitationError
    data class InvalidCredentialRequest(override val errorOccurrence: ErrorOccurrence) : ProcessInvitationError
    data class InvalidEncryptionParameters(override val errorOccurrence: ErrorOccurrence) : ProcessInvitationError
    data class InvalidNonce(override val errorOccurrence: ErrorOccurrence) : ProcessInvitationError
    data class InvalidProof(override val errorOccurrence: ErrorOccurrence) : ProcessInvitationError
    data class InvalidRequest(override val errorOccurrence: ErrorOccurrence) : ProcessInvitationError
    data class InvalidRequestBearerToken(override val errorOccurrence: ErrorOccurrence) : ProcessInvitationError
    data class InvalidToken(override val errorOccurrence: ErrorOccurrence) : ProcessInvitationError
    data class UnauthorizedClient(override val errorOccurrence: ErrorOccurrence) : ProcessInvitationError
    data class UnauthorizedGrantType(override val errorOccurrence: ErrorOccurrence) : ProcessInvitationError
    data class UnknownCredentialConfiguration(override val errorOccurrence: ErrorOccurrence) : ProcessInvitationError
    data class UnknownCredentialIdentifier(override val errorOccurrence: ErrorOccurrence) : ProcessInvitationError

    data class General(override val errorOccurrence: ErrorOccurrence) :
        ProcessInvitationError,
        GetPresentationRequestError,
        GetProximityPresentationRequestError,
        ValidateInvitationError

    companion object {
        fun createUnknownSchemaError(scheme: String?) = UnknownSchema(
            ErrorOccurrence(
                errorCode = ErrorCodes.Invitation.unknownSchemaError(),
                logLevel = LogLevel.DEBUG,
                details = "Unknown schema of uri: $scheme",
            )
        )

        fun createInvalidUriError(throwable: Throwable?, uri: String) = InvalidUri(
            ErrorOccurrence(
                errorCode = ErrorCodes.Invitation.invalidUriError(),
                logLevel = LogLevel.DEBUG,
                throwable = throwable,
                details = "Invalid uri: $uri",
            )
        )

        fun createMissingClientIdError(uri: String) = InvalidUri(
            ErrorOccurrence(
                errorCode = ErrorCodes.Invitation.missingClientIdError(),
                logLevel = LogLevel.DEBUG,
                details = "Invalid uri: $uri",
            )
        )

        fun createInvalidPresentationSchemeError(uri: String) = InvalidUri(
            ErrorOccurrence(
                errorCode = ErrorCodes.Invitation.invalidPresentationSchemeError(),
                logLevel = LogLevel.DEBUG,
                details = "Invalid uri: $uri",
            )
        )

        fun createNoCredentialsFoundError() = NoCredentialsFound(
            ErrorOccurrence(
                errorCode = ErrorCodes.Invitation.noCredentialsFoundError(),
                logLevel = LogLevel.DYNATRACE,
            )
        )

        fun createUnsupportedGrantTypeError() = UnsupportedGrantType(
            ErrorOccurrence(
                errorCode = ErrorCodes.Invitation.unsupportedGrantTypeError(),
                logLevel = LogLevel.DYNATRACE,
            )
        )

        fun createCredentialOfferDeserializationFailedError(
            throwable: Throwable?,
        ) = CredentialOfferDeserializationFailed(
            ErrorOccurrence(
                errorCode = ErrorCodes.Invitation.deserializationError(),
                logLevel = LogLevel.DYNATRACE,
                throwable = throwable,
            )
        )

        fun createGeneralError() = General(
            ErrorOccurrence(
                errorCode = ErrorCodes.Invitation.generalError(),
                logLevel = LogLevel.DYNATRACE,
            )
        )
    }
}

sealed interface ProcessInvitationError : InvitationError
sealed interface GetCredentialOfferError : InvitationError
sealed interface GetPresentationRequestError : InvitationError
sealed interface GetProximityPresentationRequestError : InvitationError
sealed interface ValidateInvitationError : InvitationError

//region Error to Error mappings
internal fun FetchPresentationRequestError.toGetPresentationRequestError(): GetPresentationRequestError = when (this) {
    is PresentationRequestError.NetworkError -> mapTo(InvitationError::NetworkError)
    is PresentationRequestError.General -> mapTo(InvitationError::InvalidPresentationRequest)
}

internal fun GetPresentationRequestError.toValidateInvitationError(): ValidateInvitationError = when (this) {
    is InvalidUri -> mapTo(::InvalidUri)
    is NetworkError -> mapTo(::NetworkError)
    is InvalidPresentationRequest -> mapTo(::InvalidPresentationRequest)
    is General -> mapTo(::General)
    is InvalidPresentation -> mapTo(responseUri = responseUri, state = state, factory = ::InvalidPresentation)
    is InvalidClientPresentation -> mapTo(responseUri = responseUri, state = state, factory = ::InvalidClientPresentation)
    is UnknownVerifier -> mapTo(::UnknownVerifier)
    is InvalidTransactionData -> mapTo(responseUri = responseUri, state = state, factory = ::InvalidTransactionData)
    is InvitationError.UnverifiedVerifier -> mapTo(responseUri = responseUri, state = state, factory = InvitationError::UnverifiedVerifier)
    is InvitationError.UnknownRegistry -> mapTo(responseUri = responseUri, state = state, factory = InvitationError::UnknownRegistry)
}

internal fun GetProximityPresentationRequestError.toValidateInvitationError(): ValidateInvitationError = when (this) {
    is General -> mapTo(::General)
}

internal fun GetCredentialOfferError.toValidateInvitationError(): ValidateInvitationError = when (this) {
    is CredentialOfferDeserializationFailed -> mapTo(::CredentialOfferDeserializationFailed)
    is NoCredentialsFound -> mapTo(::NoCredentialsFound)
    is UnsupportedGrantType -> mapTo(::UnsupportedGrantType)
}

@Suppress("CyclomaticComplexMethod")
internal fun FetchCredentialError.toProcessInvitationError(): ProcessInvitationError = when (this) {
    is CredentialError.InvalidGrant -> mapTo(InvitationError::CredentialOfferExpired)
    is CredentialError.InvalidTxCode,
    is CredentialError.IntegrityCheckFailed,
    is CredentialError.UnsupportedGrantType,
    is CredentialError.InvalidCredentialOffer,
    is CredentialError.UnsupportedCredentialFormat,
    is CredentialError.UnsupportedCredentialIdentifier,
    is CredentialError.UnsupportedProofType,
    is CredentialError.UnsupportedCryptographicSuite,
    is CredentialError.CredentialParsingError,
    is CredentialError.InvalidJsonScheme,
    is CredentialError.InvalidSignedMetadata,
    is CredentialError.InvalidIssuerCredentialInfo,
    is CredentialError.UnsupportedImageFormat,
    is CredentialError.InvalidGenerateMetadataClaims -> mapTo(InvitationError::InvalidCredentialOffer)

    is CredentialError.NetworkError -> mapTo(InvitationError::NetworkError)
    is CredentialError.DatabaseError,
    is CredentialError.General -> mapTo(InvitationError::General)

    is CredentialError.UnknownIssuer -> mapTo(InvitationError::UnknownIssuer)
    is CredentialError.UnsupportedKeyStorageSecurityLevel -> mapTo(InvitationError::UnsupportedKeyStorageSecurityLevel)
    is CredentialError.IncompatibleDeviceKeyStorage -> mapTo(InvitationError::IncompatibleDeviceKeyStorage)
    is CredentialError.MetadataMisconfiguration -> mapTo(InvitationError::MetadataMisconfiguration)
    is CredentialError.CredentialRequestDenied -> mapTo(InvitationError::CredentialRequestDenied)
    is CredentialError.InsufficientScope -> mapTo(InvitationError::InsufficientScope)
    is CredentialError.InvalidClient -> mapTo(InvitationError::InvalidClient)
    is CredentialError.InvalidCredentialRequest -> mapTo(InvitationError::InvalidCredentialRequest)
    is CredentialError.InvalidEncryptionParameters -> mapTo(InvitationError::InvalidEncryptionParameters)
    is CredentialError.InvalidNonce -> mapTo(InvitationError::InvalidNonce)
    is CredentialError.InvalidProof -> mapTo(InvitationError::InvalidProof)
    is CredentialError.InvalidRequest -> mapTo(InvitationError::InvalidRequest)
    is CredentialError.InvalidRequestBearerToken -> mapTo(InvitationError::InvalidRequestBearerToken)
    is CredentialError.InvalidToken -> mapTo(InvitationError::InvalidToken)
    is CredentialError.UnauthorizedClient -> mapTo(InvitationError::UnauthorizedClient)
    is CredentialError.UnauthorizedGrantType -> mapTo(InvitationError::UnauthorizedGrantType)
    is CredentialError.UnknownCredentialConfiguration -> mapTo(InvitationError::UnknownCredentialConfiguration)
    is CredentialError.UnknownCredentialIdentifier -> mapTo(InvitationError::UnknownCredentialIdentifier)

    is CredentialError.UnverifiedIssuer -> mapTo(InvitationError::UnverifiedIssuer)
    is CredentialError.UnauthorizedIssuance -> mapTo(InvitationError::UnauthorizedIssuance)
    // no responseUri/state in issuance
    is CredentialError.UnknownRegistry -> mapTo(responseUri = null, state = null, factory = InvitationError::UnknownRegistry)
}

@Suppress("CyclomaticComplexMethod")
internal fun ValidateInvitationError.toProcessInvitationError(): ProcessInvitationError = when (this) {
    is InvalidUri,
    is UnknownSchema -> mapTo(InvitationError::InvalidInput)

    is InvalidPresentationRequest -> mapTo(::InvalidPresentationRequest)
    is NetworkError -> mapTo(::NetworkError)
    is UnsupportedGrantType,
    is CredentialOfferDeserializationFailed,
    is NoCredentialsFound -> mapTo(InvitationError::InvalidCredentialOffer)

    is General -> mapTo(::General)
    is InvalidPresentation -> mapTo(responseUri = responseUri, state = state, factory = ::InvalidPresentation)
    is InvalidClientPresentation -> mapTo(responseUri = responseUri, state = state, factory = ::InvalidClientPresentation)
    is UnknownVerifier -> mapTo(::UnknownVerifier)
    is InvalidTransactionData -> mapTo(responseUri = responseUri, state = state, factory = ::InvalidTransactionData)

    is InvitationError.UnverifiedIssuer -> mapTo(InvitationError::UnverifiedIssuer)
    is InvitationError.UnverifiedVerifier -> mapTo(responseUri = responseUri, state = state, factory = InvitationError::UnverifiedVerifier)
    is InvitationError.UnauthorizedIssuance -> mapTo(InvitationError::UnauthorizedIssuance)
    is InvitationError.UnknownRegistry -> mapTo(responseUri = responseUri, state = state, factory = InvitationError::UnknownRegistry)
}

internal fun Throwable.toGetCredentialOfferError(): GetCredentialOfferError =
    InvitationError.createCredentialOfferDeserializationFailedError(throwable = this)

internal fun JsonParsingError.toGetCredentialOfferError(): GetCredentialOfferError = when (this) {
    is JsonError.General -> mapTo(InvitationError::CredentialOfferDeserializationFailed)
}

internal fun ProcessPresentationRequestError.toProcessInvitationError(): ProcessInvitationError = when (this) {
    is CredentialPresentationError.EmptyWallet -> mapTo(responseUri = responseUri, state = state, factory = ::EmptyWallet)
    is CredentialPresentationError.NoCompatibleCredential -> mapTo(
        responseUri = responseUri,
        state = state,
        factory = ::NoCompatibleCredential,
    )
    is CredentialPresentationError.InvalidRequest -> mapTo(responseUri = responseUri, state = state, factory = ::InvalidPresentation)
    is CredentialPresentationError.General -> mapTo(InvitationError::General)
    is CredentialPresentationError.UnknownVerifier -> mapTo(InvitationError::UnknownVerifier)
    is CredentialPresentationError.NetworkError -> mapTo(InvitationError::NetworkError)
    is CredentialPresentationError.InvalidClient -> mapTo(responseUri = responseUri, state = state, factory = ::InvalidClientPresentation)
    is CredentialPresentationError.InvalidTransactionData -> mapTo(
        responseUri = responseUri,
        state = state,
        factory = ::InvalidTransactionData,
    )
}

@Suppress("CyclomaticComplexMethod")
internal fun ProcessInvitationError.toErrorDestination(uri: String?, state: String?): Destination = when (this) {
    is NetworkError -> InvitationFailureScreen(
        invitationError = InvitationErrorScreenState.NETWORK_ERROR,
        responseUri = uri,
        state = state,
        errorCode = errorOccurrence.errorCode.value
    )
    is InvalidCredentialOffer,
    is InvalidInput,
    is MetadataMisconfiguration,
    is CredentialOfferExpired -> InvitationFailureScreen(
        invitationError = InvitationErrorScreenState.INVALID_CREDENTIAL,
        responseUri = uri,
        state = state,
        errorCode = errorOccurrence.errorCode.value
    )

    is UnknownVerifier,
    is General -> InvitationFailureScreen(
        invitationError = InvitationErrorScreenState.UNEXPECTED,
        responseUri = uri,
        state = state,
        errorCode = errorOccurrence.errorCode.value
    )

    is UnknownIssuer -> InvitationFailureScreen(
        invitationError = InvitationErrorScreenState.UNKNOWN_ISSUER,
        responseUri = uri,
        state = state,
        errorCode = errorOccurrence.errorCode.value
    )

    is UnsupportedKeyStorageSecurityLevel -> InvitationFailureScreen(
        invitationError = InvitationErrorScreenState.UNSUPPORTED_KEY_STORAGE,
        responseUri = uri,
        state = state,
        errorCode = errorOccurrence.errorCode.value
    )

    is IncompatibleDeviceKeyStorage -> InvitationFailureScreen(
        invitationError = InvitationErrorScreenState.UNSUPPORTED_KEY_STORAGE_CAPABILITIES,
        responseUri = uri,
        state = state,
        errorCode = errorOccurrence.errorCode.value
    )

    is InvalidPresentationRequest -> InvitationFailureScreen(
        invitationError = InvitationErrorScreenState.INVALID_PRESENTATION,
        responseUri = uri,
        state = state,
        errorCode = errorOccurrence.errorCode.value
    )

    is EmptyWallet -> InvitationFailureScreen(
        invitationError = InvitationErrorScreenState.EMPTY_WALLET,
        responseUri = this.responseUri,
        state = this.state,
        errorCode = errorOccurrence.errorCode.value
    )

    is NoCompatibleCredential -> InvitationFailureScreen(
        invitationError = InvitationErrorScreenState.NO_COMPATIBLE_CREDENTIAL,
        responseUri = this.responseUri,
        state = this.state,
        errorCode = errorOccurrence.errorCode.value
    )

    is CredentialRequestDenied -> GenericErrorScreen(
        GenericErrorScreenState.Offer.credentialRequestDenied(errorCode = errorOccurrence.errorCode.value)
    )
    is InsufficientScope -> GenericErrorScreen(
        error = GenericErrorScreenState.Offer.insufficientScope(errorCode = errorOccurrence.errorCode.value)
    )
    is InvalidClient -> GenericErrorScreen(
        error = GenericErrorScreenState.Offer.invalidClient(errorCode = errorOccurrence.errorCode.value)
    )
    is InvalidCredentialRequest -> GenericErrorScreen(
        error = GenericErrorScreenState.Offer.invalidCredentialRequest(errorCode = errorOccurrence.errorCode.value)
    )
    is InvalidEncryptionParameters -> GenericErrorScreen(
        error = GenericErrorScreenState.Offer.invalidEncryptionParameters(errorCode = errorOccurrence.errorCode.value)
    )

    is InvalidNonce -> GenericErrorScreen(
        error = GenericErrorScreenState.Offer.invalidNonce(errorCode = errorOccurrence.errorCode.value)
    )
    is InvalidProof -> GenericErrorScreen(
        error = GenericErrorScreenState.Offer.invalidProof(errorCode = errorOccurrence.errorCode.value)
    )
    is InvalidRequest -> GenericErrorScreen(
        error = GenericErrorScreenState.Offer.invalidRequest(errorCode = errorOccurrence.errorCode.value)
    )
    is InvalidRequestBearerToken -> GenericErrorScreen(
        error = GenericErrorScreenState.Offer.invalidRequestBearerToken(errorCode = errorOccurrence.errorCode.value)
    )
    is InvalidToken -> GenericErrorScreen(
        error = GenericErrorScreenState.Offer.invalidToken(errorCode = errorOccurrence.errorCode.value)
    )
    is UnauthorizedClient -> GenericErrorScreen(
        error = GenericErrorScreenState.Offer.unauthorizedClient(errorCode = errorOccurrence.errorCode.value)
    )
    is UnauthorizedGrantType -> GenericErrorScreen(
        error = GenericErrorScreenState.Offer.unauthorizedGrantType(errorCode = errorOccurrence.errorCode.value)
    )
    is UnknownCredentialConfiguration -> GenericErrorScreen(
        error = GenericErrorScreenState.Offer.unknownCredentialConfiguration(errorCode = errorOccurrence.errorCode.value)
    )
    is UnknownCredentialIdentifier -> GenericErrorScreen(
        error = GenericErrorScreenState.Offer.unknownCredentialIdentifier(errorCode = errorOccurrence.errorCode.value)
    )

    is InvalidPresentation -> GenericErrorScreen(
        // no need to decline again
        error = GenericErrorScreenState.Presentation.invalidRequest(errorCode = errorOccurrence.errorCode.value)
    )
    is InvalidClientPresentation -> GenericErrorScreen(
        error = GenericErrorScreenState.Presentation.invalidClient(
            responseUri = responseUri,
            state = this.state,
            errorCode = errorOccurrence.errorCode.value,
        )
    )
    is InvalidTransactionData -> GenericErrorScreen(
        error = GenericErrorScreenState.Presentation.invalidTransactionData(
            responseUri = responseUri,
            state = this.state,
            errorCode = errorOccurrence.errorCode.value,
        )
    )

    is InvitationError.UnverifiedIssuer -> GenericErrorScreen(
        error = GenericErrorScreenState.Offer.unverifiedIssuer(errorCode = errorOccurrence.errorCode.value)
    )
    is InvitationError.UnauthorizedIssuance -> GenericErrorScreen(
        error = GenericErrorScreenState.Offer.unauthorizedIssuance(errorCode = errorOccurrence.errorCode.value)
    )
    is InvitationError.UnverifiedVerifier -> GenericErrorScreen(
        error = GenericErrorScreenState.Presentation.unverifiedVerifier(
            responseUri = responseUri,
            state = this.state,
            errorCode = errorOccurrence.errorCode.value,
        )
    )

    is InvitationError.UnknownRegistry -> GenericErrorScreen(
        error = GenericErrorScreenState.General.unknownRegistry(
            responseUri = responseUri,
            state = this.state,
            errorCode = errorOccurrence.errorCode.value,
        )
    )
}

internal fun Throwable.toGetPresentationRequestError(uri: URI): GetPresentationRequestError =
    // do not log this to dynatrace
    InvitationError.createInvalidUriError(throwable = this, uri = uri.toString())

internal fun ValidatePresentationRequestError.toGetPresentationRequestError(): GetPresentationRequestError = when (this) {
    is CredentialPresentationError.InvalidRequest -> mapTo(responseUri = responseUri, state = state, factory = ::InvalidPresentation)
    is CredentialPresentationError.InvalidClient -> mapTo(responseUri = responseUri, state = state, factory = ::InvalidClientPresentation)
    is CredentialPresentationError.InvalidTransactionData -> mapTo(
        responseUri = responseUri,
        state = state,
        factory = ::InvalidTransactionData,
    )
    is CredentialPresentationError.UnknownVerifier -> mapTo(InvitationError::UnknownVerifier)
    is CredentialPresentationError.UnverifiedVerifier -> mapTo(
        responseUri = responseUri,
        state = state,
        factory = InvitationError::UnverifiedVerifier,
    )
    is CredentialPresentationError.UnknownRegistry -> mapTo(
        responseUri = responseUri,
        state = state,
        factory = InvitationError::UnknownRegistry,
    )
    is CredentialPresentationError.NetworkError -> mapTo(InvitationError::NetworkError)
    is CredentialPresentationError.MissingResponseUri,
    is CredentialPresentationError.General -> mapTo(InvitationError::General)
}
//endregion
