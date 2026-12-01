@file:Suppress("TooManyFunctions")

package ch.admin.foitt.openid4vc.domain.model.credentialoffer

import ch.admin.foitt.errorhandling.domain.model.AppError
import ch.admin.foitt.errorhandling.domain.model.ErrorCode
import ch.admin.foitt.errorhandling.domain.model.ErrorCodes
import ch.admin.foitt.errorhandling.domain.model.ErrorOccurrence
import ch.admin.foitt.errorhandling.domain.model.LogLevel
import ch.admin.foitt.errorhandling.domain.model.mapTo
import ch.admin.foitt.openid4vc.domain.model.jwe.CreateJWEError
import ch.admin.foitt.openid4vc.domain.model.jwe.DecryptJWEError
import ch.admin.foitt.openid4vc.domain.model.jwe.JWEError
import ch.admin.foitt.openid4vc.domain.model.jwk.CreateJwkError
import ch.admin.foitt.openid4vc.domain.model.jwk.JwkError
import ch.admin.foitt.openid4vc.domain.model.jwt.JwtError
import ch.admin.foitt.openid4vc.domain.model.jwt.ValidateJwtError
import ch.admin.foitt.openid4vc.domain.model.vcSdJwt.VcSdJwtError
import ch.admin.foitt.openid4vc.domain.model.vcSdJwt.VerifyVcSdJwtBatchConsistencyError
import ch.admin.foitt.openid4vc.domain.model.vcSdJwt.VerifyVcSdJwtSignatureError
import ch.admin.foitt.openid4vc.utils.JsonError
import ch.admin.foitt.openid4vc.utils.JsonParsingError
import io.ktor.http.HttpStatusCode
import java.io.IOException

interface CredentialOfferError : AppError {

    data class UnsupportedGrantType(override val errorOccurrence: ErrorOccurrence) :
        FetchVerifiableCredentialError,
        FetchVcSdJwtCredentialError,
        FetchCredentialByConfigError

    data class UnsupportedProofType(override val errorOccurrence: ErrorOccurrence) :
        GetVerifiableCredentialParamsError,
        FetchVerifiableCredentialError,
        FetchVcSdJwtCredentialError,
        FetchCredentialByConfigError

    data class UnsupportedCryptographicSuite(override val errorOccurrence: ErrorOccurrence) :
        GetVerifiableCredentialParamsError,
        FetchVerifiableCredentialError,
        CreateDPoPProofJwtError,
        FetchVcSdJwtCredentialError,
        FetchCredentialByConfigError

    data class InvalidCredentialOffer(override val errorOccurrence: ErrorOccurrence) :
        GetVerifiableCredentialParamsError,
        FetchAccessTokenError,
        FetchVerifiableCredentialError,
        FetchDeferredCredentialError,
        FetchVcSdJwtCredentialError,
        FetchCredentialByConfigError

    data class UnsupportedCredentialFormat(override val errorOccurrence: ErrorOccurrence) : FetchCredentialByConfigError
    data class IntegrityCheckFailed(override val errorOccurrence: ErrorOccurrence) :
        FetchVcSdJwtCredentialError,
        FetchCredentialByConfigError

    data class UnknownIssuer(override val errorOccurrence: ErrorOccurrence) :
        FetchVcSdJwtCredentialError,
        FetchCredentialByConfigError

    data class UnsupportedKeyStorageSecurityLevel(override val errorOccurrence: ErrorOccurrence) :
        FetchVerifiableCredentialError,
        FetchVcSdJwtCredentialError,
        FetchCredentialByConfigError

    data class IncompatibleDeviceKeyStorage(override val errorOccurrence: ErrorOccurrence) :
        FetchVerifiableCredentialError,
        FetchVcSdJwtCredentialError,
        FetchCredentialByConfigError

    data class MetadataMisconfiguration(override val errorOccurrence: ErrorOccurrence) :
        FetchVerifiableCredentialError,
        FetchVcSdJwtCredentialError,
        FetchCredentialByConfigError

    data class InvalidSignedMetadata(override val errorOccurrence: ErrorOccurrence) :
        ValidateIssuerMetadataJwtError,
        FetchIssuerConfigurationError,
        FetchIssuerCredentialInfoError,
        GetVerifiableCredentialParamsError

    // region access token response errors
    // see https://www.rfc-editor.org/rfc/rfc6749.html#section-5.2
    // see https://openid.net/specs/openid-4-verifiable-credential-issuance-1_0.html#section-6.3
    data class InvalidRequest(override val errorOccurrence: ErrorOccurrence) :
        FetchAccessTokenError,
        FetchVerifiableCredentialError,
        FetchVcSdJwtCredentialError,
        FetchCredentialByConfigError,
        FetchDeferredCredentialError

    data class InvalidGrant(override val errorOccurrence: ErrorOccurrence) :
        FetchAccessTokenError,
        FetchVerifiableCredentialError,
        FetchDeferredCredentialError,
        FetchVcSdJwtCredentialError,
        FetchCredentialByConfigError

    data class InvalidTxCode(override val errorOccurrence: ErrorOccurrence) :
        FetchAccessTokenError,
        FetchVerifiableCredentialError,
        FetchVcSdJwtCredentialError,
        FetchCredentialByConfigError

    data class InvalidClient(override val errorOccurrence: ErrorOccurrence) :
        FetchAccessTokenError,
        FetchVerifiableCredentialError,
        FetchDeferredCredentialError,
        FetchVcSdJwtCredentialError,
        FetchCredentialByConfigError

    data class UnauthorizedClient(override val errorOccurrence: ErrorOccurrence) :
        FetchAccessTokenError,
        FetchVerifiableCredentialError,
        FetchDeferredCredentialError,
        FetchVcSdJwtCredentialError,
        FetchCredentialByConfigError

    data class UnauthorizedGrantType(override val errorOccurrence: ErrorOccurrence) :
        FetchAccessTokenError,
        FetchVerifiableCredentialError,
        FetchDeferredCredentialError,
        FetchVcSdJwtCredentialError,
        FetchCredentialByConfigError

    data class UseDPoPNonce(val nonce: String?, override val errorOccurrence: ErrorOccurrence) :
        FetchAccessTokenError,
        FetchVerifiableCredentialError,
        FetchDeferredCredentialError,
        FetchVcSdJwtCredentialError,
        FetchCredentialByConfigError

    data class InvalidDPoPProof(override val errorOccurrence: ErrorOccurrence) :
        FetchAccessTokenError,
        FetchVerifiableCredentialError,
        FetchDeferredCredentialError,
        FetchVcSdJwtCredentialError,
        FetchCredentialByConfigError
    // region end

    // region verifiable credential response errors
    // see https://www.rfc-editor.org/rfc/rfc6750.html#section-3.1
    data class InvalidRequestBearerToken(override val errorOccurrence: ErrorOccurrence) :
        FetchVerifiableCredentialError,
        FetchDeferredCredentialError,
        FetchVcSdJwtCredentialError,
        FetchCredentialByConfigError

    data class InvalidToken(override val errorOccurrence: ErrorOccurrence) :
        FetchVerifiableCredentialError,
        FetchDeferredCredentialError,
        FetchVcSdJwtCredentialError,
        FetchCredentialByConfigError

    data class InsufficientScope(override val errorOccurrence: ErrorOccurrence) :
        FetchVerifiableCredentialError,
        FetchDeferredCredentialError,
        FetchVcSdJwtCredentialError,
        FetchCredentialByConfigError

    // see https://openid.net/specs/openid-4-verifiable-credential-issuance-1_0.html#section-8.3.1.2
    data class InvalidCredentialRequest(override val errorOccurrence: ErrorOccurrence) :
        FetchVerifiableCredentialError,
        FetchDeferredCredentialError,
        FetchVcSdJwtCredentialError,
        FetchCredentialByConfigError

    data class UnknownCredentialConfiguration(override val errorOccurrence: ErrorOccurrence) :
        FetchVerifiableCredentialError,
        FetchDeferredCredentialError,
        FetchVcSdJwtCredentialError,
        FetchCredentialByConfigError

    data class UnknownCredentialIdentifier(override val errorOccurrence: ErrorOccurrence) :
        FetchVerifiableCredentialError,
        FetchDeferredCredentialError,
        FetchVcSdJwtCredentialError,
        FetchCredentialByConfigError

    data class InvalidProof(override val errorOccurrence: ErrorOccurrence) :
        FetchVerifiableCredentialError,
        FetchDeferredCredentialError,
        FetchVcSdJwtCredentialError,
        FetchCredentialByConfigError

    data class InvalidNonce(override val errorOccurrence: ErrorOccurrence) :
        FetchVerifiableCredentialError,
        FetchDeferredCredentialError,
        FetchVcSdJwtCredentialError,
        FetchCredentialByConfigError

    data class InvalidEncryptionParameters(override val errorOccurrence: ErrorOccurrence) :
        FetchVerifiableCredentialError,
        FetchDeferredCredentialError,
        FetchVcSdJwtCredentialError,
        FetchCredentialByConfigError

    data class CredentialRequestDenied(override val errorOccurrence: ErrorOccurrence) :
        FetchVerifiableCredentialError,
        FetchDeferredCredentialError,
        FetchVcSdJwtCredentialError,
        FetchCredentialByConfigError
    // region end

    // region deferred credential response errors (all verifiable credential response errors plus following)
    // see https://www.rfc-editor.org/rfc/rfc6750.html#section-3.1
    // see https://openid.net/specs/openid-4-verifiable-credential-issuance-1_0.html#section-8.3.1.2
    // see https://openid.net/specs/openid-4-verifiable-credential-issuance-1_0.html#section-9.3
    data class InvalidTransactionId(override val errorOccurrence: ErrorOccurrence) : FetchDeferredCredentialError
    // region end

    data class NetworkInfoError(override val errorOccurrence: ErrorOccurrence) :
        ValidateIssuerMetadataJwtError,
        FetchIssuerCredentialInfoError,
        FetchCredentialByConfigError,
        FetchVerifiableCredentialError,
        FetchDeferredCredentialError,
        GetVerifiableCredentialParamsError,
        FetchIssuerConfigurationError,
        FetchNonceError,
        FetchVcSdJwtCredentialError,
        FetchAccessTokenError

    data class ValidationError(override val errorOccurrence: ErrorOccurrence) :
        CreateCredentialRequestError,
        GetSignedMetadataDidError,
        DecodeCredentialPayloadError

    data class General(override val errorOccurrence: ErrorOccurrence) :
        ValidateIssuerMetadataJwtError,
        FetchIssuerCredentialInfoError,
        FetchCredentialByConfigError,
        FetchVerifiableCredentialError,
        CreateDPoPProofJwtError,
        FetchDeferredCredentialError,
        GetVerifiableCredentialParamsError,
        FetchIssuerConfigurationError,
        FetchNonceError,
        FetchVcSdJwtCredentialError,
        CreateCredentialRequestError,
        FetchAccessTokenError,
        GetSignedMetadataDidError,
        DecodeCredentialPayloadError,
        ParseCredentialIssuerMetadataError

    @Suppress("TooManyFunctions")
    companion object {
        fun createUnexpectedCredentialResponseStatusError(status: HttpStatusCode) = ValidationError(
            ErrorOccurrence(
                errorCode = ErrorCodes.OIDCredentialOffer.unexpectedCredentialResponseStatusError(),
                logLevel = LogLevel.DYNATRACE,
                details = "Unhandled credential response status: $status",
            )
        )

        fun createNoCredentialsFoundError() = ValidationError(
            ErrorOccurrence(
                errorCode = ErrorCodes.OIDCredentialOffer.noCredentialsFoundError(),
                logLevel = LogLevel.DYNATRACE,
            )
        )

        fun createMissingPublicKeyAlgorithmError() = ValidationError(
            ErrorOccurrence(
                errorCode = ErrorCodes.OIDCredentialOffer.missingPublicKeyAlgorithmError(),
                logLevel = LogLevel.DYNATRACE,
            )
        )

        fun createUnsupportedRequestEncryptionError(encValuesSupported: List<String>) = ValidationError(
            ErrorOccurrence(
                errorCode = ErrorCodes.OIDCredentialOffer.unsupportedRequestEncryptionError(),
                logLevel = LogLevel.DYNATRACE,
                details = "No supported enc value in $encValuesSupported",
            )
        )

        fun createGeneralError(throwable: Throwable?, details: String? = null) = General(
            ErrorOccurrence(
                errorCode = ErrorCodes.OIDCredentialOffer.generalError(),
                logLevel = LogLevel.DYNATRACE,
                throwable = throwable,
                details = details,
            )
        )

        fun createUnsupportedGrantTypeError() = UnsupportedGrantType(
            ErrorOccurrence(
                errorCode = ErrorCodes.OIDCredentialOffer.unsupportedGrantTypeError(),
                logLevel = LogLevel.DYNATRACE,
            )
        )

        fun createUnsupportedProofTypeError() = UnsupportedProofType(
            ErrorOccurrence(
                errorCode = ErrorCodes.OIDCredentialOffer.unsupportedProofTypeError(),
                logLevel = LogLevel.DYNATRACE,
            )
        )

        fun createUnsupportedCryptographicSuiteError() = UnsupportedCryptographicSuite(
            ErrorOccurrence(
                errorCode = ErrorCodes.OIDCredentialOffer.unsupportedCryptographicSuiteError(),
                logLevel = LogLevel.DYNATRACE,
            )
        )

        fun createCredentialConfigIdMismatchError() = InvalidCredentialOffer(
            ErrorOccurrence(
                errorCode = ErrorCodes.OIDCredentialOffer.credentialConfigIdMismatchError(),
                logLevel = LogLevel.DYNATRACE,
            )
        )

        fun createInvalidCredentialOfferError(details: String?) = InvalidCredentialOffer(
            ErrorOccurrence(
                errorCode = ErrorCodes.OIDCredentialOffer.invalidCredentialOfferError(),
                logLevel = LogLevel.DYNATRACE,
                details = details,
            )
        )

        fun createUnsupportedCredentialFormatError() = UnsupportedCredentialFormat(
            ErrorOccurrence(
                errorCode = ErrorCodes.OIDCredentialOffer.unsupportedCredentialFormatError(),
                logLevel = LogLevel.DYNATRACE,
            )
        )

        fun createInvalidRequestError() = InvalidRequest(
            ErrorOccurrence(
                errorCode = ErrorCodes.OIDCredentialOffer.invalidRequestError(),
                logLevel = LogLevel.DYNATRACE,
            )
        )

        fun createInvalidGrantError() = InvalidGrant(
            ErrorOccurrence(
                errorCode = ErrorCodes.OIDCredentialOffer.invalidGrantError(),
                logLevel = LogLevel.DYNATRACE,
            )
        )

        fun createInvalidTxCodeError() = InvalidTxCode(
            ErrorOccurrence(
                errorCode = ErrorCodes.OIDCredentialOffer.invalidTxCodeError(),
                logLevel = LogLevel.DYNATRACE,
            )
        )

        fun createInvalidClientError() = InvalidClient(
            ErrorOccurrence(
                errorCode = ErrorCodes.OIDCredentialOffer.invalidClientError(),
                logLevel = LogLevel.DYNATRACE,
            )
        )

        fun createUnauthorizedClientError() = UnauthorizedClient(
            ErrorOccurrence(
                errorCode = ErrorCodes.OIDCredentialOffer.unauthorizedClientError(),
                logLevel = LogLevel.DYNATRACE,
            )
        )

        fun createUnauthorizedGrantTypeError() = UnauthorizedGrantType(
            ErrorOccurrence(
                errorCode = ErrorCodes.OIDCredentialOffer.unauthorizedGrantTypeError(),
                logLevel = LogLevel.DYNATRACE,
            )
        )

        fun createUseDPoPNonceError(nonce: String?) = UseDPoPNonce(
            nonce = nonce,
            errorOccurrence = ErrorOccurrence(
                errorCode = ErrorCodes.OIDCredentialOffer.useDPoPNonceError(),
                logLevel = LogLevel.DYNATRACE,
            )
        )

        fun createInvalidDPoPProofError() = InvalidDPoPProof(
            ErrorOccurrence(
                errorCode = ErrorCodes.OIDCredentialOffer.invalidDPoPProofError(),
                logLevel = LogLevel.DYNATRACE,
            )
        )

        fun createInvalidRequestBearerTokenError() = InvalidRequestBearerToken(
            ErrorOccurrence(
                errorCode = ErrorCodes.OIDCredentialOffer.invalidRequestBearerTokenError(),
                logLevel = LogLevel.DYNATRACE,
            )
        )

        fun createInvalidTokenError() = InvalidToken(
            ErrorOccurrence(
                errorCode = ErrorCodes.OIDCredentialOffer.invalidTokenError(),
                logLevel = LogLevel.DYNATRACE,
            )
        )

        fun createInsufficientScopeError() = InsufficientScope(
            ErrorOccurrence(
                errorCode = ErrorCodes.OIDCredentialOffer.insufficientScopeError(),
                logLevel = LogLevel.DYNATRACE,
            )
        )

        fun createInvalidCredentialRequestError() = InvalidCredentialRequest(
            ErrorOccurrence(
                errorCode = ErrorCodes.OIDCredentialOffer.invalidCredentialRequestError(),
                logLevel = LogLevel.DYNATRACE,
            )
        )

        fun createUnknownCredentialConfigurationError() = UnknownCredentialConfiguration(
            ErrorOccurrence(
                errorCode = ErrorCodes.OIDCredentialOffer.unknownCredentialConfigurationError(),
                logLevel = LogLevel.DYNATRACE,
            )
        )

        fun createUnknownCredentialIdentifierError() = UnknownCredentialIdentifier(
            ErrorOccurrence(
                errorCode = ErrorCodes.OIDCredentialOffer.unknownCredentialIdentifierError(),
                logLevel = LogLevel.DYNATRACE,
            )
        )

        fun createInvalidProofError() = InvalidProof(
            ErrorOccurrence(
                errorCode = ErrorCodes.OIDCredentialOffer.invalidProofError(),
                logLevel = LogLevel.DYNATRACE,
            )
        )

        fun createInvalidNonceError() = InvalidNonce(
            ErrorOccurrence(
                errorCode = ErrorCodes.OIDCredentialOffer.invalidNonceError(),
                logLevel = LogLevel.DYNATRACE,
            )
        )

        fun createInvalidEncryptionParametersError() = InvalidEncryptionParameters(
            ErrorOccurrence(
                errorCode = ErrorCodes.OIDCredentialOffer.invalidEncryptionParametersError(),
                logLevel = LogLevel.DYNATRACE,
            )
        )

        fun createCredentialRequestDeniedError() = CredentialRequestDenied(
            ErrorOccurrence(
                errorCode = ErrorCodes.OIDCredentialOffer.credentialRequestDeniedError(),
                logLevel = LogLevel.DYNATRACE,
            )
        )

        fun createInvalidTransactionIdError() = InvalidTransactionId(
            ErrorOccurrence(
                errorCode = ErrorCodes.OIDCredentialOffer.invalidTransactionIdError(),
                logLevel = LogLevel.DYNATRACE,
            )
        )

        fun createNetworkInfoError(throwable: Throwable? = null) = NetworkInfoError(
            ErrorOccurrence(
                errorCode = ErrorCodes.OIDCredentialOffer.networkError(),
                logLevel = LogLevel.DYNATRACE,
                throwable = throwable,
            )
        )

        fun createInvalidSignedMetadataError(throwable: Throwable?, details: String? = null) = invalidSignedMetadataError(
            errorCode = ErrorCodes.OIDCredentialOffer.invalidSignedMetadataError(),
            throwable = throwable,
            details = details,
        )

        fun createInvalidSignedMetadataContentTypeError() = invalidSignedMetadataError(
            errorCode = ErrorCodes.OIDCredentialOffer.invalidSignedMetadataContentTypeError(),
        )

        fun createCredentialIssuerMismatchError() = invalidSignedMetadataError(
            errorCode = ErrorCodes.OIDCredentialOffer.credentialIssuerMismatchError(),
        )

        fun createUnsupportedMetadataAlgorithmError(algorithm: String) = invalidSignedMetadataError(
            errorCode = ErrorCodes.OIDCredentialOffer.unsupportedMetadataAlgorithmError(),
            details = "Unsupported JWT algorithm: $algorithm",
        )

        fun createUnsupportedMetadataTypeError(type: String?) = invalidSignedMetadataError(
            errorCode = ErrorCodes.OIDCredentialOffer.unsupportedMetadataTypeError(),
            details = "Unsupported JWT type: $type",
        )

        fun createMissingMetadataIssuedAtError() = invalidSignedMetadataError(ErrorCodes.OIDCredentialOffer.missingMetadataIssuedAtError())

        fun createMissingMetadataSubjectError() = invalidSignedMetadataError(ErrorCodes.OIDCredentialOffer.missingMetadataSubjectError())

        fun createMetadataSubjectMismatchError(subject: String?, credentialIssuerIdentifier: String) = invalidSignedMetadataError(
            errorCode = ErrorCodes.OIDCredentialOffer.metadataSubjectMismatchError(),
            details = "sub ('$subject') is not matching credential issuer identifier ('$credentialIssuerIdentifier')",
        )

        fun createMissingMetadataKeyIdError() = ValidationError(
            ErrorOccurrence(
                errorCode = ErrorCodes.OIDCredentialOffer.missingMetadataKeyIdError(),
                logLevel = LogLevel.DYNATRACE,
            )
        )

        fun createMissingDeferredCredentialEndpointError() = MetadataMisconfiguration(
            ErrorOccurrence(
                errorCode = ErrorCodes.OIDCredentialOffer.missingDeferredCredentialEndpointError(),
                logLevel = LogLevel.DYNATRACE,
            )
        )

        private fun invalidSignedMetadataError(errorCode: ErrorCode, throwable: Throwable? = null, details: String? = null) =
            InvalidSignedMetadata(
                ErrorOccurrence(
                    errorCode = errorCode,
                    logLevel = LogLevel.DYNATRACE,
                    throwable = throwable,
                    details = details,
                )
            )
    }
}

sealed interface FetchIssuerCredentialInfoError : CredentialOfferError
sealed interface ValidateIssuerMetadataJwtError : CredentialOfferError
sealed interface FetchIssuerConfigurationError : CredentialOfferError
sealed interface FetchCredentialByConfigError : CredentialOfferError
internal sealed interface FetchVcSdJwtCredentialError : CredentialOfferError
sealed interface FetchNonceError : CredentialOfferError
sealed interface FetchAccessTokenError : CredentialOfferError
sealed interface CreateCredentialRequestError : CredentialOfferError
sealed interface CreateDPoPProofJwtError : CredentialOfferError
sealed interface GetVerifiableCredentialParamsError : CredentialOfferError
sealed interface FetchVerifiableCredentialError : CredentialOfferError
sealed interface FetchDeferredCredentialError : CredentialOfferError
sealed interface GetSignedMetadataDidError : CredentialOfferError
internal sealed interface DecodeCredentialPayloadError : CredentialOfferError
sealed interface ParseCredentialIssuerMetadataError : CredentialOfferError

internal fun FetchAccessTokenError.toFetchVerifiableCredentialError(): FetchVerifiableCredentialError = when (this) {
    is CredentialOfferError.InvalidClient -> mapTo(CredentialOfferError::InvalidClient)
    is CredentialOfferError.InvalidCredentialOffer -> mapTo(CredentialOfferError::InvalidCredentialOffer)
    is CredentialOfferError.InvalidDPoPProof -> mapTo(CredentialOfferError::InvalidDPoPProof)
    is CredentialOfferError.InvalidGrant -> mapTo(CredentialOfferError::InvalidGrant)
    is CredentialOfferError.InvalidTxCode -> mapTo(CredentialOfferError::InvalidTxCode)
    is CredentialOfferError.InvalidRequest -> mapTo(CredentialOfferError::InvalidRequest)
    is CredentialOfferError.UnauthorizedClient -> mapTo(CredentialOfferError::UnauthorizedClient)
    is CredentialOfferError.UnauthorizedGrantType -> mapTo(CredentialOfferError::UnauthorizedGrantType)
    is CredentialOfferError.UseDPoPNonce -> mapTo { CredentialOfferError.UseDPoPNonce(nonce = nonce, errorOccurrence = it) }
    is CredentialOfferError.NetworkInfoError -> mapTo(CredentialOfferError::NetworkInfoError)
    is CredentialOfferError.General -> mapTo(CredentialOfferError::General)
}

@Suppress("CyclomaticComplexMethod")
internal fun FetchVcSdJwtCredentialError.toFetchCredentialByConfigError(): FetchCredentialByConfigError = when (this) {
    is CredentialOfferError.IntegrityCheckFailed -> mapTo(CredentialOfferError::IntegrityCheckFailed)
    is CredentialOfferError.InvalidCredentialOffer -> mapTo(CredentialOfferError::InvalidCredentialOffer)
    is CredentialOfferError.NetworkInfoError -> mapTo(CredentialOfferError::NetworkInfoError)
    is CredentialOfferError.General -> mapTo(CredentialOfferError::General)
    is CredentialOfferError.UnsupportedCryptographicSuite -> mapTo(CredentialOfferError::UnsupportedCryptographicSuite)
    is CredentialOfferError.UnsupportedGrantType -> mapTo(CredentialOfferError::UnsupportedGrantType)
    is CredentialOfferError.UnsupportedProofType -> mapTo(CredentialOfferError::UnsupportedProofType)
    is CredentialOfferError.UnknownIssuer -> mapTo(CredentialOfferError::UnknownIssuer)
    is CredentialOfferError.UnsupportedKeyStorageSecurityLevel -> mapTo(CredentialOfferError::UnsupportedKeyStorageSecurityLevel)
    is CredentialOfferError.IncompatibleDeviceKeyStorage -> mapTo(CredentialOfferError::IncompatibleDeviceKeyStorage)
    is CredentialOfferError.MetadataMisconfiguration -> mapTo(CredentialOfferError::MetadataMisconfiguration)
    is CredentialOfferError.UnauthorizedClient -> mapTo(CredentialOfferError::UnauthorizedClient)
    is CredentialOfferError.UnauthorizedGrantType -> mapTo(CredentialOfferError::UnauthorizedGrantType)
    is CredentialOfferError.InvalidRequestBearerToken -> mapTo(CredentialOfferError::InvalidRequestBearerToken)
    is CredentialOfferError.InvalidToken -> mapTo(CredentialOfferError::InvalidToken)
    is CredentialOfferError.InsufficientScope -> mapTo(CredentialOfferError::InsufficientScope)
    is CredentialOfferError.InvalidRequest -> mapTo(CredentialOfferError::InvalidRequest)
    is CredentialOfferError.InvalidGrant -> mapTo(CredentialOfferError::InvalidGrant)
    is CredentialOfferError.InvalidTxCode -> mapTo(CredentialOfferError::InvalidTxCode)
    is CredentialOfferError.InvalidClient -> mapTo(CredentialOfferError::InvalidClient)
    is CredentialOfferError.InvalidDPoPProof -> mapTo(CredentialOfferError::InvalidDPoPProof)
    is CredentialOfferError.InvalidCredentialRequest -> mapTo(CredentialOfferError::InvalidCredentialRequest)
    is CredentialOfferError.UnknownCredentialConfiguration -> mapTo(CredentialOfferError::UnknownCredentialConfiguration)
    is CredentialOfferError.UnknownCredentialIdentifier -> mapTo(CredentialOfferError::UnknownCredentialIdentifier)
    is CredentialOfferError.InvalidProof -> mapTo(CredentialOfferError::InvalidProof)
    is CredentialOfferError.InvalidNonce -> mapTo(CredentialOfferError::InvalidNonce)
    is CredentialOfferError.InvalidEncryptionParameters -> mapTo(CredentialOfferError::InvalidEncryptionParameters)
    is CredentialOfferError.CredentialRequestDenied -> mapTo(CredentialOfferError::CredentialRequestDenied)
    is CredentialOfferError.UseDPoPNonce -> mapTo { CredentialOfferError.UseDPoPNonce(nonce = nonce, errorOccurrence = it) }
}

internal fun VerifyVcSdJwtSignatureError.toFetchVcSdJwtCredentialError(): FetchVcSdJwtCredentialError = when (this) {
    is VcSdJwtError.InvalidJwt,
    is VcSdJwtError.InvalidVcSdJwt,
    is VcSdJwtError.InvalidDid,
    is VcSdJwtError.DidDocumentDeactivated -> mapTo(CredentialOfferError::IntegrityCheckFailed)

    is VcSdJwtError.NetworkError -> mapTo(CredentialOfferError::NetworkInfoError)
    is VcSdJwtError.IssuerValidationFailed -> mapTo(CredentialOfferError::UnknownIssuer)
    is VcSdJwtError.General -> mapTo(CredentialOfferError::General)
}

internal fun VerifyVcSdJwtBatchConsistencyError.toFetchVcSdJwtCredentialError(): FetchVcSdJwtCredentialError = when (this) {
    is VcSdJwtError.BatchConsistencyValidationFailed -> mapTo(CredentialOfferError::IntegrityCheckFailed)
}

@Suppress("CyclomaticComplexMethod")
internal fun FetchVerifiableCredentialError.toFetchVcSdJwtCredentialError(): FetchVcSdJwtCredentialError = when (this) {
    is CredentialOfferError.InvalidCredentialOffer -> mapTo(CredentialOfferError::InvalidCredentialOffer)
    is CredentialOfferError.NetworkInfoError -> mapTo(CredentialOfferError::NetworkInfoError)
    is CredentialOfferError.General -> mapTo(CredentialOfferError::General)
    is CredentialOfferError.UnsupportedCryptographicSuite -> mapTo(CredentialOfferError::UnsupportedCryptographicSuite)
    is CredentialOfferError.UnsupportedGrantType -> mapTo(CredentialOfferError::UnsupportedGrantType)
    is CredentialOfferError.UnsupportedProofType -> mapTo(CredentialOfferError::UnsupportedProofType)
    is CredentialOfferError.UnsupportedKeyStorageSecurityLevel -> mapTo(CredentialOfferError::UnsupportedKeyStorageSecurityLevel)
    is CredentialOfferError.IncompatibleDeviceKeyStorage -> mapTo(CredentialOfferError::IncompatibleDeviceKeyStorage)
    is CredentialOfferError.MetadataMisconfiguration -> mapTo(CredentialOfferError::MetadataMisconfiguration)
    is CredentialOfferError.InvalidRequest -> mapTo(CredentialOfferError::InvalidRequest)
    is CredentialOfferError.UnauthorizedClient -> mapTo(CredentialOfferError::UnauthorizedClient)
    is CredentialOfferError.UnauthorizedGrantType -> mapTo(CredentialOfferError::UnauthorizedGrantType)
    is CredentialOfferError.InvalidRequestBearerToken -> mapTo(CredentialOfferError::InvalidRequestBearerToken)
    is CredentialOfferError.InvalidToken -> mapTo(CredentialOfferError::InvalidToken)
    is CredentialOfferError.InsufficientScope -> mapTo(CredentialOfferError::InsufficientScope)
    is CredentialOfferError.InvalidGrant -> mapTo(CredentialOfferError::InvalidGrant)
    is CredentialOfferError.InvalidTxCode -> mapTo(CredentialOfferError::InvalidTxCode)
    is CredentialOfferError.InvalidClient -> mapTo(CredentialOfferError::InvalidClient)
    is CredentialOfferError.InvalidDPoPProof -> mapTo(CredentialOfferError::InvalidDPoPProof)
    is CredentialOfferError.InvalidCredentialRequest -> mapTo(CredentialOfferError::InvalidCredentialRequest)
    is CredentialOfferError.UnknownCredentialConfiguration -> mapTo(CredentialOfferError::UnknownCredentialConfiguration)
    is CredentialOfferError.UnknownCredentialIdentifier -> mapTo(CredentialOfferError::UnknownCredentialIdentifier)
    is CredentialOfferError.InvalidProof -> mapTo(CredentialOfferError::InvalidProof)
    is CredentialOfferError.InvalidNonce -> mapTo(CredentialOfferError::InvalidNonce)
    is CredentialOfferError.InvalidEncryptionParameters -> mapTo(CredentialOfferError::InvalidEncryptionParameters)
    is CredentialOfferError.CredentialRequestDenied -> mapTo(CredentialOfferError::CredentialRequestDenied)
    is CredentialOfferError.UseDPoPNonce -> mapTo { CredentialOfferError.UseDPoPNonce(nonce = nonce, errorOccurrence = it) }
}

internal fun FetchIssuerCredentialInfoError.toGetVerifiableCredentialParamsError(): GetVerifiableCredentialParamsError = when (this) {
    is CredentialOfferError.InvalidSignedMetadata -> mapTo(CredentialOfferError::InvalidSignedMetadata)
    is CredentialOfferError.NetworkInfoError -> mapTo(CredentialOfferError::NetworkInfoError)
    is CredentialOfferError.General -> mapTo(CredentialOfferError::General)
}

internal fun JsonParsingError.toFetchIssuerCredentialInfoError(): FetchIssuerCredentialInfoError = when (this) {
    is JsonError.General -> mapTo(CredentialOfferError::General)
}

internal fun ValidateJwtError.toValidateIssuerMetadataJwtError(): ValidateIssuerMetadataJwtError = when (this) {
    is JwtError.DidDocumentDeactivated,
    is JwtError.IssuerValidationFailed,
    is JwtError.InvalidDid,
    is JwtError.InvalidJwt -> mapTo(CredentialOfferError::InvalidSignedMetadata)

    is JwtError.NetworkError -> mapTo(CredentialOfferError::NetworkInfoError)
    is JwtError.General -> mapTo(CredentialOfferError::General)
}

internal fun ValidateIssuerMetadataJwtError.toFetchIssuerCredentialInfoError(): FetchIssuerCredentialInfoError = when (this) {
    is CredentialOfferError.InvalidSignedMetadata -> mapTo(CredentialOfferError::InvalidSignedMetadata)
    is CredentialOfferError.NetworkInfoError -> mapTo(CredentialOfferError::NetworkInfoError)
    is CredentialOfferError.General -> mapTo(CredentialOfferError::General)
}

internal fun ValidateIssuerMetadataJwtError.toFetchIssuerConfigurationError(): FetchIssuerConfigurationError = when (this) {
    is CredentialOfferError.InvalidSignedMetadata -> mapTo(CredentialOfferError::InvalidSignedMetadata)
    is CredentialOfferError.NetworkInfoError -> mapTo(CredentialOfferError::NetworkInfoError)
    is CredentialOfferError.General -> mapTo(CredentialOfferError::General)
}

internal fun JsonParsingError.toFetchIssuerConfigurationError(): FetchIssuerConfigurationError = when (this) {
    is JsonError.General -> mapTo(CredentialOfferError::General)
}

internal fun FetchIssuerConfigurationError.toGetVerifiableCredentialParamsError(): GetVerifiableCredentialParamsError = when (this) {
    is CredentialOfferError.InvalidSignedMetadata -> mapTo(CredentialOfferError::InvalidSignedMetadata)
    is CredentialOfferError.NetworkInfoError -> mapTo(CredentialOfferError::NetworkInfoError)
    is CredentialOfferError.General -> mapTo(CredentialOfferError::General)
}

internal fun FetchNonceError.toFetchVerifiableCredentialError(): FetchVerifiableCredentialError = when (this) {
    is CredentialOfferError.NetworkInfoError -> mapTo(CredentialOfferError::NetworkInfoError)
    is CredentialOfferError.General -> mapTo(CredentialOfferError::General)
}

internal fun CreateJwkError.toFetchVerifiableCredentialError(): FetchVerifiableCredentialError = when (this) {
    is JwkError.UnsupportedCryptographicSuite -> mapTo(CredentialOfferError::UnsupportedCryptographicSuite)
    is JwkError.General -> mapTo(CredentialOfferError::General)
}

internal fun CreateJwkError.toCreateDPoPProofJwtError(): CreateDPoPProofJwtError = when (this) {
    is JwkError.UnsupportedCryptographicSuite -> mapTo(CredentialOfferError::UnsupportedCryptographicSuite)
    is JwkError.General -> mapTo(CredentialOfferError::General)
}

fun CreateDPoPProofJwtError.toFetchVerifiableCredentialError(): FetchVerifiableCredentialError = when (this) {
    is CredentialOfferError.UnsupportedCryptographicSuite -> mapTo(CredentialOfferError::UnsupportedCryptographicSuite)
    is CredentialOfferError.General -> mapTo(CredentialOfferError::General)
}

internal fun JsonParsingError.toCreateCredentialRequestError(): CreateCredentialRequestError = when (this) {
    is JsonError.General -> mapTo(CredentialOfferError::General)
}

internal fun CreateCredentialRequestError.toFetchVerifiableCredentialError(): FetchVerifiableCredentialError = when (this) {
    is CredentialOfferError.ValidationError,
    is CredentialOfferError.General -> mapTo(CredentialOfferError::General)
}

internal fun DecryptJWEError.toDecodeCredentialPayloadError(): DecodeCredentialPayloadError = when (this) {
    is JWEError.General,
    is JWEError.PayloadSizeExceeded,
    is JWEError.UnsupportedHeader -> mapTo(CredentialOfferError::General)
}

internal fun JsonParsingError.toDecodeCredentialPayloadError(): DecodeCredentialPayloadError = when (this) {
    is JsonError.General -> mapTo(CredentialOfferError::General)
}

internal fun DecodeCredentialPayloadError.toFetchVerifiableCredentialError(): FetchVerifiableCredentialError = when (this) {
    is CredentialOfferError.ValidationError,
    is CredentialOfferError.General -> mapTo(CredentialOfferError::General)
}

internal fun DecodeCredentialPayloadError.toFetchDeferredCredentialError(): FetchDeferredCredentialError = when (this) {
    is CredentialOfferError.ValidationError,
    is CredentialOfferError.General -> mapTo(CredentialOfferError::General)
}

internal fun CreateJWEError.toCreateCredentialRequestError(): CreateCredentialRequestError = when (this) {
    is JWEError.General -> mapTo(CredentialOfferError::General)
}

internal fun JsonParsingError.toParseCredentialIssuerMetadataError(): ParseCredentialIssuerMetadataError = when (this) {
    is JsonError.General -> mapTo(CredentialOfferError::General)
}

internal fun Throwable.toParseCredentialIssuerMetadataError(): ParseCredentialIssuerMetadataError =
    CredentialOfferError.createGeneralError(throwable = this)

internal fun Throwable.toGeneralError(): CredentialOfferError.General =
    CredentialOfferError.createGeneralError(this)

internal fun Throwable.toFetchNonceError(): FetchNonceError = when (this) {
    is IOException -> CredentialOfferError.createNetworkInfoError(this)
    else -> CredentialOfferError.createGeneralError(this)
}

internal fun Throwable.toFetchIssuerConfigurationError(): FetchIssuerConfigurationError = when (this) {
    is IOException -> CredentialOfferError.createNetworkInfoError(this)
    else -> CredentialOfferError.createGeneralError(this)
}

internal fun Throwable.toFetchIssuerCredentialInfoError(details: String): FetchIssuerCredentialInfoError {
    return when (this) {
        is IOException -> CredentialOfferError.createNetworkInfoError(this)
        else -> CredentialOfferError.createGeneralError(throwable = this, details = details)
    }
}
