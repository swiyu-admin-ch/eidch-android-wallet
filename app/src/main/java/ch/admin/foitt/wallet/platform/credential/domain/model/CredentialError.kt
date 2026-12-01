@file:Suppress("TooManyFunctions")

package ch.admin.foitt.wallet.platform.credential.domain.model

import ch.admin.foitt.errorhandling.domain.model.AppError
import ch.admin.foitt.errorhandling.domain.model.ErrorCodes
import ch.admin.foitt.errorhandling.domain.model.ErrorOccurrence
import ch.admin.foitt.errorhandling.domain.model.LogLevel
import ch.admin.foitt.errorhandling.domain.model.mapTo
import ch.admin.foitt.openid4vc.domain.model.credentialoffer.CreateCredentialRequestError
import ch.admin.foitt.openid4vc.domain.model.credentialoffer.CreateDPoPProofJwtError
import ch.admin.foitt.openid4vc.domain.model.credentialoffer.CredentialOfferError
import ch.admin.foitt.openid4vc.domain.model.credentialoffer.FetchAccessTokenError
import ch.admin.foitt.openid4vc.domain.model.credentialoffer.FetchCredentialByConfigError
import ch.admin.foitt.openid4vc.domain.model.credentialoffer.FetchDeferredCredentialError
import ch.admin.foitt.openid4vc.domain.model.credentialoffer.FetchIssuerConfigurationError
import ch.admin.foitt.openid4vc.domain.model.credentialoffer.FetchIssuerCredentialInfoError
import ch.admin.foitt.openid4vc.domain.model.credentialoffer.FetchNonceError
import ch.admin.foitt.openid4vc.domain.model.credentialoffer.GetSignedMetadataDidError
import ch.admin.foitt.openid4vc.domain.model.credentialoffer.GetVerifiableCredentialParamsError
import ch.admin.foitt.openid4vc.domain.model.credentialoffer.ParseCredentialIssuerMetadataError
import ch.admin.foitt.openid4vc.domain.model.vcSdJwt.VcSdJwtError
import ch.admin.foitt.openid4vc.domain.model.vcSdJwt.VerifyVcSdJwtSignatureError
import ch.admin.foitt.wallet.platform.credential.domain.model.CredentialError.General
import ch.admin.foitt.wallet.platform.credential.domain.model.CredentialError.IncompatibleDeviceKeyStorage
import ch.admin.foitt.wallet.platform.credential.domain.model.CredentialError.IntegrityCheckFailed
import ch.admin.foitt.wallet.platform.credential.domain.model.CredentialError.InvalidCredentialOffer
import ch.admin.foitt.wallet.platform.credential.domain.model.CredentialError.InvalidGenerateMetadataClaims
import ch.admin.foitt.wallet.platform.credential.domain.model.CredentialError.InvalidGrant
import ch.admin.foitt.wallet.platform.credential.domain.model.CredentialError.InvalidJsonScheme
import ch.admin.foitt.wallet.platform.credential.domain.model.CredentialError.InvalidSignedMetadata
import ch.admin.foitt.wallet.platform.credential.domain.model.CredentialError.MetadataMisconfiguration
import ch.admin.foitt.wallet.platform.credential.domain.model.CredentialError.NetworkError
import ch.admin.foitt.wallet.platform.credential.domain.model.CredentialError.UnknownIssuer
import ch.admin.foitt.wallet.platform.credential.domain.model.CredentialError.UnsupportedCredentialFormat
import ch.admin.foitt.wallet.platform.credential.domain.model.CredentialError.UnsupportedCryptographicSuite
import ch.admin.foitt.wallet.platform.credential.domain.model.CredentialError.UnsupportedGrantType
import ch.admin.foitt.wallet.platform.credential.domain.model.CredentialError.UnsupportedImageFormat
import ch.admin.foitt.wallet.platform.credential.domain.model.CredentialError.UnsupportedKeyStorageSecurityLevel
import ch.admin.foitt.wallet.platform.credential.domain.model.CredentialError.UnsupportedProofType
import ch.admin.foitt.wallet.platform.credentialPresentation.domain.model.CredentialPresentationError
import ch.admin.foitt.wallet.platform.credentialPresentation.domain.model.GetCompatibleCredentialsError
import ch.admin.foitt.wallet.platform.credentialRefresh.domain.model.CredentialRefreshDataError
import ch.admin.foitt.wallet.platform.credentialRefresh.domain.model.GetBindingKeyPairError
import ch.admin.foitt.wallet.platform.holderBinding.domain.model.GenerateDPoPKeyPairError
import ch.admin.foitt.wallet.platform.holderBinding.domain.model.GenerateProofKeyPairError
import ch.admin.foitt.wallet.platform.holderBinding.domain.model.HolderBindingError
import ch.admin.foitt.wallet.platform.imageValidation.domain.model.ImageValidationError
import ch.admin.foitt.wallet.platform.imageValidation.domain.model.ValidateImageError
import ch.admin.foitt.wallet.platform.oca.domain.model.FetchVcMetadataByFormatError
import ch.admin.foitt.wallet.platform.oca.domain.model.GenerateOcaDisplaysError
import ch.admin.foitt.wallet.platform.oca.domain.model.OcaError
import ch.admin.foitt.wallet.platform.payloadEncryption.domain.model.GetPayloadEncryptionTypeError
import ch.admin.foitt.wallet.platform.payloadEncryption.domain.model.PayloadEncryptionError
import ch.admin.foitt.wallet.platform.ssi.domain.model.BundleItemRepositoryError
import ch.admin.foitt.wallet.platform.ssi.domain.model.CredentialOfferRepositoryError
import ch.admin.foitt.wallet.platform.ssi.domain.model.CredentialRepositoryError
import ch.admin.foitt.wallet.platform.ssi.domain.model.CredentialWithKeyBindingRepositoryError
import ch.admin.foitt.wallet.platform.ssi.domain.model.DeferredCredentialRepositoryError
import ch.admin.foitt.wallet.platform.ssi.domain.model.DeleteBundleItemError
import ch.admin.foitt.wallet.platform.ssi.domain.model.RawCredentialDataRepositoryError
import ch.admin.foitt.wallet.platform.ssi.domain.model.SsiError
import ch.admin.foitt.wallet.platform.trustRegistry.domain.model.ProcessProtectedIssuanceAuthorizationTrustStatementError
import ch.admin.foitt.wallet.platform.trustRegistry.domain.model.TrustRegistryError
import ch.admin.foitt.wallet.platform.trustRegistry.domain.model.ValidateIdentityTrustStatementError
import ch.admin.foitt.openid4vc.domain.model.credentialoffer.CredentialOfferError as OpenIdCredentialOfferError

sealed interface CredentialError : AppError {
    data class InvalidGrant(override val errorOccurrence: ErrorOccurrence) : FetchCredentialError
    data class InvalidTxCode(override val errorOccurrence: ErrorOccurrence) : FetchCredentialError
    data class UnsupportedGrantType(override val errorOccurrence: ErrorOccurrence) : FetchCredentialError
    data class UnsupportedCredentialIdentifier(override val errorOccurrence: ErrorOccurrence) :
        FetchCredentialError,
        GetCredentialConfigError
    data class UnsupportedProofType(override val errorOccurrence: ErrorOccurrence) : FetchCredentialError
    data class UnsupportedCryptographicSuite(override val errorOccurrence: ErrorOccurrence) :
        FetchCredentialError,
        UpdateDeferredCredentialError,
        FetchAndUpdateDeferredCredentialError

    data class InvalidCredentialOffer(override val errorOccurrence: ErrorOccurrence) :
        FetchCredentialError,
        UpdateDeferredCredentialError,
        SaveCredentialFromDeferredError,
        FetchAndUpdateDeferredCredentialError

    data class UnsupportedCredentialFormat(override val errorOccurrence: ErrorOccurrence) :
        FetchCredentialError,
        SaveCredentialFromDeferredError

    data class CredentialParsingError(override val errorOccurrence: ErrorOccurrence) : FetchCredentialError
    data class IntegrityCheckFailed(override val errorOccurrence: ErrorOccurrence) :
        FetchCredentialError,
        SaveCredentialFromDeferredError

    data class InvalidGenerateMetadataClaims(override val errorOccurrence: ErrorOccurrence) :
        FetchCredentialError,
        GenerateCredentialDisplaysError,
        GenerateMetadataDisplaysError,
        SaveCredentialFromDeferredError,
        UpdateDeferredCredentialError,
        FetchAndUpdateDeferredCredentialError

    data class InvalidJsonScheme(override val errorOccurrence: ErrorOccurrence) :
        FetchCredentialError,
        SaveCredentialFromDeferredError

    data class UnsupportedImageFormat(override val errorOccurrence: ErrorOccurrence) :
        GenerateMetadataDisplaysError,
        GenerateCredentialDisplaysError,
        FetchCredentialError,
        UpdateDeferredCredentialError,
        SaveCredentialFromDeferredError,
        FetchAndUpdateDeferredCredentialError

    data class MetadataMisconfiguration(override val errorOccurrence: ErrorOccurrence) : FetchCredentialError
    data class InvalidSignedMetadata(override val errorOccurrence: ErrorOccurrence) :
        FetchCredentialError,
        FetchExistingIssuerCredentialInfoError,
        UpdateDeferredCredentialError,
        FetchAndUpdateDeferredCredentialError

    data class DatabaseError(override val errorOccurrence: ErrorOccurrence) : FetchCredentialError

    data class UnknownIssuer(override val errorOccurrence: ErrorOccurrence) :
        FetchCredentialError,
        SaveCredentialFromDeferredError

    data class UnsupportedKeyStorageSecurityLevel(override val errorOccurrence: ErrorOccurrence) :
        FetchCredentialError,
        FetchAndUpdateDeferredCredentialError

    data class IncompatibleDeviceKeyStorage(override val errorOccurrence: ErrorOccurrence) :
        FetchCredentialError,
        FetchAndUpdateDeferredCredentialError

    data class InvalidIssuerCredentialInfo(override val errorOccurrence: ErrorOccurrence) :
        FetchCredentialError,
        UpdateDeferredCredentialError,
        GetIssuerDisplayError,
        FetchAndUpdateDeferredCredentialError,
        SaveCredentialFromDeferredError,
        ValidateIssuerCredentialInfoError

    data class CredentialRequestDenied(override val errorOccurrence: ErrorOccurrence) : FetchCredentialError
    data class InsufficientScope(override val errorOccurrence: ErrorOccurrence) : FetchCredentialError
    data class InvalidClient(override val errorOccurrence: ErrorOccurrence) : FetchCredentialError
    data class InvalidCredentialRequest(override val errorOccurrence: ErrorOccurrence) : FetchCredentialError
    data class InvalidEncryptionParameters(override val errorOccurrence: ErrorOccurrence) : FetchCredentialError
    data class InvalidNonce(override val errorOccurrence: ErrorOccurrence) : FetchCredentialError
    data class InvalidProof(override val errorOccurrence: ErrorOccurrence) : FetchCredentialError
    data class InvalidRequest(override val errorOccurrence: ErrorOccurrence) : FetchCredentialError
    data class InvalidRequestBearerToken(override val errorOccurrence: ErrorOccurrence) : FetchCredentialError
    data class InvalidToken(override val errorOccurrence: ErrorOccurrence) : FetchCredentialError
    data class UnauthorizedClient(override val errorOccurrence: ErrorOccurrence) : FetchCredentialError
    data class UnauthorizedGrantType(override val errorOccurrence: ErrorOccurrence) : FetchCredentialError
    data class UnknownCredentialConfiguration(override val errorOccurrence: ErrorOccurrence) : FetchCredentialError
    data class UnknownCredentialIdentifier(override val errorOccurrence: ErrorOccurrence) : FetchCredentialError

    data class UnverifiedIssuer(override val errorOccurrence: ErrorOccurrence) :
        FetchCredentialError,
        FetchAndUpdateDeferredCredentialError,
        SaveCredentialFromDeferredError,
        FetchTrustForIssuanceError,
        RefreshCredentialError

    data class UnauthorizedIssuance(override val errorOccurrence: ErrorOccurrence) :
        FetchCredentialError,
        FetchAndUpdateDeferredCredentialError,
        SaveCredentialFromDeferredError,
        FetchTrustForIssuanceError,
        RefreshCredentialError

    data class UnknownRegistry(override val errorOccurrence: ErrorOccurrence) :
        FetchCredentialError,
        FetchAndUpdateDeferredCredentialError,
        SaveCredentialFromDeferredError,
        FetchTrustForIssuanceError,
        RefreshCredentialError

    data class NetworkError(override val errorOccurrence: ErrorOccurrence) :
        FetchCredentialError,
        UpdateDeferredCredentialError,
        FetchExistingIssuerCredentialInfoError,
        SaveCredentialFromDeferredError,
        FetchAndUpdateDeferredCredentialError,
        RefreshCredentialError

    data class ValidationError(override val errorOccurrence: ErrorOccurrence) : UpdateDeferredCredentialError

    data class General(override val errorOccurrence: ErrorOccurrence) :
        FetchCredentialError,
        GetAllAnyCredentialsByCredentialIdError,
        GetAnyCredentialsError,
        AnyCredentialError,
        FetchAndUpdateDeferredCredentialError,
        UpdateDeferredCredentialError,
        SaveCredentialFromDeferredError,
        FetchExistingIssuerCredentialInfoError,
        MapToCredentialDisplayDataError,
        GenerateCredentialDisplaysError,
        GenerateMetadataDisplaysError,
        KeyBindingError,
        RefreshCredentialError,
        GetIssuerDisplayError,
        FetchTrustForIssuanceError

    companion object {
        fun createUnsupportedCredentialIdentifierError() = UnsupportedCredentialIdentifier(
            ErrorOccurrence(
                errorCode = ErrorCodes.Credential.unsupportedCredentialIdentifierError(),
                logLevel = LogLevel.DYNATRACE,
            )
        )

        fun createMissingRefreshTokenError() = InvalidCredentialOffer(
            ErrorOccurrence(
                errorCode = ErrorCodes.Credential.missingRefreshTokenError(),
                logLevel = LogLevel.DYNATRACE,
            )
        )

        fun createMissingPayloadError() = InvalidCredentialOffer(
            ErrorOccurrence(
                errorCode = ErrorCodes.Credential.missingPayloadError(),
                logLevel = LogLevel.DYNATRACE,
            )
        )

        fun createUnsupportedCredentialFormatError() = UnsupportedCredentialFormat(
            ErrorOccurrence(
                errorCode = ErrorCodes.Credential.unsupportedCredentialFormatError(),
                logLevel = LogLevel.DYNATRACE,
            )
        )

        fun createInvalidBatchSizeError(details: String? = null) = InvalidIssuerCredentialInfo(
            ErrorOccurrence(
                errorCode = ErrorCodes.Credential.invalidBatchSizeError(),
                logLevel = LogLevel.DYNATRACE,
                details = details,
            )
        )

        fun createIssuerCredentialConfigurationIdMismatchError() = InvalidIssuerCredentialInfo(
            ErrorOccurrence(
                errorCode = ErrorCodes.Credential.issuerCredentialConfigurationIdMismatchError(),
                logLevel = LogLevel.DYNATRACE,
            )
        )

        fun createInvalidIssuerCredentialInfoError(throwable: Throwable? = null) = InvalidIssuerCredentialInfo(
            ErrorOccurrence(
                errorCode = ErrorCodes.Credential.invalidIssuerCredentialInfoError(),
                logLevel = LogLevel.DYNATRACE,
                throwable = throwable,
            )
        )

        fun createUnsupportedResponseEncryptionAlgorithmError() = InvalidIssuerCredentialInfo(
            ErrorOccurrence(
                errorCode = ErrorCodes.Credential.unsupportedResponseEncryptionAlgorithmError(),
                logLevel = LogLevel.DYNATRACE,
            )
        )

        fun createUnsupportedResponseEncryptionEncError() = InvalidIssuerCredentialInfo(
            ErrorOccurrence(
                errorCode = ErrorCodes.Credential.unsupportedResponseEncryptionEncError(),
                logLevel = LogLevel.DYNATRACE,
            )
        )

        fun createUnsupportedResponseEncryptionZipError() = InvalidIssuerCredentialInfo(
            ErrorOccurrence(
                errorCode = ErrorCodes.Credential.unsupportedResponseEncryptionZipError(),
                logLevel = LogLevel.DYNATRACE,
            )
        )

        fun createUnsupportedRequestEncryptionCurveError() = InvalidIssuerCredentialInfo(
            ErrorOccurrence(
                errorCode = ErrorCodes.Credential.unsupportedRequestEncryptionCurveError(),
                logLevel = LogLevel.DYNATRACE,
            )
        )

        fun createUnsupportedRequestEncryptionAlgorithmError() = InvalidIssuerCredentialInfo(
            ErrorOccurrence(
                errorCode = ErrorCodes.Credential.unsupportedRequestEncryptionAlgorithmError(),
                logLevel = LogLevel.DYNATRACE,
            )
        )

        fun createUnsupportedRequestEncryptionEncError() = InvalidIssuerCredentialInfo(
            ErrorOccurrence(
                errorCode = ErrorCodes.Credential.unsupportedRequestEncryptionEncError(),
                logLevel = LogLevel.DYNATRACE,
            )
        )

        fun createUnsupportedRequestEncryptionZipError() = InvalidIssuerCredentialInfo(
            ErrorOccurrence(
                errorCode = ErrorCodes.Credential.unsupportedRequestEncryptionZipError(),
                logLevel = LogLevel.DYNATRACE,
            )
        )

        fun createUnverifiedIssuerError(throwable: Throwable? = null) = UnverifiedIssuer(
            ErrorOccurrence(
                errorCode = ErrorCodes.Credential.unverifiedIssuerError(),
                logLevel = LogLevel.DYNATRACE,
                throwable = throwable,
            )
        )

        fun createUnknownRegistryError() = UnknownRegistry(
            ErrorOccurrence(
                errorCode = ErrorCodes.Credential.unknownRegistryError(),
                logLevel = LogLevel.DYNATRACE,
            )
        )

        fun createTransactionIdMismatchError() = ValidationError(
            ErrorOccurrence(
                errorCode = ErrorCodes.Credential.transactionIdMismatchError(),
                logLevel = LogLevel.DYNATRACE,
            )
        )

        fun createGeneralError(throwable: Throwable?, details: String? = null) = General(
            ErrorOccurrence(
                errorCode = ErrorCodes.Credential.generalError(),
                logLevel = LogLevel.DYNATRACE,
                throwable = throwable,
                details = details,
            )
        )
    }
}

sealed interface FetchCredentialError : CredentialError
sealed interface GetAllAnyCredentialsByCredentialIdError : CredentialError
sealed interface GetAnyCredentialsError : CredentialError
sealed interface AnyCredentialError : CredentialError
sealed interface MapToCredentialDisplayDataError : CredentialError
sealed interface GenerateCredentialDisplaysError : CredentialError
sealed interface GenerateMetadataDisplaysError : CredentialError
sealed interface KeyBindingError : CredentialError
sealed interface SaveCredentialFromDeferredError : CredentialError
sealed interface UpdateDeferredCredentialError : CredentialError
sealed interface FetchAndUpdateDeferredCredentialError : CredentialError
sealed interface FetchTrustForIssuanceError : CredentialError
sealed interface GetIssuerDisplayError : CredentialError
sealed interface FetchExistingIssuerCredentialInfoError : CredentialError
sealed interface RefreshCredentialError : CredentialError
sealed interface GetCredentialConfigError : CredentialError
sealed interface ValidateIssuerCredentialInfoError : CredentialError

fun FetchNonceError.toUpdateDeferredCredentialError(): UpdateDeferredCredentialError = when (this) {
    is CredentialOfferError.NetworkInfoError -> mapTo(CredentialError::NetworkError)
    is CredentialOfferError.General -> mapTo(CredentialError::General)
}

fun FetchIssuerCredentialInfoError.toFetchCredentialError(): FetchCredentialError = when (this) {
    is OpenIdCredentialOfferError.InvalidSignedMetadata -> mapTo(CredentialError::InvalidSignedMetadata)
    is OpenIdCredentialOfferError.NetworkInfoError -> mapTo(CredentialError::NetworkError)
    is OpenIdCredentialOfferError.General -> mapTo(CredentialError::General)
}

fun GetCredentialConfigError.toFetchCredentialError(): FetchCredentialError = when (this) {
    is CredentialError.UnsupportedCredentialIdentifier -> this
}

fun ValidateIdentityTrustStatementError.toFetchCredentialError(): FetchCredentialError = when (this) {
    is TrustRegistryError.UnknownRegistry -> mapTo(CredentialError::UnknownRegistry)
    is TrustRegistryError.ValidationError,
    is TrustRegistryError.General -> mapTo(CredentialError::UnverifiedIssuer)
}

@Suppress("CyclomaticComplexMethod")
fun FetchCredentialByConfigError.toFetchCredentialError(): FetchCredentialError = when (this) {
    is OpenIdCredentialOfferError.InvalidGrant -> mapTo(CredentialError::InvalidGrant)
    is OpenIdCredentialOfferError.InvalidTxCode -> mapTo(CredentialError::InvalidTxCode)
    is OpenIdCredentialOfferError.InvalidCredentialOffer -> mapTo(CredentialError::InvalidCredentialOffer)
    is OpenIdCredentialOfferError.UnsupportedCryptographicSuite -> mapTo(CredentialError::UnsupportedCryptographicSuite)
    is OpenIdCredentialOfferError.UnsupportedGrantType -> mapTo(CredentialError::UnsupportedGrantType)
    is OpenIdCredentialOfferError.UnsupportedProofType -> mapTo(CredentialError::UnsupportedProofType)
    is OpenIdCredentialOfferError.IntegrityCheckFailed -> mapTo(CredentialError::IntegrityCheckFailed)
    is OpenIdCredentialOfferError.NetworkInfoError -> mapTo(CredentialError::NetworkError)
    is OpenIdCredentialOfferError.UnsupportedCredentialFormat -> mapTo(CredentialError::UnsupportedCredentialFormat)
    is OpenIdCredentialOfferError.General -> mapTo(CredentialError::General)
    is OpenIdCredentialOfferError.UnknownIssuer -> mapTo(CredentialError::UnknownIssuer)
    is OpenIdCredentialOfferError.UnsupportedKeyStorageSecurityLevel -> mapTo(CredentialError::UnsupportedKeyStorageSecurityLevel)
    is OpenIdCredentialOfferError.IncompatibleDeviceKeyStorage -> mapTo(CredentialError::IncompatibleDeviceKeyStorage)
    is OpenIdCredentialOfferError.MetadataMisconfiguration -> mapTo(CredentialError::MetadataMisconfiguration)
    is OpenIdCredentialOfferError.CredentialRequestDenied -> mapTo(CredentialError::CredentialRequestDenied)
    is OpenIdCredentialOfferError.InsufficientScope -> mapTo(CredentialError::InsufficientScope)
    is OpenIdCredentialOfferError.InvalidClient -> mapTo(CredentialError::InvalidClient)
    is OpenIdCredentialOfferError.InvalidDPoPProof -> mapTo(CredentialError::InvalidProof)
    is OpenIdCredentialOfferError.InvalidCredentialRequest -> mapTo(CredentialError::InvalidCredentialRequest)
    is OpenIdCredentialOfferError.InvalidEncryptionParameters -> mapTo(CredentialError::InvalidEncryptionParameters)
    is OpenIdCredentialOfferError.InvalidNonce -> mapTo(CredentialError::InvalidNonce)
    is OpenIdCredentialOfferError.InvalidProof -> mapTo(CredentialError::InvalidProof)
    is OpenIdCredentialOfferError.InvalidRequest -> mapTo(CredentialError::InvalidRequest)
    is OpenIdCredentialOfferError.InvalidRequestBearerToken -> mapTo(CredentialError::InvalidRequestBearerToken)
    is OpenIdCredentialOfferError.InvalidToken -> mapTo(CredentialError::InvalidToken)
    is OpenIdCredentialOfferError.UseDPoPNonce -> mapTo(CredentialError::InvalidCredentialOffer)
    is OpenIdCredentialOfferError.UnauthorizedClient -> mapTo(CredentialError::UnauthorizedClient)
    is OpenIdCredentialOfferError.UnauthorizedGrantType -> mapTo(CredentialError::UnauthorizedGrantType)
    is OpenIdCredentialOfferError.UnknownCredentialConfiguration -> mapTo(CredentialError::UnknownCredentialConfiguration)
    is OpenIdCredentialOfferError.UnknownCredentialIdentifier -> mapTo(CredentialError::UnknownCredentialIdentifier)
}

fun GetVerifiableCredentialParamsError.toFetchCredentialError(): FetchCredentialError = when (this) {
    is OpenIdCredentialOfferError.UnsupportedProofType -> mapTo(CredentialError::UnsupportedProofType)
    is OpenIdCredentialOfferError.UnsupportedCryptographicSuite -> mapTo(CredentialError::UnsupportedCryptographicSuite)
    is OpenIdCredentialOfferError.InvalidCredentialOffer -> mapTo(CredentialError::InvalidCredentialOffer)
    is OpenIdCredentialOfferError.InvalidSignedMetadata -> mapTo(CredentialError::InvalidSignedMetadata)
    is OpenIdCredentialOfferError.NetworkInfoError -> mapTo(CredentialError::NetworkError)
    is OpenIdCredentialOfferError.General -> mapTo(CredentialError::General)
}

fun GenerateProofKeyPairError.toFetchCredentialError(): FetchCredentialError = when (this) {
    is HolderBindingError.InvalidProofKeyAttestation -> mapTo(CredentialError::General)
    is HolderBindingError.UnsupportedCryptographicSuite -> mapTo(CredentialError::UnsupportedCryptographicSuite)
    is HolderBindingError.IncompatibleDeviceProofKeyStorage -> mapTo(CredentialError::IncompatibleDeviceKeyStorage)
    is HolderBindingError.UnsupportedProofKeyStorageSecurityLevel -> mapTo(CredentialError::UnsupportedKeyStorageSecurityLevel)
    is HolderBindingError.NetworkError -> mapTo(CredentialError::NetworkError)
    is HolderBindingError.General -> mapTo(CredentialError::General)
}

fun Throwable.toGenerateCredentialDisplaysError(details: String): GenerateCredentialDisplaysError {
    return CredentialError.createGeneralError(throwable = this, details = details)
}

fun DeleteBundleItemError.toFetchCredentialError(): FetchCredentialError = when (this) {
    is SsiError.General -> mapTo(CredentialError::General)
}

fun BundleItemRepositoryError.toFetchCredentialError(): FetchCredentialError = when (this) {
    is SsiError.General -> mapTo(CredentialError::General)
}

fun CredentialRepositoryError.toFetchCredentialError(): FetchCredentialError = when (this) {
    is SsiError.General -> mapTo(CredentialError::General)
}

fun CredentialOfferRepositoryError.toFetchCredentialError(): FetchCredentialError = when (this) {
    is SsiError.General -> mapTo(CredentialError::General)
}

fun AnyCredentialError.toGetCompatibleCredentialsError(): GetCompatibleCredentialsError = when (this) {
    is General -> mapTo(CredentialPresentationError::General)
}

fun AnyCredentialError.toGetAllAnyCredentialsByCredentialIdError(): GetAllAnyCredentialsByCredentialIdError = when (this) {
    is General -> mapTo(::General)
}

fun Throwable.toAnyCredentialError(details: String): AnyCredentialError {
    return CredentialError.createGeneralError(throwable = this, details = details)
}

fun FetchVcMetadataByFormatError.toFetchCredentialError(): FetchCredentialError = when (this) {
    is OcaError.InvalidOca -> mapTo(CredentialError::InvalidCredentialOffer)
    is OcaError.NetworkError -> mapTo(CredentialError::NetworkError)
    is OcaError.ValidationError,
    is OcaError.General -> mapTo(CredentialError::General)
    is OcaError.InvalidJsonScheme -> mapTo(CredentialError::InvalidJsonScheme)
    is OcaError.UnsupportedCredentialFormat -> mapTo(CredentialError::UnsupportedCredentialFormat)
}

fun FetchTrustForIssuanceError.toFetchCredentialError(): FetchCredentialError = when (this) {
    is CredentialError.UnknownRegistry -> mapTo(CredentialError::UnknownRegistry)
    is CredentialError.UnverifiedIssuer -> mapTo(CredentialError::UnverifiedIssuer)
    is CredentialError.UnauthorizedIssuance -> mapTo(CredentialError::UnauthorizedIssuance)
    is General -> mapTo(::General)
}

fun ValidateIssuerCredentialInfoError.toFetchCredentialError(): FetchCredentialError = when (this) {
    is CredentialError.InvalidIssuerCredentialInfo -> mapTo(CredentialError::InvalidIssuerCredentialInfo)
}

fun GenerateMetadataDisplaysError.toGenerateCredentialDisplaysError(): GenerateCredentialDisplaysError = when (this) {
    is InvalidGenerateMetadataClaims -> mapTo(::InvalidGenerateMetadataClaims)
    is General -> mapTo(::General)
    is UnsupportedImageFormat -> mapTo(::UnsupportedImageFormat)
}

fun GenerateOcaDisplaysError.toGenerateCredentialDisplaysError(): GenerateCredentialDisplaysError = when (this) {
    is OcaError.InvalidRootCaptureBase -> mapTo(CredentialError::InvalidGenerateMetadataClaims)
    is OcaError.General -> mapTo(CredentialError::General)
    is OcaError.UnsupportedImageFormat -> mapTo(CredentialError::UnsupportedImageFormat)
}

fun CredentialWithKeyBindingRepositoryError.toGetAnyCredentialsError(): GetAnyCredentialsError = when (this) {
    is SsiError.General -> mapTo(CredentialError::General)
}

fun CredentialWithKeyBindingRepositoryError.toGetAllAnyCredentialsByCredentialIdError(): GetAllAnyCredentialsByCredentialIdError =
    when (this) {
        is SsiError.General -> mapTo(CredentialError::General)
    }

fun Throwable.toKeyBindingError(details: String): KeyBindingError {
    return CredentialError.createGeneralError(throwable = this, details = details)
}

fun KeyBindingError.toAnyCredentialError(): AnyCredentialError = when (this) {
    is General -> mapTo(::General)
}

fun VerifyVcSdJwtSignatureError.toSaveCredentialFromDeferredError(): SaveCredentialFromDeferredError = when (this) {
    is VcSdJwtError.InvalidDid,
    is VcSdJwtError.DidDocumentDeactivated,
    is VcSdJwtError.InvalidJwt,
    is VcSdJwtError.InvalidVcSdJwt -> mapTo(CredentialError::IntegrityCheckFailed)

    is VcSdJwtError.IssuerValidationFailed -> mapTo(CredentialError::UnknownIssuer)
    is VcSdJwtError.NetworkError -> mapTo(CredentialError::NetworkError)
    is VcSdJwtError.General -> mapTo(CredentialError::General)
}

fun GetBindingKeyPairError.toUpdateDeferredCredentialError(): UpdateDeferredCredentialError = when (this) {
    is GetBindingKeyPairError.HardwareKeyNotFound,
    is GetBindingKeyPairError.MissingSoftwareKeyMaterial -> mapTo(CredentialError::InvalidCredentialOffer)

    is GetBindingKeyPairError.General -> mapTo(CredentialError::General)
}

fun CreateDPoPProofJwtError.toUpdateDeferredCredentialError(): UpdateDeferredCredentialError = when (this) {
    is OpenIdCredentialOfferError.General -> mapTo(CredentialError::General)
    is OpenIdCredentialOfferError.UnsupportedCryptographicSuite -> mapTo(CredentialError::UnsupportedCryptographicSuite)
}

fun GetSignedMetadataDidError.toSaveCredentialFromDeferredError(): SaveCredentialFromDeferredError = when (this) {
    is OpenIdCredentialOfferError.ValidationError,
    is OpenIdCredentialOfferError.General -> mapTo(CredentialError::General)
}

fun FetchVcMetadataByFormatError.toSaveCredentialFromDeferredError(): SaveCredentialFromDeferredError = when (this) {
    is OcaError.InvalidOca -> mapTo(CredentialError::InvalidCredentialOffer)
    is OcaError.InvalidJsonScheme -> mapTo(CredentialError::InvalidJsonScheme)
    is OcaError.UnsupportedCredentialFormat -> mapTo(CredentialError::UnsupportedCredentialFormat)
    is OcaError.NetworkError -> mapTo(CredentialError::NetworkError)
    is OcaError.ValidationError,
    is OcaError.General -> mapTo(CredentialError::General)
}

fun GenerateCredentialDisplaysError.toSaveCredentialFromDeferredError(): SaveCredentialFromDeferredError = when (this) {
    is InvalidGenerateMetadataClaims -> mapTo(::InvalidGenerateMetadataClaims)
    is General -> mapTo(::General)
    is UnsupportedImageFormat -> mapTo(::UnsupportedImageFormat)
}

fun GenerateCredentialDisplaysError.toFetchCredentialError(): FetchCredentialError = when (this) {
    is InvalidGenerateMetadataClaims -> mapTo(::InvalidGenerateMetadataClaims)
    is General -> mapTo(::General)
    is UnsupportedImageFormat -> mapTo(::UnsupportedImageFormat)
}

fun DeferredCredentialRepositoryError.toUpdateDeferredCredentialError(): UpdateDeferredCredentialError = when (this) {
    is SsiError.General -> mapTo(CredentialError::General)
}

fun CredentialOfferRepositoryError.toSaveCredentialFromDeferredError(): SaveCredentialFromDeferredError = when (this) {
    is SsiError.General -> mapTo(CredentialError::General)
}

fun CredentialOfferRepositoryError.toUpdateDeferredCredentialError(): UpdateDeferredCredentialError = when (this) {
    is SsiError.General -> mapTo(CredentialError::General)
}

fun CreateCredentialRequestError.toFetchAndUpdateDeferredCredentialError(): FetchAndUpdateDeferredCredentialError = when (this) {
    is OpenIdCredentialOfferError.ValidationError,
    is OpenIdCredentialOfferError.General -> mapTo(CredentialError::General)
}

fun GetBindingKeyPairError.toFetchCredentialError(): FetchCredentialError = when (this) {
    is GetBindingKeyPairError.HardwareKeyNotFound,
    is GetBindingKeyPairError.MissingSoftwareKeyMaterial -> mapTo(CredentialError::InvalidCredentialOffer)

    is GetBindingKeyPairError.General -> mapTo(CredentialError::General)
}

fun GenerateDPoPKeyPairError.toFetchCredentialError(): FetchCredentialError = when (this) {
    is GenerateDPoPKeyPairError.IncompatibleDeviceProofKeyStorage -> mapTo(CredentialError::IncompatibleDeviceKeyStorage)
    is GenerateDPoPKeyPairError.NetworkError -> mapTo(CredentialError::NetworkError)
    is GenerateDPoPKeyPairError.UnsupportedKeyStorageSecurityLevel -> mapTo(CredentialError::UnsupportedKeyStorageSecurityLevel)
    is GenerateDPoPKeyPairError.General -> mapTo(CredentialError::General)
}

fun Throwable.toUnverifiedIssuerError(): CredentialError.UnverifiedIssuer {
    return CredentialError.createUnverifiedIssuerError(throwable = this)
}

fun GetPayloadEncryptionTypeError.toFetchCredentialError(): FetchCredentialError = when (this) {
    is PayloadEncryptionError.IncompatibleDeviceProofKeyStorage -> mapTo(CredentialError::IncompatibleDeviceKeyStorage)
    is PayloadEncryptionError.UnsupportedProofKeyStorageSecurityLevel -> mapTo(CredentialError::UnsupportedKeyStorageSecurityLevel)
    is PayloadEncryptionError.General -> mapTo(CredentialError::General)
}

fun FetchIssuerCredentialInfoError.toFetchAndUpdateDeferredCredentialError(): FetchAndUpdateDeferredCredentialError = when (this) {
    is OpenIdCredentialOfferError.InvalidSignedMetadata -> mapTo(CredentialError::InvalidIssuerCredentialInfo)
    is OpenIdCredentialOfferError.NetworkInfoError -> mapTo(CredentialError::NetworkError)
    is OpenIdCredentialOfferError.General -> mapTo(CredentialError::General)
}

fun GetPayloadEncryptionTypeError.toFetchAndUpdateDeferredCredentialError(): FetchAndUpdateDeferredCredentialError = when (this) {
    is PayloadEncryptionError.IncompatibleDeviceProofKeyStorage -> mapTo(CredentialError::IncompatibleDeviceKeyStorage)
    is PayloadEncryptionError.UnsupportedProofKeyStorageSecurityLevel -> mapTo(CredentialError::UnsupportedKeyStorageSecurityLevel)
    is PayloadEncryptionError.General -> mapTo(CredentialError::General)
}

fun UpdateDeferredCredentialError.toFetchAndUpdateDeferredCredentialError(): FetchAndUpdateDeferredCredentialError = when (this) {
    is InvalidCredentialOffer -> mapTo(::InvalidCredentialOffer)
    is InvalidGenerateMetadataClaims -> mapTo(::InvalidGenerateMetadataClaims)
    is CredentialError.InvalidIssuerCredentialInfo -> mapTo(CredentialError::InvalidIssuerCredentialInfo)
    is InvalidSignedMetadata -> mapTo(::InvalidSignedMetadata)
    is NetworkError -> mapTo(::NetworkError)
    is CredentialError.ValidationError,
    is General -> mapTo(::General)
    is UnsupportedImageFormat -> mapTo(::UnsupportedImageFormat)
    is UnsupportedCryptographicSuite -> mapTo(::UnsupportedCryptographicSuite)
}

fun SaveCredentialFromDeferredError.toFetchAndUpdateDeferredCredentialError(): FetchAndUpdateDeferredCredentialError = when (this) {
    is CredentialError.InvalidCredentialOffer -> mapTo(CredentialError::InvalidCredentialOffer)
    is CredentialError.InvalidGenerateMetadataClaims -> mapTo(CredentialError::InvalidGenerateMetadataClaims)
    is CredentialError.InvalidIssuerCredentialInfo -> mapTo(CredentialError::InvalidIssuerCredentialInfo)
    is CredentialError.UnsupportedImageFormat -> mapTo(CredentialError::UnsupportedImageFormat)
    is CredentialError.UnverifiedIssuer -> mapTo(CredentialError::UnverifiedIssuer)
    is CredentialError.UnauthorizedIssuance -> mapTo(CredentialError::UnauthorizedIssuance)
    is CredentialError.UnknownRegistry -> mapTo(CredentialError::UnknownRegistry)
    is CredentialError.NetworkError -> mapTo(CredentialError::NetworkError)
    is CredentialError.IntegrityCheckFailed,
    is CredentialError.InvalidJsonScheme,
    is CredentialError.UnknownIssuer,
    is CredentialError.UnsupportedCredentialFormat,
    is CredentialError.General -> mapTo(CredentialError::General)
}

fun FetchAccessTokenError.toUpdateDeferredCredentialError(): UpdateDeferredCredentialError = when (this) {
    is OpenIdCredentialOfferError.InvalidClient,
    is OpenIdCredentialOfferError.InvalidDPoPProof,
    is OpenIdCredentialOfferError.InvalidCredentialOffer,
    is OpenIdCredentialOfferError.InvalidGrant,
    is OpenIdCredentialOfferError.InvalidTxCode,
    is OpenIdCredentialOfferError.InvalidRequest,
    is OpenIdCredentialOfferError.UseDPoPNonce,
    is OpenIdCredentialOfferError.UnauthorizedClient,
    is OpenIdCredentialOfferError.UnauthorizedGrantType -> mapTo(CredentialError::InvalidCredentialOffer)

    is OpenIdCredentialOfferError.NetworkInfoError -> mapTo(CredentialError::NetworkError)
    is OpenIdCredentialOfferError.General -> mapTo(CredentialError::General)
}

fun FetchIssuerConfigurationError.toUpdateDeferredCredentialError(): UpdateDeferredCredentialError = when (this) {
    is OpenIdCredentialOfferError.InvalidSignedMetadata -> mapTo(CredentialError::InvalidSignedMetadata)
    is OpenIdCredentialOfferError.NetworkInfoError -> mapTo(CredentialError::NetworkError)
    is OpenIdCredentialOfferError.General -> mapTo(CredentialError::General)
}

fun FetchDeferredCredentialError.toUpdateDeferredCredentialError(): UpdateDeferredCredentialError = when (this) {
    is OpenIdCredentialOfferError.InsufficientScope,
    is OpenIdCredentialOfferError.InvalidClient,
    is OpenIdCredentialOfferError.InvalidDPoPProof,
    is OpenIdCredentialOfferError.InvalidEncryptionParameters,
    is OpenIdCredentialOfferError.InvalidGrant,
    is OpenIdCredentialOfferError.InvalidNonce,
    is OpenIdCredentialOfferError.InvalidProof,
    is OpenIdCredentialOfferError.InvalidRequest,
    is OpenIdCredentialOfferError.UseDPoPNonce,
    is OpenIdCredentialOfferError.UnknownCredentialConfiguration,
    is OpenIdCredentialOfferError.UnknownCredentialIdentifier,
    is OpenIdCredentialOfferError.UnauthorizedClient,
    is OpenIdCredentialOfferError.UnauthorizedGrantType,
    is OpenIdCredentialOfferError.InvalidCredentialRequest -> mapTo(CredentialError::General)

    is OpenIdCredentialOfferError.InvalidTransactionId,
    is OpenIdCredentialOfferError.CredentialRequestDenied,
    is OpenIdCredentialOfferError.InvalidCredentialOffer,
    is OpenIdCredentialOfferError.InvalidRequestBearerToken,
    is OpenIdCredentialOfferError.InvalidToken -> mapTo(CredentialError::InvalidCredentialOffer)

    is OpenIdCredentialOfferError.NetworkInfoError -> mapTo(CredentialError::NetworkError)
    is OpenIdCredentialOfferError.General -> mapTo(CredentialError::General)
}

fun FetchCredentialError.toRefreshCredentialError(): RefreshCredentialError = when (this) {
    is CredentialError.UnverifiedIssuer -> mapTo(CredentialError::UnverifiedIssuer)
    is CredentialError.UnauthorizedIssuance -> mapTo(CredentialError::UnauthorizedIssuance)
    is CredentialError.UnknownRegistry -> mapTo(CredentialError::UnknownRegistry)
    is General -> mapTo(::General)
    is CredentialError.CredentialParsingError,
    is CredentialError.CredentialRequestDenied,
    is CredentialError.DatabaseError,
    is IncompatibleDeviceKeyStorage,
    is CredentialError.InsufficientScope,
    is IntegrityCheckFailed,
    is CredentialError.InvalidClient,
    is InvalidCredentialOffer,
    is CredentialError.InvalidCredentialRequest,
    is CredentialError.InvalidEncryptionParameters,
    is InvalidGenerateMetadataClaims,
    is InvalidGrant,
    is CredentialError.InvalidTxCode,
    is CredentialError.InvalidIssuerCredentialInfo,
    is InvalidJsonScheme,
    is CredentialError.InvalidNonce,
    is CredentialError.InvalidProof,
    is CredentialError.InvalidRequest,
    is CredentialError.InvalidRequestBearerToken,
    is InvalidSignedMetadata,
    is CredentialError.InvalidToken,
    is MetadataMisconfiguration,
    is CredentialError.UnauthorizedClient,
    is CredentialError.UnauthorizedGrantType,
    is CredentialError.UnknownCredentialConfiguration,
    is CredentialError.UnknownCredentialIdentifier,
    is UnknownIssuer,
    is UnsupportedCredentialFormat,
    is CredentialError.UnsupportedCredentialIdentifier,
    is UnsupportedCryptographicSuite,
    is UnsupportedGrantType,
    is UnsupportedImageFormat,
    is UnsupportedKeyStorageSecurityLevel,
    is UnsupportedProofType ->
        // No error handling is currently planned for these errors.
        mapTo(CredentialError::General)

    is NetworkError -> mapTo(::NetworkError)
}

fun CredentialRefreshDataError.toRefreshCredentialError(): RefreshCredentialError = when (this) {
    is CredentialRefreshDataError.General -> mapTo(CredentialError::General)
}

fun CredentialRefreshDataError.toFetchCredentialError(): FetchCredentialError = when (this) {
    is CredentialRefreshDataError.General -> mapTo(CredentialError::General)
}

fun ValidateImageError.toGenerateMetadataDisplaysError(): GenerateMetadataDisplaysError = when (this) {
    is ImageValidationError.UnsupportedImageFormat -> mapTo(CredentialError::UnsupportedImageFormat)
}

fun GetSignedMetadataDidError.toFetchCredentialError(): FetchCredentialError = when (this) {
    is OpenIdCredentialOfferError.ValidationError,
    is OpenIdCredentialOfferError.General -> mapTo(CredentialError::General)
}

fun ValidateIdentityTrustStatementError.toFetchAndUpdateDeferredCredentialError(): FetchAndUpdateDeferredCredentialError = when (this) {
    is TrustRegistryError.UnknownRegistry -> mapTo(CredentialError::UnknownRegistry)
    is TrustRegistryError.ValidationError,
    is TrustRegistryError.General -> mapTo(CredentialError::UnverifiedIssuer)
}

fun GetSignedMetadataDidError.toFetchAndUpdateDeferredCredentialError(): FetchAndUpdateDeferredCredentialError = when (this) {
    is OpenIdCredentialOfferError.ValidationError,
    is OpenIdCredentialOfferError.General -> mapTo(CredentialError::General)
}

fun ProcessProtectedIssuanceAuthorizationTrustStatementError.toFetchTrustForIssuanceError(): FetchTrustForIssuanceError = when (this) {
    is TrustRegistryError.UnknownRegistry -> mapTo(CredentialError::UnknownRegistry)
    is TrustRegistryError.ValidationError,
    is TrustRegistryError.General -> mapTo(CredentialError::UnauthorizedIssuance)
}

fun RawCredentialDataRepositoryError.toGetIssuerDisplayError(): GetIssuerDisplayError = when (this) {
    is SsiError.General -> mapTo(CredentialError::General)
}

fun ParseCredentialIssuerMetadataError.toGetIssuerDisplayError(): GetIssuerDisplayError = when (this) {
    is CredentialOfferError.General -> mapTo(CredentialError::InvalidIssuerCredentialInfo)
}
