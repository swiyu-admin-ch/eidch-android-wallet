package ch.admin.foitt.wallet.platform.credential.domain.usecase.implementation

import ch.admin.foitt.openid4vc.domain.model.credentialoffer.CredentialOffer
import ch.admin.foitt.openid4vc.domain.model.credentialoffer.FetchIssuerCredentialInfoError
import ch.admin.foitt.openid4vc.domain.model.credentialoffer.GetSignedMetadataDidError
import ch.admin.foitt.openid4vc.domain.model.credentialoffer.GetVerifiableCredentialParamsError
import ch.admin.foitt.openid4vc.domain.usecase.FetchRawAndParsedIssuerCredentialInfo
import ch.admin.foitt.openid4vc.domain.usecase.GetSignedMetadataDid
import ch.admin.foitt.openid4vc.domain.usecase.GetVerifiableCredentialParams
import ch.admin.foitt.wallet.platform.credential.domain.model.FetchCredentialError
import ch.admin.foitt.wallet.platform.credential.domain.model.GetCredentialConfigError
import ch.admin.foitt.wallet.platform.credential.domain.model.PreparedIssuance
import ch.admin.foitt.wallet.platform.credential.domain.model.ValidateIssuerCredentialInfoError
import ch.admin.foitt.wallet.platform.credential.domain.model.toFetchCredentialError
import ch.admin.foitt.wallet.platform.credential.domain.usecase.EvaluateBatchSize
import ch.admin.foitt.wallet.platform.credential.domain.usecase.GetCredentialConfig
import ch.admin.foitt.wallet.platform.credential.domain.usecase.PrepareCredentialIssuance
import ch.admin.foitt.wallet.platform.credential.domain.usecase.ValidateIssuerCredentialInfo
import ch.admin.foitt.wallet.platform.environmentSetup.domain.repository.EnvironmentSetupRepository
import ch.admin.foitt.wallet.platform.trustRegistry.domain.model.ValidateIdentityTrustStatementError
import ch.admin.foitt.wallet.platform.trustRegistry.domain.usecase.ValidateIdentityTrustStatement
import com.github.michaelbull.result.Result
import com.github.michaelbull.result.coroutines.coroutineBinding
import com.github.michaelbull.result.mapError
import javax.inject.Inject

/**
 * Gathers and validates everything needed for an issuance without creating any keys or contacting the token/credential endpoints.
 */
class PrepareCredentialIssuanceImpl @Inject constructor(
    private val fetchRawAndParsedIssuerCredentialInfo: FetchRawAndParsedIssuerCredentialInfo,
    private val getSignedMetadataDid: GetSignedMetadataDid,
    private val validateIdentityTrustStatement: ValidateIdentityTrustStatement,
    private val validateIssuerCredentialInfo: ValidateIssuerCredentialInfo,
    private val getVerifiableCredentialParams: GetVerifiableCredentialParams,
    private val getCredentialConfig: GetCredentialConfig,
    private val evaluateBatchSize: EvaluateBatchSize,
    private val environmentSetupRepository: EnvironmentSetupRepository,
) : PrepareCredentialIssuance {
    override suspend fun invoke(
        credentialOffer: CredentialOffer,
    ): Result<PreparedIssuance, FetchCredentialError> = coroutineBinding {
        val rawAndParsedCredentialInfo = fetchRawAndParsedIssuerCredentialInfo(
            issuerEndpoint = credentialOffer.credentialIssuer,
            forceRefresh = true,
        ).mapError(FetchIssuerCredentialInfoError::toFetchCredentialError)
            .bind()

        val issuerInfo = rawAndParsedCredentialInfo.issuerCredentialInfo
        val actorDid = getSignedMetadataDid(rawAndParsedCredentialInfo.rawIssuerCredentialInfo)
            .mapError(GetSignedMetadataDidError::toFetchCredentialError)
            .bind()

        val identityTrustStatement = validateIdentityTrustStatement(
            trustStatement = issuerInfo.identityTrustStatement,
            actorDid = actorDid,
        ).mapError(ValidateIdentityTrustStatementError::toFetchCredentialError)
            .bind()

        validateIssuerCredentialInfo(issuerInfo)
            .mapError(ValidateIssuerCredentialInfoError::toFetchCredentialError)
            .bind()

        val config = getCredentialConfig(
            credentials = credentialOffer.credentialConfigurationIds,
            credentialConfigurations = issuerInfo.credentialConfigurations
        ).mapError(GetCredentialConfigError::toFetchCredentialError).bind()

        val verifiableCredentialParams = getVerifiableCredentialParams(
            issuerCredentialInfo = issuerInfo,
            credentialConfiguration = config,
            credentialOffer = credentialOffer,
        ).mapError(GetVerifiableCredentialParamsError::toFetchCredentialError).bind()

        val batchSize = if (environmentSetupRepository.batchIssuanceEnabled.not() && verifiableCredentialParams.isBatch) {
            // This is a workaround for the BETA-ID, which is already issued as a batch
            1
        } else if (verifiableCredentialParams.isBatch) {
            evaluateBatchSize(issuerInfo).bind()
        } else {
            1
        }

        PreparedIssuance(
            credentialOffer = credentialOffer,
            rawAndParsedCredentialInfo = rawAndParsedCredentialInfo,
            actorDid = actorDid,
            identityTrustStatement = identityTrustStatement,
            credentialConfig = config,
            verifiableCredentialParams = verifiableCredentialParams,
            batchSize = batchSize,
        )
    }
}
