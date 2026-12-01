@file:Suppress("TooManyFunctions")

package ch.admin.foitt.wallet.platform.oca.domain.model

import ch.admin.foitt.errorhandling.domain.model.AppError
import ch.admin.foitt.errorhandling.domain.model.ErrorCodes
import ch.admin.foitt.errorhandling.domain.model.ErrorOccurrence
import ch.admin.foitt.errorhandling.domain.model.LogLevel
import ch.admin.foitt.errorhandling.domain.model.mapTo
import ch.admin.foitt.openid4vc.domain.model.vcSdJwt.FetchTypeMetadataError
import ch.admin.foitt.openid4vc.domain.model.vcSdJwt.FetchVcSchemaError
import ch.admin.foitt.openid4vc.domain.model.vcSdJwt.TypeMetadataError
import ch.admin.foitt.openid4vc.domain.model.vcSdJwt.VcSchemaError
import ch.admin.foitt.openid4vc.utils.SafeGetError
import ch.admin.foitt.openid4vc.utils.SafeGetUrlError
import ch.admin.foitt.sriValidator.domain.model.SRIError
import ch.admin.foitt.wallet.platform.imageValidation.domain.model.ImageValidationError
import ch.admin.foitt.wallet.platform.imageValidation.domain.model.ValidateImageError
import ch.admin.foitt.wallet.platform.jsonSchema.domain.model.JsonSchemaError
import ch.admin.foitt.wallet.platform.utils.JsonError
import ch.admin.foitt.wallet.platform.utils.JsonParsingError
import java.io.IOException

sealed interface OcaError : AppError {
    data class InvalidOca(
        override val errorOccurrence: ErrorOccurrence
    ) : FetchVcMetadataByFormatError, FetchOcaBundleError, OcaBundlerError
    data class InvalidJsonScheme(override val errorOccurrence: ErrorOccurrence) : FetchVcMetadataByFormatError
    data class NetworkError(override val errorOccurrence: ErrorOccurrence) :
        OcaRepositoryError,
        FetchVcMetadataByFormatError,
        FetchOcaBundleError

    data class InvalidCaptureBases(override val errorOccurrence: ErrorOccurrence) : OcaBundlerError
    data class InvalidOverlays(override val errorOccurrence: ErrorOccurrence) : OcaBundlerError
    data class InvalidJsonObject(override val errorOccurrence: ErrorOccurrence) : OcaBundlerError

    data class InvalidRootCaptureBase(override val errorOccurrence: ErrorOccurrence) :
        OcaCaptureBaseValidationError,
        GetRootCaptureBaseError,
        GenerateOcaDisplaysError
    data class InvalidCaptureBaseReferenceAttribute(override val errorOccurrence: ErrorOccurrence) : OcaCaptureBaseValidationError
    data class CaptureBaseCycleError(override val errorOccurrence: ErrorOccurrence) : OcaCaptureBaseValidationError

    data class MissingMandatoryOverlay(override val errorOccurrence: ErrorOccurrence) : OcaOverlayValidationError
    data class InvalidOverlayCaptureBaseDigest(override val errorOccurrence: ErrorOccurrence) : OcaOverlayValidationError
    data class InvalidOverlayLanguageCode(override val errorOccurrence: ErrorOccurrence) : OcaOverlayValidationError
    data class InvalidDataSourceOverlay(override val errorOccurrence: ErrorOccurrence) : OcaOverlayValidationError
    data class InvalidBrandingOverlay(override val errorOccurrence: ErrorOccurrence) : OcaOverlayValidationError
    data class InvalidClusterOverlay(override val errorOccurrence: ErrorOccurrence) : OcaOverlayValidationError
    data class InvalidEntryCodeOverlay(override val errorOccurrence: ErrorOccurrence) : OcaOverlayValidationError
    data class InvalidEntryOverlay(override val errorOccurrence: ErrorOccurrence) : OcaOverlayValidationError
    data class UnsupportedCredentialFormat(override val errorOccurrence: ErrorOccurrence) : FetchVcMetadataByFormatError
    data class UnsupportedImageFormat(override val errorOccurrence: ErrorOccurrence) : GenerateOcaDisplaysError

    data class InvalidCESRHash(override val errorOccurrence: ErrorOccurrence) : OcaCesrHashValidatorError, OcaBundlerError

    data class ValidationError(override val errorOccurrence: ErrorOccurrence) : FetchVcMetadataByFormatError

    data class General(override val errorOccurrence: ErrorOccurrence) :
        OcaRepositoryError,
        OcaCesrHashValidatorError,
        FetchOcaBundleError,
        FetchVcMetadataByFormatError,
        OcaBundlerError,
        GenerateOcaDisplaysError

    companion object {
        fun createInvalidUriError() = InvalidOca(
            ErrorOccurrence(
                errorCode = ErrorCodes.Oca.invalidUriError(),
                logLevel = LogLevel.DYNATRACE,
            )
        )

        fun createNetworkError(throwable: Throwable?) = NetworkError(
            ErrorOccurrence(
                errorCode = ErrorCodes.Oca.networkError(),
                logLevel = LogLevel.DYNATRACE,
                throwable = throwable,
            )
        )

        fun createInvalidJsonObjectError() = InvalidJsonObject(
            ErrorOccurrence(
                errorCode = ErrorCodes.Oca.invalidJsonObjectError(),
                logLevel = LogLevel.DYNATRACE,
            )
        )

        fun createInvalidRootCaptureBaseError() = InvalidRootCaptureBase(
            ErrorOccurrence(
                errorCode = ErrorCodes.Oca.invalidRootCaptureBaseError(),
                logLevel = LogLevel.DYNATRACE,
            )
        )

        fun createInvalidCaptureBaseReferenceAttributeError() = InvalidCaptureBaseReferenceAttribute(
            ErrorOccurrence(
                errorCode = ErrorCodes.Oca.invalidCaptureBaseReferenceAttributeError(),
                logLevel = LogLevel.DYNATRACE,
            )
        )

        fun createInvalidOverlayCaptureBaseDigestError() = InvalidOverlayCaptureBaseDigest(
            ErrorOccurrence(
                errorCode = ErrorCodes.Oca.invalidOverlayCaptureBaseDigestError(),
                logLevel = LogLevel.DYNATRACE,
            )
        )

        fun createInvalidOverlayLanguageCodeError() = InvalidOverlayLanguageCode(
            ErrorOccurrence(
                errorCode = ErrorCodes.Oca.invalidOverlayLanguageCodeError(),
                logLevel = LogLevel.DYNATRACE,
            )
        )

        fun createInvalidDataSourceOverlayError() = InvalidDataSourceOverlay(
            ErrorOccurrence(
                errorCode = ErrorCodes.Oca.invalidDataSourceOverlayError(),
                logLevel = LogLevel.DYNATRACE,
            )
        )

        fun createInvalidBrandingOverlayError() = InvalidBrandingOverlay(
            ErrorOccurrence(
                errorCode = ErrorCodes.Oca.invalidBrandingOverlayError(),
                logLevel = LogLevel.DYNATRACE,
            )
        )

        fun createInvalidEntryOverlayError() = InvalidEntryOverlay(
            ErrorOccurrence(
                errorCode = ErrorCodes.Oca.invalidEntryOverlayError(),
                logLevel = LogLevel.DYNATRACE,
            )
        )

        fun createUnsupportedCredentialFormatError() = UnsupportedCredentialFormat(
            ErrorOccurrence(
                errorCode = ErrorCodes.Oca.unsupportedCredentialFormatError(),
                logLevel = LogLevel.DYNATRACE,
            )
        )

        fun createCanonicalizationError(throwable: Throwable?) = InvalidCESRHash(
            ErrorOccurrence(
                errorCode = ErrorCodes.Oca.canonicalizationError(),
                logLevel = LogLevel.DYNATRACE,
                throwable = throwable,
            )
        )

        fun createDigestComputationError(throwable: Throwable?) = InvalidCESRHash(
            ErrorOccurrence(
                errorCode = ErrorCodes.Oca.digestComputationError(),
                logLevel = LogLevel.DYNATRACE,
                throwable = throwable,
            )
        )

        fun createMissingDigestKeyError(throwable: Throwable?) = InvalidCESRHash(
            ErrorOccurrence(
                errorCode = ErrorCodes.Oca.missingDigestKeyError(),
                logLevel = LogLevel.DYNATRACE,
                throwable = throwable,
            )
        )

        fun createUnknownDigestAlgorithmError() = InvalidCESRHash(
            ErrorOccurrence(
                errorCode = ErrorCodes.Oca.unknownDigestAlgorithmError(),
                logLevel = LogLevel.DYNATRACE,
            )
        )

        fun createDigestMismatchError() = InvalidCESRHash(
            ErrorOccurrence(
                errorCode = ErrorCodes.Oca.digestMismatchError(),
                logLevel = LogLevel.DYNATRACE,
            )
        )

        fun createIntegrityWithoutVctUrlError() = ValidationError(
            ErrorOccurrence(
                errorCode = ErrorCodes.Oca.integrityWithoutVctUrlError(),
                logLevel = LogLevel.DYNATRACE,
            )
        )

        fun createGeneralError(throwable: Throwable?, details: String? = null) = General(
            ErrorOccurrence(
                errorCode = ErrorCodes.Oca.generalError(),
                logLevel = LogLevel.DYNATRACE,
                throwable = throwable,
                details = details,
            )
        )
    }
}

sealed interface OcaRepositoryError : OcaError
sealed interface FetchVcMetadataByFormatError : OcaError
sealed interface FetchOcaBundleError : OcaError
sealed interface OcaCesrHashValidatorError : OcaError
sealed interface OcaBundlerError : OcaError
sealed interface OcaCaptureBaseValidationError : OcaError
sealed interface OcaOverlayValidationError : OcaError
sealed interface GenerateOcaDisplaysError : OcaError
sealed interface GetRootCaptureBaseError : OcaError

fun Throwable.toOcaRepositoryError(details: String): OcaRepositoryError {
    return when (this) {
        is IOException -> OcaError.createNetworkError(this)
        else -> OcaError.createGeneralError(throwable = this, details = details)
    }
}

fun SafeGetUrlError.toFetchOcaBundleError(): FetchOcaBundleError = when (this) {
    is SafeGetError.General -> mapTo(OcaError::InvalidOca)
}

fun OcaRepositoryError.toFetchOcaBundleError(): FetchOcaBundleError = when (this) {
    is OcaError.General -> mapTo(OcaError::General)
    is OcaError.NetworkError -> mapTo(OcaError::NetworkError)
}

fun SRIError.toFetchOcaBundleError(): FetchOcaBundleError = when (this) {
    is SRIError.UnsupportedAlgorithm,
    is SRIError.MalformedIntegrity,
    is SRIError.ValidationError -> mapTo(OcaError::InvalidOca)
}

fun FetchTypeMetadataError.toFetchVcMetadataByFormatError(): FetchVcMetadataByFormatError = when (this) {
    is TypeMetadataError.InvalidData -> mapTo(OcaError::InvalidOca)
    is TypeMetadataError.NetworkError -> mapTo(OcaError::NetworkError)
    is TypeMetadataError.General -> mapTo(OcaError::General)
}

internal fun JsonParsingError.toCesrHashValidatorError(): OcaCesrHashValidatorError = when (this) {
    is JsonError.General -> mapTo(OcaError::General)
}

fun SafeGetUrlError.toFetchVcMetadataByFormatError(): FetchVcMetadataByFormatError = when (this) {
    is SafeGetError.General -> mapTo(OcaError::InvalidOca)
}

fun FetchVcSchemaError.toFetchVcMetadataByFormatError(): FetchVcMetadataByFormatError = when (this) {
    is VcSchemaError.InvalidVcSchema -> mapTo(OcaError::InvalidOca)
    is VcSchemaError.NetworkError -> mapTo(OcaError::NetworkError)
    is VcSchemaError.General -> mapTo(OcaError::General)
}

fun FetchOcaBundleError.toFetchVcMetadataByFormatError(): FetchVcMetadataByFormatError = when (this) {
    is OcaError.InvalidOca -> mapTo(OcaError::InvalidOca)
    is OcaError.NetworkError -> mapTo(OcaError::NetworkError)
    is OcaError.General -> mapTo(OcaError::General)
}

fun JsonParsingError.toOcaBundlerError(): OcaBundlerError = when (this) {
    is JsonError.General -> mapTo(OcaError::InvalidJsonObject)
}

fun OcaCesrHashValidatorError.toOcaBundlerError(): OcaBundlerError = when (this) {
    is OcaError.InvalidCESRHash -> mapTo(OcaError::InvalidCESRHash)
    is OcaError.General -> mapTo(OcaError::General)
}

fun OcaCaptureBaseValidationError.toOcaBundlerError(): OcaBundlerError = when (this) {
    is OcaError.InvalidRootCaptureBase,
    is OcaError.InvalidCaptureBaseReferenceAttribute,
    is OcaError.CaptureBaseCycleError -> mapTo(OcaError::InvalidCaptureBases)
}

fun OcaOverlayValidationError.toOcaBundlerError(): OcaBundlerError = when (this) {
    is OcaError.MissingMandatoryOverlay,
    is OcaError.InvalidOverlayCaptureBaseDigest,
    is OcaError.InvalidDataSourceOverlay,
    is OcaError.InvalidBrandingOverlay,
    is OcaError.InvalidClusterOverlay,
    is OcaError.InvalidEntryCodeOverlay,
    is OcaError.InvalidEntryOverlay,
    is OcaError.InvalidOverlayLanguageCode -> mapTo(OcaError::InvalidOverlays)
}

fun GetRootCaptureBaseError.toOcaBundlerError(): OcaBundlerError = when (this) {
    is OcaError.InvalidRootCaptureBase -> mapTo(OcaError::InvalidCaptureBases)
}

fun JsonSchemaError.toFetchVcMetadataByFormatError(): FetchVcMetadataByFormatError = when (this) {
    is JsonSchemaError.ValidationError -> mapTo(OcaError::InvalidJsonScheme)
}

fun GetRootCaptureBaseError.toOcaCaptureBaseValidationError(): OcaCaptureBaseValidationError = when (this) {
    is OcaError.InvalidRootCaptureBase -> mapTo(OcaError::InvalidRootCaptureBase)
}

fun GetRootCaptureBaseError.toGenerateOcaDisplaysError(): GenerateOcaDisplaysError = when (this) {
    is OcaError.InvalidRootCaptureBase -> mapTo(OcaError::InvalidRootCaptureBase)
}

fun ValidateImageError.toGenerateOcaDisplaysError(): GenerateOcaDisplaysError = when (this) {
    is ImageValidationError.UnsupportedImageFormat -> mapTo(OcaError::UnsupportedImageFormat)
}
