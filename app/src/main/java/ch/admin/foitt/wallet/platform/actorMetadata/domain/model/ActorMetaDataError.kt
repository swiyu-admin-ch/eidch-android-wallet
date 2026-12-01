@file:Suppress("TooManyFunctions")

package ch.admin.foitt.wallet.platform.actorMetadata.domain.model

import ch.admin.foitt.errorhandling.domain.model.AppError
import ch.admin.foitt.errorhandling.domain.model.ErrorCodes
import ch.admin.foitt.errorhandling.domain.model.ErrorOccurrence
import ch.admin.foitt.errorhandling.domain.model.LogLevel
import ch.admin.foitt.errorhandling.domain.model.mapTo
import ch.admin.foitt.wallet.platform.credential.domain.model.CredentialError
import ch.admin.foitt.wallet.platform.credential.domain.model.FetchTrustForIssuanceError
import ch.admin.foitt.wallet.platform.credential.domain.model.GetAllAnyCredentialsByCredentialIdError
import ch.admin.foitt.wallet.platform.credential.domain.model.GetIssuerDisplayError
import ch.admin.foitt.wallet.platform.ssi.domain.model.CredentialRepositoryError
import ch.admin.foitt.wallet.platform.ssi.domain.model.RawCredentialDataRepositoryError
import ch.admin.foitt.wallet.platform.ssi.domain.model.SsiError
import ch.admin.foitt.wallet.platform.trustRegistry.domain.model.TrustRegistryError
import ch.admin.foitt.wallet.platform.trustRegistry.domain.model.ValidateIdentityTrustStatementError
import ch.admin.foitt.wallet.platform.utils.JsonError
import ch.admin.foitt.wallet.platform.utils.JsonParsingError

interface ActorMetaDataError : AppError {
    data class UnverifiedIssuer(override val errorOccurrence: ErrorOccurrence) :
        FetchAndCacheIssuerDisplayDataError

    data class UnverifiedVerifier(
        val responseUri: String?,
        val state: String?,
        override val errorOccurrence: ErrorOccurrence,
    ) : FetchTrustForVerificationError,
        FetchAndCacheVerifierDisplayDataError

    data class UnauthorizedIssuance(override val errorOccurrence: ErrorOccurrence) :
        FetchAndCacheIssuerDisplayDataError

    data class UnknownRegistry(
        val responseUri: String?,
        val state: String?,
        override val errorOccurrence: ErrorOccurrence,
    ) : FetchAndCacheIssuerDisplayDataError,
        FetchTrustForVerificationError,
        FetchAndCacheVerifierDisplayDataError

    data class General(override val errorOccurrence: ErrorOccurrence) :
        FetchAndCacheIssuerDisplayDataError,
        FetchAndCacheVerifierDisplayDataError,
        FetchTrustForVerificationError

    companion object {
        fun createIssuerCredentialConfigurationMissingError() = General(
            ErrorOccurrence(
                errorCode = ErrorCodes.ActorMetaData.issuerCredentialConfigurationMissingError(),
                logLevel = LogLevel.DYNATRACE,
            )
        )

        fun createGeneralError(throwable: Throwable?) = General(
            ErrorOccurrence(
                errorCode = ErrorCodes.ActorMetaData.generalError(),
                logLevel = LogLevel.DYNATRACE,
                throwable = throwable,
            )
        )
    }
}

sealed interface FetchTrustForVerificationError : ActorMetaDataError
sealed interface FetchAndCacheIssuerDisplayDataError : ActorMetaDataError
sealed interface FetchAndCacheVerifierDisplayDataError : ActorMetaDataError

fun ValidateIdentityTrustStatementError.toFetchTrustForVerificationError(
    responseUri: String?,
    state: String?,
): FetchTrustForVerificationError = when (this) {
    is TrustRegistryError.UnknownRegistry -> mapTo(responseUri = responseUri, state = state, factory = ActorMetaDataError::UnknownRegistry)
    is TrustRegistryError.ValidationError,
    is TrustRegistryError.General -> mapTo(responseUri = responseUri, state = state, factory = ActorMetaDataError::UnverifiedVerifier)
}

fun FetchTrustForVerificationError.toFetchAndCacheVerifierDisplayDataError(): FetchAndCacheVerifierDisplayDataError = when (this) {
    is ActorMetaDataError.UnverifiedVerifier -> mapTo(
        responseUri = responseUri,
        state = state,
        factory = ActorMetaDataError::UnverifiedVerifier,
    )
    is ActorMetaDataError.UnknownRegistry -> mapTo(responseUri = responseUri, state = state, factory = ActorMetaDataError::UnknownRegistry)
    is ActorMetaDataError.General -> mapTo(ActorMetaDataError::General)
}

fun GetAllAnyCredentialsByCredentialIdError.toFetchAndCacheIssuerDisplayDataError(): FetchAndCacheIssuerDisplayDataError = when (this) {
    is CredentialError.General -> mapTo(ActorMetaDataError::General)
}

fun RawCredentialDataRepositoryError.toFetchAndCacheIssuerDisplayDataError(): FetchAndCacheIssuerDisplayDataError = when (this) {
    is SsiError.General -> mapTo(ActorMetaDataError::General)
}

fun CredentialRepositoryError.toFetchAndCacheIssuerDisplayDataError(): FetchAndCacheIssuerDisplayDataError = when (this) {
    is SsiError.General -> mapTo(ActorMetaDataError::General)
}

fun ValidateIdentityTrustStatementError.toFetchAndCacheIssuerDisplayDataError(): FetchAndCacheIssuerDisplayDataError = when (this) {
    is TrustRegistryError.ValidationError,
    is TrustRegistryError.General -> mapTo(ActorMetaDataError::UnverifiedIssuer)
    is TrustRegistryError.UnknownRegistry -> mapTo(responseUri = null, state = null, factory = ActorMetaDataError::UnknownRegistry)
}

fun JsonParsingError.toFetchAndCacheIssuerDisplayDataError(): FetchAndCacheIssuerDisplayDataError = when (this) {
    is JsonError.General -> mapTo(ActorMetaDataError::General)
}

fun GetIssuerDisplayError.toFetchAndCacheIssuerDisplayDataError(): FetchAndCacheIssuerDisplayDataError = when (this) {
    is CredentialError.General,
    is CredentialError.InvalidIssuerCredentialInfo -> mapTo(ActorMetaDataError::General)
}

fun FetchTrustForIssuanceError.toFetchAndCacheIssuerDisplayDataError(): FetchAndCacheIssuerDisplayDataError = when (this) {
    is CredentialError.UnverifiedIssuer -> mapTo(ActorMetaDataError::UnverifiedIssuer)
    is CredentialError.UnauthorizedIssuance -> mapTo(ActorMetaDataError::UnauthorizedIssuance)
    is CredentialError.UnknownRegistry -> mapTo(responseUri = null, state = null, factory = ActorMetaDataError::UnknownRegistry)
    is CredentialError.General -> mapTo(ActorMetaDataError::General)
}
