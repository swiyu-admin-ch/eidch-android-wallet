@file:Suppress("TooManyFunctions")

package ch.admin.foitt.wallet.platform.credentialStatus.domain.model

import ch.admin.foitt.errorhandling.domain.model.AppError
import ch.admin.foitt.errorhandling.domain.model.ErrorCode
import ch.admin.foitt.errorhandling.domain.model.ErrorCodes
import ch.admin.foitt.errorhandling.domain.model.ErrorOccurrence
import ch.admin.foitt.errorhandling.domain.model.LogLevel
import ch.admin.foitt.errorhandling.domain.model.mapTo
import ch.admin.foitt.openid4vc.domain.model.jwt.JwtError
import ch.admin.foitt.openid4vc.domain.model.jwt.ValidateJwtError
import ch.admin.foitt.wallet.platform.credential.domain.model.CredentialError
import ch.admin.foitt.wallet.platform.credential.domain.model.GetAllAnyCredentialsByCredentialIdError
import ch.admin.foitt.wallet.platform.ssi.domain.model.BundleItemRepositoryError
import ch.admin.foitt.wallet.platform.ssi.domain.model.SsiError
import ch.admin.foitt.wallet.platform.utils.JsonError
import ch.admin.foitt.wallet.platform.utils.JsonParsingError
import java.io.IOException

interface CredentialStatusError : AppError {
    data class UnknownRegistry(override val errorOccurrence: ErrorOccurrence) :
        UpdateCredentialStatusError,
        FetchCredentialStatusError,
        FetchStatusFromTokenStatusListError,
        ValidateTokenStatusListError

    data class NetworkError(override val errorOccurrence: ErrorOccurrence) :
        UpdateCredentialStatusError,
        FetchCredentialStatusError,
        FetchStatusFromTokenStatusListError,
        ValidateTokenStatusListError

    data class InvalidJwt(override val errorOccurrence: ErrorOccurrence) : ValidateTokenStatusListError
    data class DidDocumentDeactivated(override val errorOccurrence: ErrorOccurrence) : ValidateTokenStatusListError

    data class General(override val errorOccurrence: ErrorOccurrence) :
        UpdateCredentialStatusError,
        FetchCredentialStatusError,
        FetchStatusFromTokenStatusListError,
        ValidateTokenStatusListError,
        ParseTokenStatusStatusListError

    companion object {
        fun createUnknownRegistryError(throwable: Throwable? = null) = UnknownRegistry(
            ErrorOccurrence(
                errorCode = ErrorCodes.CredentialStatus.unknownRegistryError(),
                logLevel = LogLevel.DYNATRACE,
                throwable = throwable,
            )
        )

        fun createNetworkErrorError(throwable: Throwable?) = NetworkError(
            ErrorOccurrence(
                errorCode = ErrorCodes.CredentialStatus.networkError(),
                logLevel = LogLevel.DYNATRACE,
                throwable = throwable,
            )
        )

        fun createMissingKeyIdError() = invalidJwtError(ErrorCodes.CredentialStatus.missingKeyIdError())

        fun createInvalidTypeError() = invalidJwtError(ErrorCodes.CredentialStatus.invalidTypeError())

        fun createMissingIssuedAtError() = invalidJwtError(ErrorCodes.CredentialStatus.missingIssuedAtError())

        fun createSubjectMismatchError() = invalidJwtError(ErrorCodes.CredentialStatus.subjectMismatchError())

        fun createIssuerMismatchError() = invalidJwtError(ErrorCodes.CredentialStatus.issuerMismatchError())

        fun createGeneralError(throwable: Throwable?, details: String? = null) = General(
            ErrorOccurrence(
                errorCode = ErrorCodes.CredentialStatus.generalError(),
                logLevel = LogLevel.DYNATRACE,
                throwable = throwable,
                details = details,
            )
        )

        private fun invalidJwtError(errorCode: ErrorCode) = InvalidJwt(
            ErrorOccurrence(
                errorCode = errorCode,
                logLevel = LogLevel.DYNATRACE,
            )
        )
    }
}

sealed interface UpdateCredentialStatusError : CredentialStatusError
sealed interface FetchCredentialStatusError : CredentialStatusError
sealed interface FetchStatusFromTokenStatusListError : CredentialStatusError
sealed interface ValidateTokenStatusListError : CredentialStatusError
sealed interface ParseTokenStatusStatusListError : CredentialStatusError

internal fun FetchCredentialStatusError.toUpdateCredentialStatusError(): UpdateCredentialStatusError = when (this) {
    is CredentialStatusError.UnknownRegistry -> mapTo(CredentialStatusError::UnknownRegistry)
    is CredentialStatusError.NetworkError -> mapTo(CredentialStatusError::NetworkError)
    is CredentialStatusError.General -> mapTo(CredentialStatusError::General)
}

internal fun BundleItemRepositoryError.toUpdateCredentialStatusError(): UpdateCredentialStatusError = when (this) {
    is SsiError.General -> mapTo(CredentialStatusError::General)
}

internal fun GetAllAnyCredentialsByCredentialIdError.toUpdateCredentialStatusError(): UpdateCredentialStatusError = when (this) {
    is CredentialError.General -> mapTo(CredentialStatusError::General)
}

internal fun FetchStatusFromTokenStatusListError.toFetchCredentialStatusError(): FetchCredentialStatusError = when (this) {
    is CredentialStatusError.UnknownRegistry -> mapTo(CredentialStatusError::UnknownRegistry)
    is CredentialStatusError.NetworkError -> mapTo(CredentialStatusError::NetworkError)
    is CredentialStatusError.General -> mapTo(CredentialStatusError::General)
}

internal fun ParseTokenStatusStatusListError.toFetchStatusFromParseTokenStatusListError(): FetchStatusFromTokenStatusListError =
    when (this) {
        is CredentialStatusError.General -> mapTo(CredentialStatusError::General)
    }

internal fun Throwable.toFetchStatusFromTokenStatusListError(details: String): FetchStatusFromTokenStatusListError {
    return when (this) {
        is IOException -> CredentialStatusError.createNetworkErrorError(this)
        else -> CredentialStatusError.createGeneralError(throwable = this, details = details)
    }
}

internal fun ValidateTokenStatusListError.toFetchStatusFromTokenStatusListError(): FetchStatusFromTokenStatusListError = when (this) {
    is CredentialStatusError.UnknownRegistry -> mapTo(CredentialStatusError::UnknownRegistry)
    is CredentialStatusError.NetworkError -> mapTo(CredentialStatusError::NetworkError)
    is CredentialStatusError.InvalidJwt,
    is CredentialStatusError.DidDocumentDeactivated,
    is CredentialStatusError.General -> mapTo(CredentialStatusError::General)
}

internal fun JsonParsingError.toValidateTokenStatusListError(): ValidateTokenStatusListError = when (this) {
    is JsonError.General -> mapTo(CredentialStatusError::General)
}

internal fun Throwable.toValidateTokenStatusListError(details: String): ValidateTokenStatusListError {
    return CredentialStatusError.createGeneralError(throwable = this, details = details)
}

internal fun Throwable.toParseTokenStatusListError(details: String): ParseTokenStatusStatusListError {
    return CredentialStatusError.createGeneralError(throwable = this, details = details)
}

internal fun Throwable.toUpdateCredentialStatusError(details: String): UpdateCredentialStatusError {
    return CredentialStatusError.createGeneralError(throwable = this, details = details)
}

fun ValidateJwtError.toValidateTokenStatusListError(): ValidateTokenStatusListError = when (this) {
    is JwtError.DidDocumentDeactivated -> mapTo(CredentialStatusError::DidDocumentDeactivated)
    is JwtError.NetworkError -> mapTo(CredentialStatusError::NetworkError)
    is JwtError.InvalidJwt -> mapTo(CredentialStatusError::InvalidJwt)
    is JwtError.InvalidDid,
    is JwtError.IssuerValidationFailed,
    is JwtError.General -> mapTo(CredentialStatusError::General)
}
