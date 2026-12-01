package ch.admin.foitt.wallet.platform.versionEnforcement.domain.usecase.implementation

import ch.admin.foitt.didResolver.domain.DidResolverHelper
import ch.admin.foitt.errorhandling.domain.model.mapTo
import ch.admin.foitt.openid4vc.domain.model.SignatureAlgorithm
import ch.admin.foitt.openid4vc.domain.model.jwk.Jwk
import ch.admin.foitt.openid4vc.domain.model.jwt.ResolvePublicKeyError
import ch.admin.foitt.openid4vc.domain.model.jwt.VerifyJwtSignatureError
import ch.admin.foitt.openid4vc.domain.usecase.jwt.ResolvePublicKey
import ch.admin.foitt.openid4vc.domain.usecase.jwt.VerifyJwtSignature
import ch.admin.foitt.wallet.platform.environmentSetup.domain.repository.EnvironmentSetupRepository
import ch.admin.foitt.wallet.platform.utils.SafeJson
import ch.admin.foitt.wallet.platform.versionEnforcement.domain.model.FetchVersionEnforcementError
import ch.admin.foitt.wallet.platform.versionEnforcement.domain.model.JwsDetachedHeader
import ch.admin.foitt.wallet.platform.versionEnforcement.domain.model.VersionEnforcementError
import ch.admin.foitt.wallet.platform.versionEnforcement.domain.model.toFetchVersionEnforcementError
import ch.admin.foitt.wallet.platform.versionEnforcement.domain.usecase.VerifyDetachedJws
import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Ok
import com.github.michaelbull.result.Result
import com.github.michaelbull.result.binding
import com.github.michaelbull.result.coroutines.coroutineBinding
import com.github.michaelbull.result.coroutines.runSuspendCatching
import com.github.michaelbull.result.mapError
import com.nimbusds.jose.JWSObject
import javax.inject.Inject

internal class VerifyDetachedJwsImpl @Inject constructor(
    private val environmentSetupRepository: EnvironmentSetupRepository,
    private val didResolverHelper: DidResolverHelper,
    private val resolvePublicKey: ResolvePublicKey,
    private val verifyJwtSignature: VerifyJwtSignature,
    private val safeJson: SafeJson,
) : VerifyDetachedJws {

    override suspend fun invoke(jws: String, body: String): Result<Unit, FetchVersionEnforcementError> = coroutineBinding {
        val jwsObject = parseDetachedJws(jws).bind()
        val header = parseHeader(jwsObject).bind()
        validateHeader(header).bind()

        val kid = header.kid ?: Err(VersionEnforcementError.createMissingKeyIdError()).bind()
        val publicKey = resolveTrustedPublicKey(kid).bind()

        verifyDetachedSignature(jwsObject = jwsObject, body = body, publicKey = publicKey).bind()
    }

    private fun parseDetachedJws(jws: String): Result<JWSObject, FetchVersionEnforcementError> = binding {
        if (!jws.contains("..")) {
            Err(VersionEnforcementError.createJwsNotDetachedError()).bind()
        }
        runSuspendCatching {
            JWSObject.parse(jws)
        }.mapError { throwable -> VersionEnforcementError.createInvalidJwsError(throwable) }.bind()
    }

    private fun parseHeader(jwsObject: JWSObject): Result<JwsDetachedHeader, FetchVersionEnforcementError> {
        val headerString = jwsObject.header.toBase64URL().decodeToString()
        return safeJson.safeDecodeStringTo<JwsDetachedHeader>(headerString)
            .mapError { error -> error.mapTo(VersionEnforcementError::SignatureValidationError) }
    }

    private fun validateHeader(header: JwsDetachedHeader): Result<Unit, FetchVersionEnforcementError> {
        // RFC 7797 compliance
        if (header.b64 != false) {
            return Err(VersionEnforcementError.createInvalidB64HeaderError())
        }
        if (header.crit == null || ("b64" !in header.crit)) {
            return Err(VersionEnforcementError.createMissingB64CritHeaderError())
        }
        if (SignatureAlgorithm.fromStdName(header.alg) == null) {
            return Err(VersionEnforcementError.createUnsupportedAlgorithmError())
        }
        return Ok(Unit)
    }

    private suspend fun resolveTrustedPublicKey(kid: String): Result<Jwk, FetchVersionEnforcementError> = coroutineBinding {
        val did = didResolverHelper.getDidStringFromAbsoluteKeyId(kid)
            .mapError { throwable -> VersionEnforcementError.createInvalidKeyIdError(throwable) }.bind()

        if (did !in environmentSetupRepository.versionEnforcementTrustedDids) {
            Err(VersionEnforcementError.createUntrustedDidError()).bind()
        }

        resolvePublicKey(kid).mapError(ResolvePublicKeyError::toFetchVersionEnforcementError).bind()
    }

    private fun verifyDetachedSignature(
        jwsObject: JWSObject,
        body: String,
        publicKey: Jwk,
    ): Result<Unit, FetchVersionEnforcementError> = binding {
        val signingInput = (jwsObject.header.toBase64URL().toString() + ".")
            .toByteArray(Charsets.US_ASCII) + body.toByteArray(Charsets.UTF_8)

        verifyJwtSignature(
            header = jwsObject.header,
            signingInput = signingInput,
            signature = jwsObject.signature,
            publicKey = publicKey,
        ).mapError(VerifyJwtSignatureError::toFetchVersionEnforcementError).bind()
    }
}
