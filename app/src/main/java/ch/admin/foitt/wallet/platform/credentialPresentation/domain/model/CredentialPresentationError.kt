@file:Suppress("TooManyFunctions")

package ch.admin.foitt.wallet.platform.credentialPresentation.domain.model

import ch.admin.foitt.errorhandling.domain.model.AppError
import ch.admin.foitt.errorhandling.domain.model.ErrorCode
import ch.admin.foitt.errorhandling.domain.model.ErrorCodes
import ch.admin.foitt.errorhandling.domain.model.ErrorOccurrence
import ch.admin.foitt.errorhandling.domain.model.LogLevel
import ch.admin.foitt.errorhandling.domain.model.mapTo
import ch.admin.foitt.openid4vc.domain.model.vcSdJwt.VcSdJwtError
import ch.admin.foitt.openid4vc.domain.model.vcSdJwt.VerifyRequestObjectSignatureError
import ch.admin.foitt.wallet.platform.credentialPresentation.domain.model.CredentialPresentationError.General
import ch.admin.foitt.wallet.platform.ssi.domain.model.CredentialWithKeyBindingRepositoryError
import ch.admin.foitt.wallet.platform.ssi.domain.model.SsiError
import ch.admin.foitt.wallet.platform.ssi.domain.model.VerifiableCredentialRepositoryError
import ch.admin.foitt.wallet.platform.trustRegistry.domain.model.TrustRegistryError
import ch.admin.foitt.wallet.platform.trustRegistry.domain.model.ValidateIdentityTrustStatementError
import ch.admin.foitt.wallet.platform.trustRegistry.domain.model.ValidateVqPsError
import ch.admin.foitt.wallet.platform.utils.JsonError
import ch.admin.foitt.wallet.platform.utils.JsonParsingError

interface CredentialPresentationError : AppError {
    data class InvalidUri(override val errorOccurrence: ErrorOccurrence) : ValidateRedirectUriError

    // https://openid.net/specs/openid-4-verifiable-presentations-1_0.html#section-8.5
    data class InvalidRequest(
        val responseUri: String?,
        val state: String?,
        override val errorOccurrence: ErrorOccurrence,
    ) : ProcessPresentationRequestError,
        ValidatePresentationRequestError

    data class InvalidClient(
        val responseUri: String,
        val state: String?,
        override val errorOccurrence: ErrorOccurrence,
    ) : ProcessPresentationRequestError,
        ValidatePresentationRequestError

    data class InvalidTransactionData(
        val responseUri: String?,
        val state: String?,
        override val errorOccurrence: ErrorOccurrence,
    ) : ProcessPresentationRequestError,
        ValidatePresentationRequestError

    data class EmptyWallet(
        val responseUri: String?,
        val state: String?,
        override val errorOccurrence: ErrorOccurrence,
    ) : ProcessPresentationRequestError

    data class NoCompatibleCredential(
        val responseUri: String?,
        val state: String?,
        override val errorOccurrence: ErrorOccurrence,
    ) : ProcessPresentationRequestError

    data class UnverifiedVerifier(
        val responseUri: String?,
        val state: String?,
        override val errorOccurrence: ErrorOccurrence,
    ) : ValidatePresentationRequestError

    data class UnknownRegistry(
        val responseUri: String?,
        val state: String?,
        override val errorOccurrence: ErrorOccurrence,
    ) : ValidatePresentationRequestError

    data class UnknownVerifier(
        override val errorOccurrence: ErrorOccurrence
    ) : ValidatePresentationRequestError, ProcessPresentationRequestError

    data class NetworkError(
        override val errorOccurrence: ErrorOccurrence
    ) : ValidatePresentationRequestError, ProcessPresentationRequestError

    data class MissingResponseUri(override val errorOccurrence: ErrorOccurrence) : ValidatePresentationRequestError

    data class General(override val errorOccurrence: ErrorOccurrence) :
        ProcessPresentationRequestError,
        GetCompatibleCredentialsError,
        GetPresentationPathsError,
        ValidatePresentationRequestError

    companion object {
        fun createInvalidUriError() = InvalidUri(
            ErrorOccurrence(
                errorCode = ErrorCodes.CredentialPresentation.invalidUriError(),
                logLevel = LogLevel.DYNATRACE,
            )
        )

        fun createMissingResponseUriError() = MissingResponseUri(
            ErrorOccurrence(
                errorCode = ErrorCodes.CredentialPresentation.missingResponseUriError(),
                logLevel = LogLevel.DYNATRACE,
            )
        )

        fun createGeneralError(throwable: Throwable?) = General(
            ErrorOccurrence(
                errorCode = ErrorCodes.CredentialPresentation.generalError(),
                logLevel = LogLevel.DYNATRACE,
                throwable = throwable,
            )
        )

        fun createUnsupportedAlgorithmError(responseUri: String?, state: String?) = invalidRequestError(
            errorCode = ErrorCodes.CredentialPresentation.unsupportedAlgorithmError(),
            responseUri = responseUri,
            state = state,
        )

        fun createMissingKeyIdError(responseUri: String?, state: String?) = invalidRequestError(
            errorCode = ErrorCodes.CredentialPresentation.missingKeyIdError(),
            responseUri = responseUri,
            state = state,
        )

        fun createInvalidJwtValidityError(responseUri: String?, state: String?) = invalidRequestError(
            errorCode = ErrorCodes.CredentialPresentation.invalidJwtValidityError(),
            responseUri = responseUri,
            state = state,
        )

        fun createInvalidAudienceError(responseUri: String?, state: String?, throwable: Throwable) = invalidRequestError(
            errorCode = ErrorCodes.CredentialPresentation.invalidAudienceError(),
            responseUri = responseUri,
            state = state,
            throwable = throwable,
        )

        fun createInvalidJwtTypeError(responseUri: String?, state: String?) = invalidRequestError(
            errorCode = ErrorCodes.CredentialPresentation.invalidJwtTypeError(),
            responseUri = responseUri,
            state = state,
        )

        fun createInvalidClientIdentifierError(responseUri: String?, state: String?) = invalidRequestError(
            errorCode = ErrorCodes.CredentialPresentation.invalidClientIdentifierError(),
            responseUri = responseUri,
            state = state,
        )

        fun createInvalidAuthorizationRequestError(responseUri: String?, state: String?) = invalidRequestError(
            errorCode = ErrorCodes.CredentialPresentation.invalidAuthorizationRequestError(),
            responseUri = responseUri,
            state = state,
        )

        fun createMissingOriginError(responseUri: String?, state: String?) = invalidRequestError(
            errorCode = ErrorCodes.CredentialPresentation.missingOriginError(),
            responseUri = responseUri,
            state = state,
        )

        fun createMissingExpectedOriginsError(responseUri: String?, state: String?) = invalidRequestError(
            errorCode = ErrorCodes.CredentialPresentation.missingExpectedOriginsError(),
            responseUri = responseUri,
            state = state,
        )

        fun createUntrustedOriginError(responseUri: String?, state: String?) = invalidRequestError(
            errorCode = ErrorCodes.CredentialPresentation.untrustedOriginError(),
            responseUri = responseUri,
            state = state,
        )

        fun createMissingDcqlQueryError(responseUri: String?, state: String?) = invalidRequestError(
            errorCode = ErrorCodes.CredentialPresentation.missingDcqlQueryError(),
            responseUri = responseUri,
            state = state,
        )

        fun createVerifiedAndUnverifiedDcqlQueryError(responseUri: String?, state: String?) = invalidRequestError(
            errorCode = ErrorCodes.CredentialPresentation.verifiedAndUnverifiedDcqlQueryError(),
            responseUri = responseUri,
            state = state,
        )

        fun createEmptyClaimsError(responseUri: String?, state: String?) = invalidRequestError(
            errorCode = ErrorCodes.CredentialPresentation.emptyClaimsError(),
            responseUri = responseUri,
            state = state,
        )

        fun createMissingStateError(responseUri: String?, state: String?) = invalidRequestError(
            errorCode = ErrorCodes.CredentialPresentation.missingStateError(),
            responseUri = responseUri,
            state = state,
        )

        fun createMissingVqPsError(responseUri: String?, state: String?) = invalidRequestError(
            errorCode = ErrorCodes.CredentialPresentation.missingVqPsError(),
            responseUri = responseUri,
            state = state,
        )

        fun createMissingIdTSError(responseUri: String?, state: String?) = invalidRequestError(
            errorCode = ErrorCodes.CredentialPresentation.missingIdTSError(),
            responseUri = responseUri,
            state = state,
        )

        fun createScopeMismatchError(responseUri: String?, state: String?) = invalidRequestError(
            errorCode = ErrorCodes.CredentialPresentation.scopeMismatchError(),
            responseUri = responseUri,
            state = state,
        )

        fun createUnknownRegistryError(responseUri: String?, state: String?) = UnknownRegistry(
            responseUri = responseUri,
            state = state,
            errorOccurrence = ErrorOccurrence(
                errorCode = ErrorCodes.CredentialPresentation.unknownRegistryError(),
                logLevel = LogLevel.DYNATRACE,
            )
        )

        fun createNoCompatibleCredentialError(responseUri: String?, state: String?) = NoCompatibleCredential(
            responseUri = responseUri,
            state = state,
            errorOccurrence = ErrorOccurrence(
                errorCode = ErrorCodes.CredentialPresentation.noCompatibleCredentialError(),
                // do not log to dynatrace, this is an expected user state
                logLevel = LogLevel.DEBUG,
            )
        )

        fun createEmptyWalletError(responseUri: String?, state: String?) = EmptyWallet(
            responseUri = responseUri,
            state = state,
            errorOccurrence = ErrorOccurrence(
                errorCode = ErrorCodes.CredentialPresentation.emptyWalletError(),
                // do not log to dynatrace, this is an expected user state
                logLevel = LogLevel.DEBUG,
            )
        )

        fun createInvalidTransactionDataError(responseUri: String?, state: String?) = InvalidTransactionData(
            responseUri = responseUri,
            state = state,
            errorOccurrence = ErrorOccurrence(
                errorCode = ErrorCodes.CredentialPresentation.invalidTransactionDataError(),
                logLevel = LogLevel.DYNATRACE,
            )
        )

        private fun invalidRequestError(errorCode: ErrorCode, responseUri: String?, state: String?, throwable: Throwable? = null) =
            InvalidRequest(
                responseUri = responseUri,
                state = state,
                errorOccurrence = ErrorOccurrence(
                    errorCode = errorCode,
                    logLevel = LogLevel.DYNATRACE,
                    throwable = throwable,
                )
            )
    }
}

sealed interface ProcessPresentationRequestError : CredentialPresentationError
sealed interface ValidatePresentationRequestError : CredentialPresentationError
sealed interface GetCompatibleCredentialsError : CredentialPresentationError
sealed interface GetPresentationPathsError : CredentialPresentationError
sealed interface ValidateRedirectUriError : CredentialPresentationError

internal fun ValidatePresentationRequestError.toProximityEngagementError(): ProximityEngagementError = when (this) {
    is CredentialPresentationError.NetworkError -> mapTo(ProximityEngagementError::Disconnected)
    else -> mapTo(ProximityEngagementError::General)
}

internal fun ProcessPresentationRequestError.toProximityEngagementError(): ProximityEngagementError = when (this) {
    is CredentialPresentationError.NetworkError -> mapTo(ProximityEngagementError::Disconnected)
    is CredentialPresentationError.EmptyWallet,
    is CredentialPresentationError.NoCompatibleCredential -> mapTo(ProximityEngagementError::NoCompatibleCredential)

    else -> mapTo(ProximityEngagementError::General)
}

internal fun VerifiableCredentialRepositoryError.toProcessPresentationRequestError(): ProcessPresentationRequestError = when (this) {
    is SsiError.General -> mapTo(CredentialPresentationError::General)
}

internal fun GetCompatibleCredentialsError.toProcessPresentationRequestError(): ProcessPresentationRequestError = when (this) {
    is General -> mapTo(::General)
}

internal fun CredentialWithKeyBindingRepositoryError.toGetCompatibleCredentialsError(): GetCompatibleCredentialsError = when (this) {
    is SsiError.General -> mapTo(CredentialPresentationError::General)
}

internal fun VerifyRequestObjectSignatureError.toValidatePresentationRequestError(
    responseUri: String?,
    state: String?,
): ValidatePresentationRequestError = when (this) {
    is VcSdJwtError.InvalidDid,
    is VcSdJwtError.InvalidJwt,
    is VcSdJwtError.DidDocumentDeactivated,
    is VcSdJwtError.InvalidRequestObject,
    is VcSdJwtError.ValidationError,
    is VcSdJwtError.General -> mapTo(responseUri = responseUri, state = state, factory = CredentialPresentationError::InvalidRequest)
    is VcSdJwtError.UnverifiedVerifier -> mapTo(
        responseUri = responseUri,
        state = state,
        factory = CredentialPresentationError::UnverifiedVerifier,
    )
    is VcSdJwtError.IssuerValidationFailed -> mapTo(CredentialPresentationError::UnknownVerifier)
    is VcSdJwtError.NetworkError -> mapTo(CredentialPresentationError::NetworkError)
}

internal fun JsonParsingError.toValidatePresentationRequestError(): ValidatePresentationRequestError = when (this) {
    is JsonError.General -> mapTo(CredentialPresentationError::General)
}

internal fun ValidateVqPsError.toValidatePresentationRequestError(
    responseUri: String?,
    state: String?,
): ValidatePresentationRequestError = when (this) {
    is TrustRegistryError.UnknownRegistry -> mapTo(
        responseUri = responseUri,
        state = state,
        factory = CredentialPresentationError::UnknownRegistry,
    )
    is TrustRegistryError.ValidationError,
    is TrustRegistryError.General -> mapTo(CredentialPresentationError::General)
}

internal fun ValidateIdentityTrustStatementError.toValidatePresentationRequestError(
    responseUri: String?,
    state: String?,
): ValidatePresentationRequestError = when (this) {
    is TrustRegistryError.UnknownRegistry -> mapTo(
        responseUri = responseUri,
        state = state,
        factory = CredentialPresentationError::UnknownRegistry,
    )
    is TrustRegistryError.ValidationError,
    is TrustRegistryError.General -> mapTo(
        responseUri = responseUri,
        state = state,
        factory = CredentialPresentationError::UnverifiedVerifier,
    )
}
