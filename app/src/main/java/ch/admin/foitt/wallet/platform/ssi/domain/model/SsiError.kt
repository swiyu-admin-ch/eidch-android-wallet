@file:Suppress("TooManyFunctions")

package ch.admin.foitt.wallet.platform.ssi.domain.model

import ch.admin.foitt.errorhandling.domain.model.AppError
import ch.admin.foitt.errorhandling.domain.model.ErrorCodes
import ch.admin.foitt.errorhandling.domain.model.ErrorOccurrence
import ch.admin.foitt.errorhandling.domain.model.LogLevel
import ch.admin.foitt.errorhandling.domain.model.mapTo
import ch.admin.foitt.openid4vc.domain.model.credentialoffer.CredentialOfferError
import ch.admin.foitt.openid4vc.domain.model.credentialoffer.ParseCredentialIssuerMetadataError
import ch.admin.foitt.wallet.platform.credential.domain.model.CredentialError
import ch.admin.foitt.wallet.platform.credential.domain.model.MapToCredentialDisplayDataError
import ch.admin.foitt.wallet.platform.ssi.domain.model.SsiError.General

interface SsiError : AppError {
    data class General(override val errorOccurrence: ErrorOccurrence) :
        CredentialClaimDisplayRepositoryError,
        CredentialClaimRepositoryError,
        CredentialIssuerDisplayRepositoryError,
        CredentialRepositoryError,
        BundleItemRepositoryError,
        VerifiableCredentialRepositoryError,
        CredentialWithDisplaysRepositoryError,
        DeleteCredentialError,
        DeleteBundleItemError,
        MapToCredentialClaimDataError,
        CredentialOfferRepositoryError,
        GetCredentialDetailFlowError,
        GetCredentialsWithDetailsFlowError,
        GetCredentialDisplayError,
        CredentialWithKeyBindingRepositoryError,
        CredentialWithBatchDataAndAuthenticationRepositoryError,
        BundleItemWithKeyBindingRepositoryError,
        DeferredCredentialRepositoryError,
        DeleteDeferredCredentialError,
        CredentialIssuerMetadataError,
        RawCredentialDataRepositoryError

    companion object {
        fun createGeneralError(throwable: Throwable?, details: String? = null) = General(
            ErrorOccurrence(
                errorCode = ErrorCodes.Ssi.generalError(),
                logLevel = LogLevel.DYNATRACE,
                throwable = throwable,
                details = details,
            )
        )
    }
}

sealed interface CredentialClaimDisplayRepositoryError : SsiError
sealed interface CredentialClaimRepositoryError : SsiError
sealed interface CredentialIssuerDisplayRepositoryError : SsiError
sealed interface CredentialRepositoryError : SsiError
sealed interface BundleItemRepositoryError : SsiError
sealed interface VerifiableCredentialRepositoryError : SsiError
sealed interface CredentialWithDisplaysRepositoryError : SsiError
sealed interface CredentialOfferRepositoryError : SsiError
sealed interface DeleteCredentialError : SsiError
sealed interface DeleteBundleItemError : SsiError
sealed interface MapToCredentialClaimDataError : SsiError
sealed interface GetCredentialDetailFlowError : SsiError
sealed interface GetCredentialsWithDetailsFlowError : SsiError
sealed interface CredentialWithKeyBindingRepositoryError : SsiError
sealed interface CredentialWithBatchDataAndAuthenticationRepositoryError : SsiError
sealed interface BundleItemWithKeyBindingRepositoryError : SsiError
sealed interface DeferredCredentialRepositoryError : SsiError
sealed interface DeleteDeferredCredentialError : SsiError
sealed interface RawCredentialDataRepositoryError : SsiError
sealed interface GetCredentialDisplayError : SsiError

sealed interface CredentialIssuerMetadataError

internal fun BundleItemRepositoryError.toDeleteBundleItemError() = when (this) {
    is General -> mapTo(SsiError::General)
}

internal fun BundleItemWithKeyBindingRepositoryError.toDeleteBundleItemError() = when (this) {
    is General -> mapTo(SsiError::General)
}

internal fun CredentialRepositoryError.toDeleteCredentialError() = when (this) {
    is General -> mapTo(SsiError::General)
}

internal fun CredentialWithKeyBindingRepositoryError.toDeleteCredentialError() = when (this) {
    is General -> mapTo(SsiError::General)
}

internal fun Throwable.toMapToCredentialClaimDataError(): MapToCredentialClaimDataError {
    return SsiError.createGeneralError(this)
}

internal fun Throwable.toCredentialOfferRepositoryError(details: String): CredentialOfferRepositoryError {
    return SsiError.createGeneralError(throwable = this, details = details)
}

internal fun Throwable.toVerifiableCredentialWithClustersRepositoryError(details: String): CredentialWithDisplaysRepositoryError {
    return SsiError.createGeneralError(throwable = this, details = details)
}

internal fun CredentialRepositoryError.toGetCredentialDisplayError(): GetCredentialDisplayError = when (this) {
    is General -> mapTo(SsiError::General)
}

internal fun RawCredentialDataRepositoryError.toGetCredentialDisplayError(): GetCredentialDisplayError = when (this) {
    is General -> mapTo(SsiError::General)
}

internal fun ParseCredentialIssuerMetadataError.toGetCredentialDisplayError(): GetCredentialDisplayError = when (this) {
    is CredentialOfferError.General -> mapTo(SsiError::General)
}

internal fun GetCredentialDisplayError.toGetCredentialsWithDetailsFlowError(): GetCredentialsWithDetailsFlowError = when (this) {
    is General -> mapTo(SsiError::General)
}

internal fun MapToCredentialClaimDataError.toGetCredentialDetailFlowError(): GetCredentialDetailFlowError = when (this) {
    is General -> mapTo(SsiError::General)
}

internal fun CredentialWithDisplaysRepositoryError.toGetCredentialDetailFlowError():
    GetCredentialDetailFlowError = when (this) {
    is General -> mapTo(SsiError::General)
}

internal fun CredentialWithDisplaysRepositoryError.toGetCredentialsWithDetailsFlowError():
    GetCredentialsWithDetailsFlowError = when (this) {
    is General -> mapTo(SsiError::General)
}

internal fun DeferredCredentialRepositoryError.toGetCredentialsWithDetailsFlowError(): GetCredentialsWithDetailsFlowError = when (this) {
    is General -> mapTo(SsiError::General)
}

internal fun MapToCredentialDisplayDataError.toGetCredentialDetailFlowError(): GetCredentialDetailFlowError = when (this) {
    is CredentialError.General -> mapTo(SsiError::General)
}

internal fun MapToCredentialDisplayDataError.toGetCredentialsWithDisplaysFlowError(): GetCredentialsWithDetailsFlowError = when (this) {
    is CredentialError.General -> mapTo(SsiError::General)
}

internal fun DeferredCredentialRepositoryError.toDeleteDeferredCredentialError() = when (this) {
    is General -> mapTo(SsiError::General)
}
