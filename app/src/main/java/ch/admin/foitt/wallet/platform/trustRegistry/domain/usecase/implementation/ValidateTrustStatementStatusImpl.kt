package ch.admin.foitt.wallet.platform.trustRegistry.domain.usecase.implementation

import ch.admin.foitt.didResolver.domain.DidResolverHelper
import ch.admin.foitt.openid4vc.domain.model.jwt.Jwt
import ch.admin.foitt.wallet.platform.credentialStatus.domain.model.CredentialStatusProperties
import ch.admin.foitt.wallet.platform.credentialStatus.domain.model.FetchCredentialStatusError
import ch.admin.foitt.wallet.platform.credentialStatus.domain.usecase.FetchCredentialStatus
import ch.admin.foitt.wallet.platform.database.domain.model.CredentialStatus
import ch.admin.foitt.wallet.platform.trustRegistry.domain.model.TrustRegistryError
import ch.admin.foitt.wallet.platform.trustRegistry.domain.model.TrustStatement
import ch.admin.foitt.wallet.platform.trustRegistry.domain.model.TrustStatementStatusResult
import ch.admin.foitt.wallet.platform.trustRegistry.domain.model.ValidateTrustStatementStatusError
import ch.admin.foitt.wallet.platform.trustRegistry.domain.model.toTrustRegistryError
import ch.admin.foitt.wallet.platform.trustRegistry.domain.model.toValidateTrustStatementStatusError
import ch.admin.foitt.wallet.platform.trustRegistry.domain.usecase.ValidateTrustStatementStatus
import ch.admin.foitt.wallet.platform.utils.JsonParsingError
import ch.admin.foitt.wallet.platform.utils.SafeJson
import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Result
import com.github.michaelbull.result.coroutines.coroutineBinding
import com.github.michaelbull.result.mapError
import javax.inject.Inject

class ValidateTrustStatementStatusImpl @Inject constructor(
    private val safeJson: SafeJson,
    private val didResolverHelper: DidResolverHelper,
    private val fetchCredentialStatus: FetchCredentialStatus,
) : ValidateTrustStatementStatus {
    override suspend fun invoke(
        trustStatement: Jwt,
    ): Result<TrustStatementStatusResult, ValidateTrustStatementStatusError> = coroutineBinding {
        val statusJson = trustStatement.payloadJson[TrustStatement.CLAIM_NAME_STATUS]
            ?: Err(TrustRegistryError.createMissingStatusError()).bind()
        val status = safeJson.safeDecodeElementTo<CredentialStatusProperties>(statusJson)
            .mapError(JsonParsingError::toValidateTrustStatementStatusError)
            .bind()
        val kid = trustStatement.keyId ?: Err(TrustRegistryError.createMissingKeyIdError()).bind()
        val issuerDid = didResolverHelper.getDidStringFromAbsoluteKeyId(kid)
            .mapError(Throwable::toTrustRegistryError).bind()
        val statusResult = fetchCredentialStatus(
            credentialIssuer = issuerDid,
            properties = status,
        ).mapError(FetchCredentialStatusError::toValidateTrustStatementStatusError)
            .bind()
        if (statusResult != CredentialStatus.VALID) {
            Err(TrustRegistryError.createStatusNotValidError(statusResult)).bind()
        }

        TrustStatementStatusResult(
            status = status,
            kid = kid,
        )
    }
}
