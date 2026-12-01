package ch.admin.foitt.wallet.platform.credentialPresentation.domain.usecase.implementation

import ch.admin.foitt.openid4vc.domain.model.SignatureAlgorithm
import ch.admin.foitt.openid4vc.domain.model.jwt.Jwt
import ch.admin.foitt.wallet.platform.credentialPresentation.domain.usecase.ValidateVerificationQueryPublicStatement
import ch.admin.foitt.wallet.platform.database.domain.model.DisplayLanguage
import ch.admin.foitt.wallet.platform.trustRegistry.domain.model.IsTrustedDidError
import ch.admin.foitt.wallet.platform.trustRegistry.domain.model.TrustRegistryError
import ch.admin.foitt.wallet.platform.trustRegistry.domain.model.ValidateTrustStatementJwtError
import ch.admin.foitt.wallet.platform.trustRegistry.domain.model.ValidateVqPsError
import ch.admin.foitt.wallet.platform.trustRegistry.domain.model.VerificationQueryPublicStatement
import ch.admin.foitt.wallet.platform.trustRegistry.domain.model.VerificationQueryPublicStatement.Companion.CLAIM_NAME_JTI
import ch.admin.foitt.wallet.platform.trustRegistry.domain.model.VerificationQueryPublicStatement.Companion.CLAIM_NAME_PROFILE_VERSION
import ch.admin.foitt.wallet.platform.trustRegistry.domain.model.VerificationQueryPublicStatement.Companion.CLAIM_NAME_PURPOSE_DESCRIPTION
import ch.admin.foitt.wallet.platform.trustRegistry.domain.model.VerificationQueryPublicStatement.Companion.CLAIM_NAME_PURPOSE_NAME
import ch.admin.foitt.wallet.platform.trustRegistry.domain.model.VerificationQueryPublicStatement.Companion.CLAIM_NAME_REQUEST
import ch.admin.foitt.wallet.platform.trustRegistry.domain.model.VerificationQueryPublicStatement.Companion.TYPE
import ch.admin.foitt.wallet.platform.trustRegistry.domain.model.VqPsRequest
import ch.admin.foitt.wallet.platform.trustRegistry.domain.model.VqPsRequest.Companion.TYPE_DCQL
import ch.admin.foitt.wallet.platform.trustRegistry.domain.model.toTrustRegistryError
import ch.admin.foitt.wallet.platform.trustRegistry.domain.model.toValidateVqPsError
import ch.admin.foitt.wallet.platform.trustRegistry.domain.usecase.IsTrustedDid
import ch.admin.foitt.wallet.platform.trustRegistry.domain.usecase.ValidateTrustStatementJwt
import ch.admin.foitt.wallet.platform.trustRegistry.domain.util.validateSubject
import ch.admin.foitt.wallet.platform.trustRegistry.domain.util.validateType
import ch.admin.foitt.wallet.platform.utils.JsonParsingError
import ch.admin.foitt.wallet.platform.utils.SafeJson
import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Result
import com.github.michaelbull.result.coroutines.coroutineBinding
import com.github.michaelbull.result.coroutines.runSuspendCatching
import com.github.michaelbull.result.mapError
import kotlinx.serialization.json.jsonPrimitive
import javax.inject.Inject

class ValidateVerificationQueryPublicStatementImpl @Inject constructor(
    private val validateTrustStatementJwt: ValidateTrustStatementJwt,
    private val isTrustedDid: IsTrustedDid,
    private val safeJson: SafeJson,
) : ValidateVerificationQueryPublicStatement {
    override suspend fun invoke(
        jwt: Jwt,
        actorDid: String,
    ): Result<VerificationQueryPublicStatement, ValidateVqPsError> = coroutineBinding {
        validateTrustStatementJwt(jwt)
            .mapError(ValidateTrustStatementJwtError::toValidateVqPsError)
            .bind()

        val typ = jwt.validateType(TYPE).bind()
        val sub = jwt.validateSubject(actorDid).bind()

        val keyId = jwt.keyId ?: Err(TrustRegistryError.createMissingKeyIdError()).bind()
        isTrustedDid(
            keyId = keyId,
            trustStatementType = TYPE,
        ).mapError(IsTrustedDidError::toValidateVqPsError)
            .bind()

        val requestJson = jwt.payloadJson[CLAIM_NAME_REQUEST]
            ?: Err(TrustRegistryError.createMissingVqPsRequestClaimError()).bind()
        val vqPsRequest = safeJson.safeDecodeElementTo<VqPsRequest>(requestJson)
            .mapError(JsonParsingError::toValidateVqPsError)
            .bind()
        if (vqPsRequest.type != TYPE_DCQL) {
            Err(TrustRegistryError.createUnsupportedVqPsRequestTypeError()).bind()
        }

        val alg = SignatureAlgorithm.fromStdName(jwt.algorithm)
            ?: Err(TrustRegistryError.createUnsupportedAlgorithmError()).bind()
        val iat = jwt.issuedAt ?: Err(TrustRegistryError.createMissingIssuedAtError()).bind()
        val exp = jwt.expInstant ?: Err(TrustRegistryError.createMissingExpirationError()).bind()

        runSuspendCatching {
            VerificationQueryPublicStatement(
                typ = typ,
                alg = alg,
                kid = keyId,
                profileVersion = jwt.signedJwt.header.getCustomParam(CLAIM_NAME_PROFILE_VERSION).toString(),
                jti = jwt.signedJwt.jwtClaimsSet.getStringClaim(CLAIM_NAME_JTI),
                iat = iat.epochSecond,
                exp = exp.epochSecond,
                sub = sub,
                purposeName = mapClaims(jwt, CLAIM_NAME_PURPOSE_NAME),
                purposeDescription = mapClaims(jwt, CLAIM_NAME_PURPOSE_DESCRIPTION),
                request = vqPsRequest
            )
        }.mapError(Throwable::toTrustRegistryError).bind()
    }

    private fun mapClaims(jwt: Jwt, claimName: String): Map<String, String> =
        jwt.payloadJson.mapNotNull { (key, value) ->
            if (key == claimName || key.startsWith("$claimName#")) {
                val locale = key.split("#").getOrNull(1) ?: DisplayLanguage.FALLBACK
                Pair(locale, value.jsonPrimitive.content)
            } else {
                null
            }
        }.toMap()
}
