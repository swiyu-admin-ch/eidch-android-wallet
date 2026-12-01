@file:Suppress("TooManyFunctions")

package ch.admin.foitt.wallet.platform.trustRegistry.domain.model

import ch.admin.foitt.errorhandling.domain.model.AppError
import ch.admin.foitt.errorhandling.domain.model.ErrorCodes
import ch.admin.foitt.errorhandling.domain.model.ErrorOccurrence
import ch.admin.foitt.errorhandling.domain.model.LogLevel
import ch.admin.foitt.errorhandling.domain.model.mapTo
import ch.admin.foitt.openid4vc.domain.model.jwt.JwtError
import ch.admin.foitt.openid4vc.domain.model.jwt.ValidateJwtError
import ch.admin.foitt.wallet.platform.credentialStatus.domain.model.CredentialStatusError
import ch.admin.foitt.wallet.platform.credentialStatus.domain.model.FetchCredentialStatusError
import ch.admin.foitt.wallet.platform.database.domain.model.CredentialStatus
import ch.admin.foitt.wallet.platform.utils.JsonError
import ch.admin.foitt.wallet.platform.utils.JsonParsingError

interface TrustRegistryError : AppError {
    data class UnknownRegistry(override val errorOccurrence: ErrorOccurrence) :
        ValidateTrustStatementError,
        ValidateTrustStatementStatusError,
        ValidateIdentityTrustStatementError,
        ProcessProtectedIssuanceTrustListStatementError,
        ValidateProtectedIssuanceTrustListStatementError,
        ValidateNonComplianceTrustListStatementError,
        ProcessProtectedIssuanceAuthorizationTrustStatementError,
        ValidateProtectedIssuanceAuthorizationTrustStatementError,
        ProcessVerificationAuthorizationTrustStatementError,
        ValidateVerificationAuthorizationTrustStatementError,
        IsTrustedDidError,
        ValidateVqPsError

    data class ValidationError(override val errorOccurrence: ErrorOccurrence) :
        ValidateTrustStatementError,
        ValidateTrustStatementJwtError,
        ValidateIdentityTrustStatementError,
        ValidateTrustStatementStatusError,
        ProcessProtectedIssuanceTrustListStatementError,
        ValidateProtectedIssuanceTrustListStatementError,
        ValidateNonComplianceTrustListStatementError,
        ProcessProtectedIssuanceAuthorizationTrustStatementError,
        ValidateProtectedIssuanceAuthorizationTrustStatementError,
        ValidateVqPsError,
        ProcessVerificationAuthorizationTrustStatementError,
        ValidateVerificationAuthorizationTrustStatementError

    data class General(override val errorOccurrence: ErrorOccurrence) :
        GetTrustDomainFromDidError,
        TrustStatementRepositoryError,
        ValidateTrustStatementError,
        ValidateTrustStatementJwtError,
        ValidateIdentityTrustStatementError,
        IsTrustedDidError,
        ValidateTrustStatementStatusError,
        ProcessProtectedIssuanceTrustListStatementError,
        ValidateProtectedIssuanceTrustListStatementError,
        ValidateNonComplianceTrustListStatementError,
        ProcessProtectedIssuanceAuthorizationTrustStatementError,
        ValidateProtectedIssuanceAuthorizationTrustStatementError,
        ValidateVqPsError,
        ProcessVerificationAuthorizationTrustStatementError,
        ValidateVerificationAuthorizationTrustStatementError

    companion object {
        fun createNoTrustRegistryMappingError() = GetTrustDomainFromDidError.NoTrustRegistryMapping(
            ErrorOccurrence(
                errorCode = ErrorCodes.TrustRegistry.noTrustRegistryMappingError(),
                logLevel = LogLevel.DYNATRACE,
            )
        )

        fun createUnknownRegistryError() = UnknownRegistry(
            ErrorOccurrence(
                errorCode = ErrorCodes.TrustRegistry.unknownRegistryError(),
                logLevel = LogLevel.DYNATRACE,
            )
        )

        fun createMissingProfileVersionError() = ValidationError(
            ErrorOccurrence(
                errorCode = ErrorCodes.TrustRegistry.missingProfileVersionError(),
                logLevel = LogLevel.DYNATRACE,
            )
        )

        fun createInvalidProfileVersionPrefixError() = ValidationError(
            ErrorOccurrence(
                errorCode = ErrorCodes.TrustRegistry.invalidProfileVersionPrefixError(),
                logLevel = LogLevel.DYNATRACE,
            )
        )

        fun createMissingJtiError() = ValidationError(
            ErrorOccurrence(
                errorCode = ErrorCodes.TrustRegistry.missingJtiError(),
                logLevel = LogLevel.DYNATRACE,
            )
        )

        fun createInvalidJtiError() = ValidationError(
            ErrorOccurrence(
                errorCode = ErrorCodes.TrustRegistry.invalidJtiError(),
                logLevel = LogLevel.DYNATRACE,
            )
        )

        fun createMissingIssuedAtError() = ValidationError(
            ErrorOccurrence(
                errorCode = ErrorCodes.TrustRegistry.missingIssuedAtError(),
                logLevel = LogLevel.DYNATRACE,
            )
        )

        fun createMissingExpirationError() = ValidationError(
            ErrorOccurrence(
                errorCode = ErrorCodes.TrustRegistry.missingExpirationError(),
                logLevel = LogLevel.DYNATRACE,
            )
        )

        fun createUnsupportedAlgorithmError() = ValidationError(
            ErrorOccurrence(
                errorCode = ErrorCodes.TrustRegistry.unsupportedAlgorithmError(),
                logLevel = LogLevel.DYNATRACE,
            )
        )

        fun createVctMismatchError() = ValidationError(
            ErrorOccurrence(
                errorCode = ErrorCodes.TrustRegistry.vctMismatchError(),
                logLevel = LogLevel.DYNATRACE,
            )
        )

        fun createMissingPiaTSError() = ValidationError(
            ErrorOccurrence(
                errorCode = ErrorCodes.TrustRegistry.missingPiaTSError(),
                logLevel = LogLevel.DYNATRACE,
            )
        )

        fun createMissingTypeError() = ValidationError(
            ErrorOccurrence(
                errorCode = ErrorCodes.TrustRegistry.missingTypeError(),
                logLevel = LogLevel.DYNATRACE,
            )
        )

        fun createInvalidTypeError() = ValidationError(
            ErrorOccurrence(
                errorCode = ErrorCodes.TrustRegistry.invalidTypeError(),
                logLevel = LogLevel.DYNATRACE,
            )
        )

        fun createMissingSubjectError() = ValidationError(
            ErrorOccurrence(
                errorCode = ErrorCodes.TrustRegistry.missingSubjectError(),
                logLevel = LogLevel.DYNATRACE,
            )
        )

        fun createSubjectMismatchError() = ValidationError(
            ErrorOccurrence(
                errorCode = ErrorCodes.TrustRegistry.subjectMismatchError(),
                logLevel = LogLevel.DYNATRACE,
            )
        )

        fun createMissingKeyIdError() = ValidationError(
            ErrorOccurrence(
                errorCode = ErrorCodes.TrustRegistry.missingKeyIdError(),
                logLevel = LogLevel.DYNATRACE,
            )
        )

        fun createMissingStatusError() = ValidationError(
            ErrorOccurrence(
                errorCode = ErrorCodes.TrustRegistry.missingStatusError(),
                logLevel = LogLevel.DYNATRACE,
            )
        )

        fun createStatusNotValidError(status: CredentialStatus) = ValidationError(
            ErrorOccurrence(
                errorCode = ErrorCodes.TrustRegistry.statusNotValidError(),
                logLevel = LogLevel.DYNATRACE,
                details = "Trust statement status is $status",
            )
        )

        fun createMissingCanIssueError() = ValidationError(
            ErrorOccurrence(
                errorCode = ErrorCodes.TrustRegistry.missingCanIssueError(),
                logLevel = LogLevel.DYNATRACE,
            )
        )

        fun createMissingVctValuesError() = ValidationError(
            ErrorOccurrence(
                errorCode = ErrorCodes.TrustRegistry.missingVctValuesError(),
                logLevel = LogLevel.DYNATRACE,
            )
        )

        fun createMissingAuthorizedFieldsError() = ValidationError(
            ErrorOccurrence(
                errorCode = ErrorCodes.TrustRegistry.missingAuthorizedFieldsError(),
                logLevel = LogLevel.DYNATRACE,
            )
        )

        fun createMissingVerificationAuthorizationTrustStatementError() = ValidationError(
            ErrorOccurrence(
                errorCode = ErrorCodes.TrustRegistry.missingVerificationAuthorizationTrustStatementError(),
                logLevel = LogLevel.DYNATRACE,
            )
        )

        fun createUnauthorizedProtectedClaimsError() = ValidationError(
            ErrorOccurrence(
                errorCode = ErrorCodes.TrustRegistry.unauthorizedProtectedClaimsError(),
                logLevel = LogLevel.DYNATRACE,
            )
        )

        fun createMissingNonCompliantActorsError() = ValidationError(
            ErrorOccurrence(
                errorCode = ErrorCodes.TrustRegistry.missingNonCompliantActorsError(),
                logLevel = LogLevel.DYNATRACE,
            )
        )

        fun createMissingNonComplianceReasonError() = ValidationError(
            ErrorOccurrence(
                errorCode = ErrorCodes.TrustRegistry.missingNonComplianceReasonError(),
                logLevel = LogLevel.DYNATRACE,
            )
        )

        fun createInvalidNonComplianceReasonError() = ValidationError(
            ErrorOccurrence(
                errorCode = ErrorCodes.TrustRegistry.invalidNonComplianceReasonError(),
                logLevel = LogLevel.DYNATRACE,
            )
        )

        fun createMissingNonCompliantActorError() = ValidationError(
            ErrorOccurrence(
                errorCode = ErrorCodes.TrustRegistry.missingNonCompliantActorError(),
                logLevel = LogLevel.DYNATRACE,
            )
        )

        fun createMissingVqPsRequestClaimError() = ValidationError(
            ErrorOccurrence(
                errorCode = ErrorCodes.TrustRegistry.missingVqPsRequestClaimError(),
                logLevel = LogLevel.DYNATRACE,
            )
        )

        fun createUnsupportedVqPsRequestTypeError() = ValidationError(
            ErrorOccurrence(
                errorCode = ErrorCodes.TrustRegistry.unsupportedVqPsRequestTypeError(),
                logLevel = LogLevel.DYNATRACE,
            )
        )

        fun createGeneralError(throwable: Throwable?) = General(
            ErrorOccurrence(
                errorCode = ErrorCodes.TrustRegistry.generalError(),
                logLevel = LogLevel.DYNATRACE,
                throwable = throwable,
            )
        )
    }
}

sealed interface GetTrustDomainFromDidError : TrustRegistryError {
    data class NoTrustRegistryMapping(override val errorOccurrence: ErrorOccurrence) : GetTrustDomainFromDidError
}

sealed interface TrustStatementRepositoryError : TrustRegistryError
sealed interface ValidateTrustStatementError : TrustRegistryError
sealed interface ValidateTrustStatementJwtError : TrustRegistryError
sealed interface ValidateIdentityTrustStatementError : TrustRegistryError
sealed interface IsTrustedDidError : TrustRegistryError
sealed interface ValidateNonComplianceTrustListStatementError : TrustRegistryError
sealed interface ValidateTrustStatementStatusError : TrustRegistryError
sealed interface ProcessProtectedIssuanceTrustListStatementError : TrustRegistryError
sealed interface ValidateProtectedIssuanceTrustListStatementError : TrustRegistryError
sealed interface ProcessProtectedIssuanceAuthorizationTrustStatementError : TrustRegistryError
sealed interface ValidateProtectedIssuanceAuthorizationTrustStatementError : TrustRegistryError
sealed interface ValidateVqPsError : TrustRegistryError
sealed interface ProcessVerificationAuthorizationTrustStatementError : TrustRegistryError
sealed interface ValidateVerificationAuthorizationTrustStatementError : TrustRegistryError

fun GetTrustDomainFromDidError.toIsTrustedDidError(): IsTrustedDidError = when (this) {
    is TrustRegistryError.General,
    is GetTrustDomainFromDidError.NoTrustRegistryMapping -> mapTo(TrustRegistryError::General)
}

fun ValidateJwtError.toValidateTrustStatementJwtError(): ValidateTrustStatementJwtError = when (this) {
    is JwtError.InvalidJwt,
    is JwtError.DidDocumentDeactivated,
    is JwtError.InvalidDid,
    is JwtError.IssuerValidationFailed,
    is JwtError.NetworkError -> mapTo(TrustRegistryError::General)

    is JwtError.General -> mapTo(TrustRegistryError::General)
}

fun Throwable.toTrustRegistryError(): TrustRegistryError.General {
    return TrustRegistryError.createGeneralError(this)
}

fun FetchCredentialStatusError.toValidateTrustStatementStatusError(): ValidateTrustStatementStatusError = when (this) {
    is CredentialStatusError.UnknownRegistry -> mapTo(TrustRegistryError::UnknownRegistry)
    is CredentialStatusError.NetworkError -> mapTo(TrustRegistryError::General)
    is CredentialStatusError.General -> mapTo(TrustRegistryError::General)
}

fun ValidateTrustStatementJwtError.toValidateIdentityTrustStatementError(): ValidateIdentityTrustStatementError = when (this) {
    is TrustRegistryError.ValidationError -> mapTo(TrustRegistryError::ValidationError)
    is TrustRegistryError.General -> mapTo(TrustRegistryError::General)
}

fun JsonParsingError.toValidateTrustStatementStatusError(): ValidateTrustStatementStatusError = when (this) {
    is JsonError.General -> mapTo(TrustRegistryError::General)
}

fun ValidateTrustStatementStatusError.toValidateIdentityTrustStatementError(): ValidateIdentityTrustStatementError = when (this) {
    is TrustRegistryError.UnknownRegistry -> mapTo(TrustRegistryError::UnknownRegistry)
    is TrustRegistryError.ValidationError -> mapTo(TrustRegistryError::ValidationError)
    is TrustRegistryError.General -> mapTo(TrustRegistryError::General)
}

fun IsTrustedDidError.toValidateIdentityTrustStatementError(): ValidateIdentityTrustStatementError = when (this) {
    is TrustRegistryError.UnknownRegistry -> mapTo(TrustRegistryError::UnknownRegistry)
    is TrustRegistryError.General -> mapTo(TrustRegistryError::General)
}

fun IsTrustedDidError.toValidateNonComplianceTrustListStatementError(): ValidateNonComplianceTrustListStatementError = when (this) {
    is TrustRegistryError.UnknownRegistry -> mapTo(TrustRegistryError::UnknownRegistry)
    is TrustRegistryError.General -> mapTo(TrustRegistryError::General)
}

fun IsTrustedDidError.toValidateProtectedIssuanceTrustListStatementError(): ValidateProtectedIssuanceTrustListStatementError = when (this) {
    is TrustRegistryError.UnknownRegistry -> mapTo(TrustRegistryError::UnknownRegistry)
    is TrustRegistryError.General -> mapTo(TrustRegistryError::General)
}

fun IsTrustedDidError.toValidateProtectedIssuanceAuthorizationTrustStatementError():
    ValidateProtectedIssuanceAuthorizationTrustStatementError = when (this) {
    is TrustRegistryError.UnknownRegistry -> mapTo(TrustRegistryError::UnknownRegistry)
    is TrustRegistryError.General -> mapTo(TrustRegistryError::General)
}

fun IsTrustedDidError.toValidateVerificationAuthorizationTrustStatementError(): ValidateVerificationAuthorizationTrustStatementError =
    when (this) {
        is TrustRegistryError.UnknownRegistry -> mapTo(TrustRegistryError::UnknownRegistry)
        is TrustRegistryError.General -> mapTo(TrustRegistryError::General)
    }

fun IsTrustedDidError.toValidateVqPsError(): ValidateVqPsError = when (this) {
    is TrustRegistryError.UnknownRegistry -> mapTo(TrustRegistryError::UnknownRegistry)
    is TrustRegistryError.General -> mapTo(TrustRegistryError::General)
}

fun ValidateTrustStatementStatusError.toValidateNonComplianceTrustListStatementError(): ValidateNonComplianceTrustListStatementError =
    when (this) {
        is TrustRegistryError.UnknownRegistry -> mapTo(TrustRegistryError::UnknownRegistry)
        is TrustRegistryError.ValidationError -> mapTo(TrustRegistryError::ValidationError)
        is TrustRegistryError.General -> mapTo(TrustRegistryError::General)
    }

fun ValidateTrustStatementJwtError.toValidateNonComplianceTrustListStatementError(): ValidateNonComplianceTrustListStatementError =
    when (this) {
        is TrustRegistryError.ValidationError -> mapTo(TrustRegistryError::ValidationError)
        is TrustRegistryError.General -> mapTo(TrustRegistryError::General)
    }

fun GetTrustDomainFromDidError.toProcessProtectedIssuanceTrustListStatementError(): ProcessProtectedIssuanceTrustListStatementError =
    when (this) {
        is TrustRegistryError.General -> mapTo(TrustRegistryError::General)
        is GetTrustDomainFromDidError.NoTrustRegistryMapping -> mapTo(TrustRegistryError::General)
    }

fun TrustStatementRepositoryError.toProcessProtectedIssuanceTrustListStatementError():
    ProcessProtectedIssuanceTrustListStatementError = when (this) {
    is TrustRegistryError.General -> mapTo(TrustRegistryError::General)
}

fun ValidateProtectedIssuanceTrustListStatementError.toProcessProtectedIssuanceTrustListStatementError():
    ProcessProtectedIssuanceTrustListStatementError = when (this) {
    is TrustRegistryError.UnknownRegistry -> mapTo(TrustRegistryError::UnknownRegistry)
    is TrustRegistryError.ValidationError -> mapTo(TrustRegistryError::ValidationError)
    is TrustRegistryError.General -> mapTo(TrustRegistryError::General)
}

fun ValidateTrustStatementJwtError.toValidateProtectedIssuanceTrustListStatementError():
    ValidateProtectedIssuanceTrustListStatementError = when (this) {
    is TrustRegistryError.ValidationError -> mapTo(TrustRegistryError::ValidationError)
    is TrustRegistryError.General -> mapTo(TrustRegistryError::General)
}

fun ValidateTrustStatementStatusError.toValidateProtectedIssuanceTrustListStatementError():
    ValidateProtectedIssuanceTrustListStatementError = when (this) {
    is TrustRegistryError.UnknownRegistry -> mapTo(TrustRegistryError::UnknownRegistry)
    is TrustRegistryError.ValidationError -> mapTo(TrustRegistryError::ValidationError)
    is TrustRegistryError.General -> mapTo(TrustRegistryError::General)
}

fun JsonParsingError.toValidateProtectedIssuanceTrustListStatementError(): ValidateProtectedIssuanceTrustListStatementError = when (this) {
    is JsonError.General -> mapTo(TrustRegistryError::General)
}

fun ValidateTrustStatementJwtError.toValidateProtectedIssuanceAuthorizationTrustStatementError():
    ValidateProtectedIssuanceAuthorizationTrustStatementError = when (this) {
    is TrustRegistryError.ValidationError -> mapTo(TrustRegistryError::ValidationError)
    is TrustRegistryError.General -> mapTo(TrustRegistryError::General)
}

fun ValidateTrustStatementStatusError.toValidateProtectedIssuanceAuthorizationTrustStatementError():
    ValidateProtectedIssuanceAuthorizationTrustStatementError = when (this) {
    is TrustRegistryError.UnknownRegistry -> mapTo(TrustRegistryError::UnknownRegistry)
    is TrustRegistryError.ValidationError -> mapTo(TrustRegistryError::ValidationError)
    is TrustRegistryError.General -> mapTo(TrustRegistryError::General)
}

fun ValidateTrustStatementJwtError.toValidateVerificationAuthorizationTrustStatementError():
    ValidateVerificationAuthorizationTrustStatementError = when (this) {
    is TrustRegistryError.ValidationError -> mapTo(TrustRegistryError::ValidationError)
    is TrustRegistryError.General -> mapTo(TrustRegistryError::General)
}

fun ValidateTrustStatementStatusError.toValidateVerificationAuthorizationTrustStatementError():
    ValidateVerificationAuthorizationTrustStatementError = when (this) {
    is TrustRegistryError.UnknownRegistry -> mapTo(TrustRegistryError::UnknownRegistry)
    is TrustRegistryError.ValidationError -> mapTo(TrustRegistryError::ValidationError)
    is TrustRegistryError.General -> mapTo(TrustRegistryError::General)
}

fun ValidateVerificationAuthorizationTrustStatementError.toProcessVerificationAuthorizationTrustStatementError():
    ProcessVerificationAuthorizationTrustStatementError = when (this) {
    is TrustRegistryError.UnknownRegistry -> mapTo(TrustRegistryError::UnknownRegistry)
    is TrustRegistryError.ValidationError -> mapTo(TrustRegistryError::ValidationError)
    is TrustRegistryError.General -> mapTo(TrustRegistryError::General)
}

fun JsonParsingError.toValidateProtectedIssuanceAuthorizationTrustStatementError():
    ValidateProtectedIssuanceAuthorizationTrustStatementError = when (this) {
    is JsonError.General -> mapTo(TrustRegistryError::General)
}

fun ValidateProtectedIssuanceAuthorizationTrustStatementError.toProcessProtectedIssuanceAuthorizationTrustStatementError():
    ProcessProtectedIssuanceAuthorizationTrustStatementError = when (this) {
    is TrustRegistryError.UnknownRegistry -> mapTo(TrustRegistryError::UnknownRegistry)
    is TrustRegistryError.ValidationError -> mapTo(TrustRegistryError::ValidationError)
    is TrustRegistryError.General -> mapTo(TrustRegistryError::General)
}

fun ValidateTrustStatementJwtError.toValidateVqPsError(): ValidateVqPsError = when (this) {
    is TrustRegistryError.ValidationError -> mapTo(TrustRegistryError::ValidationError)
    is TrustRegistryError.General -> mapTo(TrustRegistryError::General)
}

internal fun JsonParsingError.toValidateVqPsError(): ValidateVqPsError = when (this) {
    is JsonError.General -> mapTo(TrustRegistryError::General)
}
