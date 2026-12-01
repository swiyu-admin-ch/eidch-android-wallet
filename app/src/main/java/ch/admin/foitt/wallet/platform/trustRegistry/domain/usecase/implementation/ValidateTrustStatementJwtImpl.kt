package ch.admin.foitt.wallet.platform.trustRegistry.domain.usecase.implementation

import ch.admin.foitt.openid4vc.domain.model.SignatureAlgorithm
import ch.admin.foitt.openid4vc.domain.model.jwt.Jwt
import ch.admin.foitt.openid4vc.domain.model.jwt.ValidateJwtError
import ch.admin.foitt.openid4vc.domain.usecase.jwt.ValidateJwt
import ch.admin.foitt.wallet.platform.trustRegistry.domain.model.TrustRegistryError
import ch.admin.foitt.wallet.platform.trustRegistry.domain.model.TrustStatementV2.Companion.CLAIM_NAME_JTI
import ch.admin.foitt.wallet.platform.trustRegistry.domain.model.TrustStatementV2.Companion.CLAIM_NAME_PROFILE_VERSION
import ch.admin.foitt.wallet.platform.trustRegistry.domain.model.ValidateTrustStatementJwtError
import ch.admin.foitt.wallet.platform.trustRegistry.domain.model.toValidateTrustStatementJwtError
import ch.admin.foitt.wallet.platform.trustRegistry.domain.usecase.ValidateTrustStatementJwt
import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Result
import com.github.michaelbull.result.coroutines.coroutineBinding
import com.github.michaelbull.result.coroutines.runSuspendCatching
import com.github.michaelbull.result.mapError
import javax.inject.Inject

class ValidateTrustStatementJwtImpl @Inject constructor(
    private val validateJwt: ValidateJwt,
) : ValidateTrustStatementJwt {
    override suspend fun invoke(
        trustStatement: Jwt,
    ): Result<Unit, ValidateTrustStatementJwtError> = coroutineBinding {
        validateJwt(trustStatement).mapError(ValidateJwtError::toValidateTrustStatementJwtError).bind()

        val profileVersion = trustStatement.signedJwt.header.getCustomParam(CLAIM_NAME_PROFILE_VERSION)?.toString()
        val jti = runSuspendCatching {
            trustStatement.signedJwt.jwtClaimsSet.getStringClaim(CLAIM_NAME_JTI)
        }.mapError { throwable -> TrustRegistryError.createGeneralError(throwable) }.bind()
        when {
            profileVersion == null -> Err(TrustRegistryError.createMissingProfileVersionError()).bind()
            !profileVersion.startsWith(PROFILE_VERSION_PREFIX) -> Err(TrustRegistryError.createInvalidProfileVersionPrefixError()).bind()
            jti == null -> Err(TrustRegistryError.createMissingJtiError()).bind()
            !uuidV4Regex.matches(jti) -> Err(TrustRegistryError.createInvalidJtiError()).bind()
            trustStatement.issuedAt == null -> Err(TrustRegistryError.createMissingIssuedAtError()).bind()
            trustStatement.expInstant == null -> Err(TrustRegistryError.createMissingExpirationError()).bind()
            SignatureAlgorithm.fromStdName(trustStatement.algorithm) == null -> Err(
                TrustRegistryError.createUnsupportedAlgorithmError()
            ).bind()
        }
    }

    private companion object {
        const val PROFILE_VERSION_PREFIX = "swiss-profile-trust:"
        val uuidV4Regex = Regex(
            "^[0-9a-f]{8}-[0-9a-f]{4}-4[0-9a-f]{3}-[89ab][0-9a-f]{3}-[0-9a-f]{12}$",
            RegexOption.IGNORE_CASE
        )
    }
}
