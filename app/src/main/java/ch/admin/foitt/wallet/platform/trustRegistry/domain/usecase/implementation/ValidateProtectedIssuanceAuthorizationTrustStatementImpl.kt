package ch.admin.foitt.wallet.platform.trustRegistry.domain.usecase.implementation

import ch.admin.foitt.openid4vc.domain.model.SignatureAlgorithm
import ch.admin.foitt.openid4vc.domain.model.jwt.Jwt
import ch.admin.foitt.wallet.platform.trustRegistry.domain.model.IsTrustedDidError
import ch.admin.foitt.wallet.platform.trustRegistry.domain.model.ProtectedIssuanceAuthorizationObject
import ch.admin.foitt.wallet.platform.trustRegistry.domain.model.ProtectedIssuanceAuthorizationTrustStatement
import ch.admin.foitt.wallet.platform.trustRegistry.domain.model.ProtectedIssuanceAuthorizationTrustStatement.Companion.CLAIM_NAME_CAN_ISSUE
import ch.admin.foitt.wallet.platform.trustRegistry.domain.model.ProtectedIssuanceAuthorizationTrustStatement.Companion.TYPE
import ch.admin.foitt.wallet.platform.trustRegistry.domain.model.TrustRegistryError
import ch.admin.foitt.wallet.platform.trustRegistry.domain.model.TrustStatementV2.Companion.CLAIM_NAME_JTI
import ch.admin.foitt.wallet.platform.trustRegistry.domain.model.TrustStatementV2.Companion.CLAIM_NAME_PROFILE_VERSION
import ch.admin.foitt.wallet.platform.trustRegistry.domain.model.ValidateProtectedIssuanceAuthorizationTrustStatementError
import ch.admin.foitt.wallet.platform.trustRegistry.domain.model.ValidateTrustStatementJwtError
import ch.admin.foitt.wallet.platform.trustRegistry.domain.model.ValidateTrustStatementStatusError
import ch.admin.foitt.wallet.platform.trustRegistry.domain.model.toTrustRegistryError
import ch.admin.foitt.wallet.platform.trustRegistry.domain.model.toValidateProtectedIssuanceAuthorizationTrustStatementError
import ch.admin.foitt.wallet.platform.trustRegistry.domain.usecase.IsTrustedDid
import ch.admin.foitt.wallet.platform.trustRegistry.domain.usecase.ValidateProtectedIssuanceAuthorizationTrustStatement
import ch.admin.foitt.wallet.platform.trustRegistry.domain.usecase.ValidateTrustStatementJwt
import ch.admin.foitt.wallet.platform.trustRegistry.domain.usecase.ValidateTrustStatementStatus
import ch.admin.foitt.wallet.platform.trustRegistry.domain.util.validateSubject
import ch.admin.foitt.wallet.platform.trustRegistry.domain.util.validateType
import ch.admin.foitt.wallet.platform.utils.JsonParsingError
import ch.admin.foitt.wallet.platform.utils.SafeJson
import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Result
import com.github.michaelbull.result.coroutines.coroutineBinding
import com.github.michaelbull.result.coroutines.runSuspendCatching
import com.github.michaelbull.result.mapError
import javax.inject.Inject

class ValidateProtectedIssuanceAuthorizationTrustStatementImpl @Inject constructor(
    private val validateTrustStatementJwt: ValidateTrustStatementJwt,
    private val validateTrustStatementStatus: ValidateTrustStatementStatus,
    private val isTrustedDid: IsTrustedDid,
    private val safeJson: SafeJson,
) : ValidateProtectedIssuanceAuthorizationTrustStatement {
    override suspend fun invoke(
        trustStatement: Jwt,
        actorDid: String,
    ): Result<ProtectedIssuanceAuthorizationTrustStatement, ValidateProtectedIssuanceAuthorizationTrustStatementError> = coroutineBinding {
        validateTrustStatementJwt(
            trustStatement = trustStatement
        ).mapError(ValidateTrustStatementJwtError::toValidateProtectedIssuanceAuthorizationTrustStatementError)
            .bind()

        val typ = trustStatement.validateType(TYPE).bind()
        val sub = trustStatement.validateSubject(actorDid).bind()

        val trustStatementStatusResult = validateTrustStatementStatus(
            trustStatement = trustStatement,
        ).mapError(ValidateTrustStatementStatusError::toValidateProtectedIssuanceAuthorizationTrustStatementError)
            .bind()

        isTrustedDid(
            keyId = trustStatementStatusResult.kid,
            trustStatementType = TYPE,
        ).mapError(IsTrustedDidError::toValidateProtectedIssuanceAuthorizationTrustStatementError)
            .bind()

        val canIssue = trustStatement.payloadJson[CLAIM_NAME_CAN_ISSUE]
            ?: Err(TrustRegistryError.createMissingCanIssueError()).bind()
        val protectedIssuanceAuthorizationObject = safeJson.safeDecodeElementTo<ProtectedIssuanceAuthorizationObject>(canIssue)
            .mapError(JsonParsingError::toValidateProtectedIssuanceAuthorizationTrustStatementError)
            .bind()

        val alg = SignatureAlgorithm.fromStdName(trustStatement.algorithm)
            ?: Err(TrustRegistryError.createUnsupportedAlgorithmError()).bind()
        val iat = trustStatement.issuedAt ?: Err(TrustRegistryError.createMissingIssuedAtError()).bind()
        val exp = trustStatement.expInstant ?: Err(TrustRegistryError.createMissingExpirationError()).bind()

        runSuspendCatching {
            ProtectedIssuanceAuthorizationTrustStatement(
                typ = typ,
                alg = alg,
                kid = trustStatementStatusResult.kid,
                profileVersion = trustStatement.signedJwt.header.getCustomParam(CLAIM_NAME_PROFILE_VERSION).toString(),
                jti = trustStatement.signedJwt.jwtClaimsSet.getStringClaim(CLAIM_NAME_JTI),
                iat = iat.epochSecond,
                exp = exp.epochSecond,
                sub = sub,
                status = trustStatementStatusResult.status,
                protectedIssuanceAuthorizationObject = protectedIssuanceAuthorizationObject,
            )
        }.mapError(Throwable::toTrustRegistryError).bind()
    }
}
