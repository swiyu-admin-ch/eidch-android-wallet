package ch.admin.foitt.wallet.platform.trustRegistry.domain.usecase.implementation

import ch.admin.foitt.openid4vc.domain.model.jwt.Jwt
import ch.admin.foitt.wallet.platform.trustRegistry.domain.model.ProcessProtectedIssuanceAuthorizationTrustStatementError
import ch.admin.foitt.wallet.platform.trustRegistry.domain.model.TrustRegistryError
import ch.admin.foitt.wallet.platform.trustRegistry.domain.model.ValidateProtectedIssuanceAuthorizationTrustStatementError
import ch.admin.foitt.wallet.platform.trustRegistry.domain.model.toProcessProtectedIssuanceAuthorizationTrustStatementError
import ch.admin.foitt.wallet.platform.trustRegistry.domain.usecase.ProcessProtectedIssuanceAuthorizationTrustStatement
import ch.admin.foitt.wallet.platform.trustRegistry.domain.usecase.ProcessProtectedIssuanceTrustListStatement
import ch.admin.foitt.wallet.platform.trustRegistry.domain.usecase.ValidateProtectedIssuanceAuthorizationTrustStatement
import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Result
import com.github.michaelbull.result.coroutines.coroutineBinding
import com.github.michaelbull.result.getOr
import com.github.michaelbull.result.mapError
import javax.inject.Inject

class ProcessProtectedIssuanceAuthorizationTrustStatementImpl @Inject constructor(
    private val processProtectedIssuanceTrustListStatement: ProcessProtectedIssuanceTrustListStatement,
    private val validateProtectedIssuanceAuthorizationTrustStatement: ValidateProtectedIssuanceAuthorizationTrustStatement,
) : ProcessProtectedIssuanceAuthorizationTrustStatement {
    override suspend fun invoke(
        protectedIssuanceAuthorizationTrustStatement: Jwt?,
        actorDid: String,
        vct: String,
    ): Result<Unit, ProcessProtectedIssuanceAuthorizationTrustStatementError> = coroutineBinding {
        val protectedIssuance = processProtectedIssuanceTrustListStatement(
            issuerDid = actorDid,
            vct = vct,
        ).getOr(true)

        if (protectedIssuance) {
            checkAuthorizedIssuance(
                protectedIssuanceAuthorizationTrustStatement = protectedIssuanceAuthorizationTrustStatement,
                actorDid = actorDid,
                vct = vct,
            ).bind()
        }
    }

    private suspend fun checkAuthorizedIssuance(
        protectedIssuanceAuthorizationTrustStatement: Jwt?,
        actorDid: String,
        vct: String,
    ): Result<Unit, ProcessProtectedIssuanceAuthorizationTrustStatementError> = coroutineBinding {
        protectedIssuanceAuthorizationTrustStatement?.let {
            val piaTS = validateProtectedIssuanceAuthorizationTrustStatement(
                trustStatement = it,
                actorDid = actorDid,
            ).mapError(
                ValidateProtectedIssuanceAuthorizationTrustStatementError::toProcessProtectedIssuanceAuthorizationTrustStatementError
            ).bind()

            if (piaTS.protectedIssuanceAuthorizationObject.vct != vct) {
                Err(TrustRegistryError.createVctMismatchError()).bind()
            }
        } ?: Err(TrustRegistryError.createMissingPiaTSError()).bind()
    }
}
