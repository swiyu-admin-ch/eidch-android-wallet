package ch.admin.foitt.wallet.platform.trustRegistry.domain.usecase.implementation

import ch.admin.foitt.openid4vc.domain.model.SignatureAlgorithm
import ch.admin.foitt.openid4vc.domain.model.jwt.Jwt
import ch.admin.foitt.wallet.platform.database.domain.model.DisplayLanguage
import ch.admin.foitt.wallet.platform.trustRegistry.domain.model.IsTrustedDidError
import ch.admin.foitt.wallet.platform.trustRegistry.domain.model.NonComplianceTrustListStatement
import ch.admin.foitt.wallet.platform.trustRegistry.domain.model.NonComplianceTrustListStatement.Companion.CLAIM_NAME_ACTOR
import ch.admin.foitt.wallet.platform.trustRegistry.domain.model.NonComplianceTrustListStatement.Companion.CLAIM_NAME_NON_COMPLIANT_ACTORS
import ch.admin.foitt.wallet.platform.trustRegistry.domain.model.NonComplianceTrustListStatement.Companion.CLAIM_NAME_REASON
import ch.admin.foitt.wallet.platform.trustRegistry.domain.model.NonComplianceTrustListStatement.Companion.TYPE
import ch.admin.foitt.wallet.platform.trustRegistry.domain.model.TrustRegistryError
import ch.admin.foitt.wallet.platform.trustRegistry.domain.model.TrustStatementV2.Companion.CLAIM_NAME_JTI
import ch.admin.foitt.wallet.platform.trustRegistry.domain.model.TrustStatementV2.Companion.CLAIM_NAME_PROFILE_VERSION
import ch.admin.foitt.wallet.platform.trustRegistry.domain.model.ValidateNonComplianceTrustListStatementError
import ch.admin.foitt.wallet.platform.trustRegistry.domain.model.ValidateTrustStatementJwtError
import ch.admin.foitt.wallet.platform.trustRegistry.domain.model.ValidateTrustStatementStatusError
import ch.admin.foitt.wallet.platform.trustRegistry.domain.model.toTrustRegistryError
import ch.admin.foitt.wallet.platform.trustRegistry.domain.model.toValidateNonComplianceTrustListStatementError
import ch.admin.foitt.wallet.platform.trustRegistry.domain.usecase.IsTrustedDid
import ch.admin.foitt.wallet.platform.trustRegistry.domain.usecase.ValidateNonComplianceTrustListStatement
import ch.admin.foitt.wallet.platform.trustRegistry.domain.usecase.ValidateTrustStatementJwt
import ch.admin.foitt.wallet.platform.trustRegistry.domain.usecase.ValidateTrustStatementStatus
import ch.admin.foitt.wallet.platform.trustRegistry.domain.util.validateType
import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Result
import com.github.michaelbull.result.binding
import com.github.michaelbull.result.coroutines.coroutineBinding
import com.github.michaelbull.result.coroutines.runSuspendCatching
import com.github.michaelbull.result.mapError
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import javax.inject.Inject

class ValidateNonComplianceTrustListStatementImpl @Inject constructor(
    private val validateTrustStatementJwt: ValidateTrustStatementJwt,
    private val validateTrustStatementStatus: ValidateTrustStatementStatus,
    private val isTrustedDid: IsTrustedDid,
) : ValidateNonComplianceTrustListStatement {
    override suspend fun invoke(
        trustStatement: Jwt,
        actorDid: String,
    ): Result<NonComplianceTrustListStatement, ValidateNonComplianceTrustListStatementError> = coroutineBinding {
        validateTrustStatementJwt(
            trustStatement = trustStatement,
        ).mapError(ValidateTrustStatementJwtError::toValidateNonComplianceTrustListStatementError)
            .bind()

        val typ = trustStatement.validateType(TYPE).bind()

        val trustStatementStatusResult = validateTrustStatementStatus(
            trustStatement = trustStatement,
        ).mapError(ValidateTrustStatementStatusError::toValidateNonComplianceTrustListStatementError)
            .bind()

        isTrustedDid(
            keyId = trustStatementStatusResult.kid,
            trustStatementType = TYPE,
        ).mapError(IsTrustedDidError::toValidateNonComplianceTrustListStatementError)
            .bind()

        val alg = SignatureAlgorithm.fromStdName(trustStatement.algorithm)
            ?: Err(TrustRegistryError.createUnsupportedAlgorithmError()).bind()
        val iat = trustStatement.issuedAt ?: Err(TrustRegistryError.createMissingIssuedAtError()).bind()
        val exp = trustStatement.expInstant ?: Err(TrustRegistryError.createMissingExpirationError()).bind()

        runSuspendCatching {
            NonComplianceTrustListStatement(
                typ = typ,
                alg = alg,
                kid = trustStatementStatusResult.kid,
                profileVersion = trustStatement.signedJwt.header.getCustomParam(CLAIM_NAME_PROFILE_VERSION).toString(),
                jti = trustStatement.signedJwt.jwtClaimsSet.getStringClaim(CLAIM_NAME_JTI),
                iat = iat.epochSecond,
                exp = exp.epochSecond,
                status = trustStatementStatusResult.status,
                nonCompliantActors = trustStatement.payloadJson.toNonCompliantActors().bind(),
            )
        }.mapError(Throwable::toTrustRegistryError).bind()
    }

    private fun JsonObject.toNonCompliantActors():
        Result<List<NonComplianceTrustListStatement.NonCompliantActor>, ValidateNonComplianceTrustListStatementError> = binding {
        val actorsJson = this@toNonCompliantActors[CLAIM_NAME_NON_COMPLIANT_ACTORS]
            ?: Err(TrustRegistryError.createMissingNonCompliantActorsError()).bind()
        val actors = actorsJson.jsonArray

        actors.map { actorElement ->
            val actorJson = actorElement.jsonObject
            val baseReason = when (val reason = actorJson[CLAIM_NAME_REASON]) {
                null,
                JsonNull -> Err(TrustRegistryError.createMissingNonComplianceReasonError()).bind()
                is JsonObject -> Err(TrustRegistryError.createInvalidNonComplianceReasonError()).bind()
                else -> mapOf(DisplayLanguage.FALLBACK to reason.jsonPrimitive.content)
            }
            val localizedReasons = actorJson.mapNotNull { (key, value) ->
                if (key.startsWith("$CLAIM_NAME_REASON#")) {
                    val locale = key.split("#").getOrNull(1)
                    locale?.let { it to value.jsonPrimitive.content }
                } else {
                    null
                }
            }.toMap()
            val reason = (baseReason + localizedReasons).takeIf { it.isNotEmpty() }
            val actor = actorJson[CLAIM_NAME_ACTOR] ?: Err(TrustRegistryError.createMissingNonCompliantActorError()).bind()

            NonComplianceTrustListStatement.NonCompliantActor(
                actor = actor.jsonPrimitive.content,
                reason = reason,
            )
        }
    }
}
