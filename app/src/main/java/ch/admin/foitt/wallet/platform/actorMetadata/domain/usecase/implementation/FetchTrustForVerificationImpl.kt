package ch.admin.foitt.wallet.platform.actorMetadata.domain.usecase.implementation

import ch.admin.foitt.openid4vc.domain.model.presentationRequest.AuthorizationRequest
import ch.admin.foitt.wallet.platform.actorMetadata.domain.model.FetchTrustForVerificationError
import ch.admin.foitt.wallet.platform.actorMetadata.domain.model.toFetchTrustForVerificationError
import ch.admin.foitt.wallet.platform.actorMetadata.domain.usecase.FetchTrustForVerification
import ch.admin.foitt.wallet.platform.trustRegistry.domain.model.IdentityV2TrustStatement
import ch.admin.foitt.wallet.platform.trustRegistry.domain.model.TrustCheckResult
import ch.admin.foitt.wallet.platform.trustRegistry.domain.usecase.CheckActorCompliance
import ch.admin.foitt.wallet.platform.trustRegistry.domain.usecase.ValidateIdentityTrustStatement
import com.github.michaelbull.result.Result
import com.github.michaelbull.result.coroutines.coroutineBinding
import com.github.michaelbull.result.mapError
import javax.inject.Inject

internal class FetchTrustForVerificationImpl @Inject constructor(
    private val validateIdentityTrustStatement: ValidateIdentityTrustStatement,
    private val checkActorCompliance: CheckActorCompliance,
) : FetchTrustForVerification {
    override suspend fun invoke(
        authorizationRequest: AuthorizationRequest,
    ): Result<TrustCheckResult, FetchTrustForVerificationError> = coroutineBinding {
        val identityV2Jwt = authorizationRequest.verifierInfo?.firstOrNull { verifierInfo ->
            verifierInfo.data.type == IdentityV2TrustStatement.TYPE
        }?.data

        val verifierDid = authorizationRequest.clientIdentifier.clientId

        val identityV2TrustStatement = identityV2Jwt?.let { jwt ->
            validateIdentityTrustStatement(
                trustStatement = jwt,
                actorDid = verifierDid,
            ).mapError { error ->
                error.toFetchTrustForVerificationError(
                    responseUri = authorizationRequest.responseUri,
                    state = authorizationRequest.state,
                )
            }.bind()
        }

        val nonComplianceData = checkActorCompliance(actorDid = verifierDid)

        TrustCheckResult(
            identityTrustStatement = identityV2TrustStatement,
            nonComplianceData = nonComplianceData,
        )
    }
}
