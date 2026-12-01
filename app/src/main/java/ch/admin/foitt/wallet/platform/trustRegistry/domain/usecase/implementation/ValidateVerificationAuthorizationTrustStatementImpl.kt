package ch.admin.foitt.wallet.platform.trustRegistry.domain.usecase.implementation

import ch.admin.foitt.openid4vc.domain.model.SignatureAlgorithm
import ch.admin.foitt.openid4vc.domain.model.jwt.Jwt
import ch.admin.foitt.wallet.platform.trustRegistry.domain.model.IsTrustedDidError
import ch.admin.foitt.wallet.platform.trustRegistry.domain.model.TrustRegistryError
import ch.admin.foitt.wallet.platform.trustRegistry.domain.model.TrustStatementV2.Companion.CLAIM_NAME_JTI
import ch.admin.foitt.wallet.platform.trustRegistry.domain.model.TrustStatementV2.Companion.CLAIM_NAME_PROFILE_VERSION
import ch.admin.foitt.wallet.platform.trustRegistry.domain.model.ValidateTrustStatementJwtError
import ch.admin.foitt.wallet.platform.trustRegistry.domain.model.ValidateTrustStatementStatusError
import ch.admin.foitt.wallet.platform.trustRegistry.domain.model.ValidateVerificationAuthorizationTrustStatementError
import ch.admin.foitt.wallet.platform.trustRegistry.domain.model.VerificationAuthorizationTrustStatement
import ch.admin.foitt.wallet.platform.trustRegistry.domain.model.VerificationAuthorizationTrustStatement.Companion.CLAIM_NAME_AUTHORIZED_FIELDS
import ch.admin.foitt.wallet.platform.trustRegistry.domain.model.VerificationAuthorizationTrustStatement.Companion.TYPE
import ch.admin.foitt.wallet.platform.trustRegistry.domain.model.toTrustRegistryError
import ch.admin.foitt.wallet.platform.trustRegistry.domain.model.toValidateVerificationAuthorizationTrustStatementError
import ch.admin.foitt.wallet.platform.trustRegistry.domain.usecase.IsTrustedDid
import ch.admin.foitt.wallet.platform.trustRegistry.domain.usecase.ValidateTrustStatementJwt
import ch.admin.foitt.wallet.platform.trustRegistry.domain.usecase.ValidateTrustStatementStatus
import ch.admin.foitt.wallet.platform.trustRegistry.domain.usecase.ValidateVerificationAuthorizationTrustStatement
import ch.admin.foitt.wallet.platform.trustRegistry.domain.util.validateSubject
import ch.admin.foitt.wallet.platform.trustRegistry.domain.util.validateType
import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Result
import com.github.michaelbull.result.binding
import com.github.michaelbull.result.coroutines.coroutineBinding
import com.github.michaelbull.result.coroutines.runSuspendCatching
import com.github.michaelbull.result.mapError
import com.github.michaelbull.result.runCatching
import javax.inject.Inject

internal class ValidateVerificationAuthorizationTrustStatementImpl @Inject constructor(
    private val validateTrustStatementJwt: ValidateTrustStatementJwt,
    private val validateTrustStatementStatus: ValidateTrustStatementStatus,
    private val isTrustedDid: IsTrustedDid,
) : ValidateVerificationAuthorizationTrustStatement {
    override suspend fun invoke(
        trustStatement: Jwt,
        actorDid: String
    ): Result<VerificationAuthorizationTrustStatement, ValidateVerificationAuthorizationTrustStatementError> = coroutineBinding {
        validateTrustStatementJwt(
            trustStatement = trustStatement
        ).mapError(ValidateTrustStatementJwtError::toValidateVerificationAuthorizationTrustStatementError)
            .bind()

        val type = trustStatement.validateType(TYPE).bind()
        val sub = trustStatement.validateSubject(actorDid).bind()

        val trustStatementStatusResult = validateTrustStatementStatus(
            trustStatement = trustStatement,
        ).mapError(ValidateTrustStatementStatusError::toValidateVerificationAuthorizationTrustStatementError)
            .bind()

        isTrustedDid(
            keyId = trustStatementStatusResult.kid,
            trustStatementType = TYPE,
        ).mapError(IsTrustedDidError::toValidateVerificationAuthorizationTrustStatementError)
            .bind()

        val authorizedFields = getAuthorizedFields(trustStatement).bind()

        val alg = SignatureAlgorithm.fromStdName(trustStatement.algorithm)
            ?: Err(TrustRegistryError.createUnsupportedAlgorithmError()).bind()
        val iat = trustStatement.issuedAt ?: Err(TrustRegistryError.createMissingIssuedAtError()).bind()
        val exp = trustStatement.expInstant ?: Err(TrustRegistryError.createMissingExpirationError()).bind()

        runSuspendCatching {
            VerificationAuthorizationTrustStatement(
                typ = type,
                alg = alg,
                kid = trustStatementStatusResult.kid,
                profileVersion = trustStatement.signedJwt.header.getCustomParam(CLAIM_NAME_PROFILE_VERSION).toString(),
                jti = trustStatement.signedJwt.jwtClaimsSet.getStringClaim(CLAIM_NAME_JTI),
                iat = iat.epochSecond,
                exp = exp.epochSecond,
                sub = sub,
                status = trustStatementStatusResult.status,
                authorizedFields = authorizedFields,
            )
        }.mapError(Throwable::toTrustRegistryError).bind()
    }

    private fun getAuthorizedFields(
        trustStatement: Jwt,
    ): Result<Set<String>, ValidateVerificationAuthorizationTrustStatementError> = binding {
        val claimsSet = trustStatement.signedJwt.jwtClaimsSet
        val fields = runCatching {
            claimsSet.getListClaim(CLAIM_NAME_AUTHORIZED_FIELDS)?.map { it as String }
        }.mapError(Throwable::toTrustRegistryError).bind()
        if (fields.isNullOrEmpty()) {
            Err(TrustRegistryError.createMissingAuthorizedFieldsError()).bind()
        }
        fields.toSet()
    }
}
