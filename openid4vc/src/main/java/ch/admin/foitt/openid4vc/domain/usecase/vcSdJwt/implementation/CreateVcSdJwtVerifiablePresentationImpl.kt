package ch.admin.foitt.openid4vc.domain.usecase.vcSdJwt.implementation

import ch.admin.foitt.openid4vc.di.DefaultDispatcher
import ch.admin.foitt.openid4vc.domain.model.SigningAlgorithm
import ch.admin.foitt.openid4vc.domain.model.jwk.Jwk
import ch.admin.foitt.openid4vc.domain.model.keyBinding.GetKeyPairForKeyBindingError
import ch.admin.foitt.openid4vc.domain.model.keyBinding.KeyBinding
import ch.admin.foitt.openid4vc.domain.model.presentationRequest.AuthorizationRequest
import ch.admin.foitt.openid4vc.domain.model.presentationRequest.CreateVcSdJwtVerifiablePresentationError
import ch.admin.foitt.openid4vc.domain.model.presentationRequest.PresentationFlowContext
import ch.admin.foitt.openid4vc.domain.model.presentationRequest.PresentationRequestError
import ch.admin.foitt.openid4vc.domain.model.presentationRequest.PresentationResponseMode
import ch.admin.foitt.openid4vc.domain.model.presentationRequest.toCreateVcSdJwtVerifiablePresentationError
import ch.admin.foitt.openid4vc.domain.model.toJWSAlgorithm
import ch.admin.foitt.openid4vc.domain.model.vcSdJwt.VcSdJwtCredential
import ch.admin.foitt.openid4vc.domain.usecase.GetKeyPairForKeyBinding
import ch.admin.foitt.openid4vc.domain.usecase.vcSdJwt.CreateVcSdJwtVerifiablePresentation
import ch.admin.foitt.openid4vc.utils.JsonParsingError
import ch.admin.foitt.openid4vc.utils.SafeJson
import ch.admin.foitt.openid4vc.utils.createDigest
import com.github.michaelbull.result.Result
import com.github.michaelbull.result.coroutines.coroutineBinding
import com.github.michaelbull.result.coroutines.runSuspendCatching
import com.github.michaelbull.result.mapError
import com.github.michaelbull.result.toErrorIfNull
import com.nimbusds.jose.JOSEObjectType
import com.nimbusds.jose.JWSHeader
import com.nimbusds.jose.crypto.ECDSASigner
import com.nimbusds.jose.jwk.Curve
import com.nimbusds.jwt.JWTClaimsSet
import com.nimbusds.jwt.SignedJWT
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import java.time.Instant
import javax.inject.Inject

internal class CreateVcSdJwtVerifiablePresentationImpl @Inject constructor(
    private val safeJson: SafeJson,
    private val getKeyPairForKeyBinding: GetKeyPairForKeyBinding,
    @param:DefaultDispatcher private val defaultDispatcher: CoroutineDispatcher,
) : CreateVcSdJwtVerifiablePresentation {
    override suspend fun invoke(
        credential: VcSdJwtCredential,
        keyBinding: KeyBinding?,
        authorizationRequest: AuthorizationRequest,
        presentationContext: PresentationFlowContext,
    ): Result<String, CreateVcSdJwtVerifiablePresentationError> = withContext(defaultDispatcher) {
        coroutineBinding {
            val sdJwtWithDisclosures = runSuspendCatching {
                credential.createVerifiableCredential(presentationContext.presentationPaths)
            }.mapError(Throwable::toCreateVcSdJwtVerifiablePresentationError)
                .bind()

            if (keyBinding != null) {
                val base64UrlEncodedSdHash = runSuspendCatching {
                    sdJwtWithDisclosures.createDigest(credential.digestAlgorithm)
                }.mapError(Throwable::toCreateVcSdJwtVerifiablePresentationError)
                    .bind()

                val keyPair = getKeyPairForKeyBinding(keyBinding)
                    .mapError(GetKeyPairForKeyBindingError::toCreateVcSdJwtVerifiablePresentationError)
                    .bind()

                val keyBindingJwt = createKeyBindingJwt(
                    keyBindingAlgorithm = keyBinding.algorithm,
                    base64UrlEncodedSdHash = base64UrlEncodedSdHash,
                    authorizationRequest = authorizationRequest,
                    presentationContext = presentationContext
                ).bind()

                val jwk = getKeyBindingJwk(credential).bind()
                val signer = ECDSASigner(keyPair.private, Curve(jwk.crv))
                keyBindingJwt.sign(signer)
                val keyBindingJwtString = keyBindingJwt.serialize()

                sdJwtWithDisclosures + keyBindingJwtString
            } else {
                sdJwtWithDisclosures
            }
        }
    }

    private fun createKeyBindingJwt(
        keyBindingAlgorithm: SigningAlgorithm,
        base64UrlEncodedSdHash: String,
        authorizationRequest: AuthorizationRequest,
        presentationContext: PresentationFlowContext,
    ): Result<SignedJWT, CreateVcSdJwtVerifiablePresentationError> = runSuspendCatching {
        val jwtHeader = JWSHeader.Builder(keyBindingAlgorithm.toJWSAlgorithm())
            .type(JOSEObjectType(HEADER_TYPE))
            .build()

        val audClaimValue = getAudClaimValue(authorizationRequest, presentationContext)

        val jwtBody = JWTClaimsSet.Builder()
            .claim(CLAIM_KEY_SD_HASH, base64UrlEncodedSdHash)
            .claim(CLAIM_KEY_AUD, audClaimValue)
            .claim(CLAIM_KEY_NONCE, authorizationRequest.nonce)
            .claim(CLAIM_KEY_IAT, Instant.now().epochSecond)
            .build()

        SignedJWT(jwtHeader, jwtBody)
    }.mapError(Throwable::toCreateVcSdJwtVerifiablePresentationError)

    private fun getAudClaimValue(
        authorizationRequest: AuthorizationRequest,
        presentationContext: PresentationFlowContext,
    ): String {
        return if (authorizationRequest.responseMode == PresentationResponseMode.DC_API_JWT.value) {
            val origin = presentationContext.proximityOrigin ?: error("origin must be provided for DC_API_JWT response mode")
            "origin:$origin"
        } else {
            authorizationRequest.clientIdentifier.raw
        }
    }

    private suspend fun getKeyBindingJwk(
        credential: VcSdJwtCredential
    ): Result<Jwk, CreateVcSdJwtVerifiablePresentationError> = coroutineBinding {
        val cnfJwk = runSuspendCatching {
            credential.cnfJwk
        }.mapError(Throwable::toCreateVcSdJwtVerifiablePresentationError)
            .toErrorIfNull {
                PresentationRequestError.createMissingCnfJwkError()
            }.bind()

        safeJson.safeDecodeFromJsonElement<Jwk>(cnfJwk)
            .mapError(JsonParsingError::toCreateVcSdJwtVerifiablePresentationError).bind()
    }

    companion object {
        const val HEADER_TYPE = "kb+jwt"
        const val CLAIM_KEY_SD_HASH = "sd_hash"
        const val CLAIM_KEY_AUD = "aud"
        const val CLAIM_KEY_NONCE = "nonce"
        const val CLAIM_KEY_IAT = "iat"
    }
}
