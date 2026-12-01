package ch.admin.foitt.openid4vc.domain.usecase.implementation

import ch.admin.foitt.didResolver.domain.DidResolverHelper
import ch.admin.foitt.openid4vc.domain.model.anycredential.Validity
import ch.admin.foitt.openid4vc.domain.model.jwk.Jwk
import ch.admin.foitt.openid4vc.domain.model.jwt.Jwt
import ch.admin.foitt.openid4vc.domain.model.jwt.VerifyJwtSignatureError
import ch.admin.foitt.openid4vc.domain.model.jwt.VerifyJwtSignatureFromDidError
import ch.admin.foitt.openid4vc.domain.model.presentationRequest.ClientIdentifier
import ch.admin.foitt.openid4vc.domain.model.presentationRequest.RequestObject
import ch.admin.foitt.openid4vc.domain.model.presentationRequest.RequestObjectVerificationOutcome
import ch.admin.foitt.openid4vc.domain.model.vcSdJwt.VcSdJwtError
import ch.admin.foitt.openid4vc.domain.model.vcSdJwt.VerifyRequestObjectSignatureError
import ch.admin.foitt.openid4vc.domain.model.vcSdJwt.toVerifyRequestObjectSignatureError
import ch.admin.foitt.openid4vc.domain.usecase.VerifyRequestObjectSignature
import ch.admin.foitt.openid4vc.domain.usecase.jwt.VerifyJwtSignature
import ch.admin.foitt.openid4vc.domain.usecase.jwt.VerifyJwtSignatureFromDid
import ch.admin.foitt.openid4vc.utils.JsonParsingError
import ch.admin.foitt.openid4vc.utils.SafeJson
import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Result
import com.github.michaelbull.result.coroutines.coroutineBinding
import com.github.michaelbull.result.coroutines.runSuspendCatching
import com.github.michaelbull.result.mapError
import kotlinx.serialization.json.jsonObject
import javax.inject.Inject

internal class VerifyRequestObjectSignatureImpl @Inject constructor(
    private val didResolverHelper: DidResolverHelper,
    private val verifyJwtSignatureFromDid: VerifyJwtSignatureFromDid,
    private val verifyJwtSignature: VerifyJwtSignature,
    private val safeJson: SafeJson,
) : VerifyRequestObjectSignature {

    override suspend fun invoke(
        requestObject: RequestObject,
        trustedAttestationDids: List<String>,
    ): Result<RequestObjectVerificationOutcome, VerifyRequestObjectSignatureError> = coroutineBinding {
        val clientIdentifier = ClientIdentifier.fromRequestObject(requestObject)
            .mapError { throwable ->
                VcSdJwtError.createGeneralError(throwable = throwable)
            }.bind()
        val jwt = requestObject.jwt

        when (clientIdentifier.clientIdPrefix) {
            ClientIdentifier.ClientIdPrefix.DecentralizedIdentifier -> {
                verifyWithDid(
                    jwt = jwt,
                    clientIdentifier = clientIdentifier
                ).bind()
                RequestObjectVerificationOutcome.DID_PATH
            }

            ClientIdentifier.ClientIdPrefix.VerifierAttestationJwt -> {
                verifyWithAttestation(
                    jwt = jwt,
                    clientIdentifier = clientIdentifier,
                    trustedAttestationDids = trustedAttestationDids,
                ).bind()
            }
        }
    }

    private suspend fun verifyWithDid(
        jwt: Jwt,
        clientIdentifier: ClientIdentifier,
    ): Result<Unit, VerifyRequestObjectSignatureError> = coroutineBinding {
        val did = clientIdentifier.clientId
        if (!did.matches(DID_REGEX)) return@coroutineBinding Err(VcSdJwtError.createInvalidRequestObjectError()).bind<Unit>()

        val jwtKid = jwt.keyId ?: Err(VcSdJwtError.createMissingRequestObjectKeyIdError()).bind()
        val jwtDid = didResolverHelper.getDidStringFromAbsoluteKeyId(jwtKid)
            .mapError { throwable -> VcSdJwtError.createGeneralError(throwable = throwable) }
            .bind()
        if (jwtDid != did) return@coroutineBinding Err(VcSdJwtError.createInvalidRequestObjectError()).bind<Unit>()

        verifyJwtSignatureFromDid(kid = jwtKid, jwt = jwt)
            .mapError(VerifyJwtSignatureFromDidError::toVerifyRequestObjectSignatureError)
            .bind()
    }

    private suspend fun verifyWithAttestation(
        jwt: Jwt,
        clientIdentifier: ClientIdentifier,
        trustedAttestationDids: List<String>,
    ): Result<RequestObjectVerificationOutcome, VerifyRequestObjectSignatureError> = coroutineBinding {
        val attestationJwtRawString = jwt.signedJwt.header.getCustomParam("jwt") as? String
            ?: Err(VcSdJwtError.createMissingAttestationJwtError()).bind()

        val attestationJwt = runSuspendCatching {
            Jwt(attestationJwtRawString)
        }.mapError { throwable -> VcSdJwtError.createGeneralError(throwable) }.bind()

        when {
            attestationJwt.subject == null -> Err(VcSdJwtError.createMissingAttestationSubjectError()).bind()
            attestationJwt.subject != clientIdentifier.clientId -> Err(VcSdJwtError.createAttestationSubjectMismatchError()).bind()
            attestationJwt.jwtValidity != Validity.Valid -> Err(VcSdJwtError.createInvalidAttestationValidityError()).bind()
            attestationJwt.type != ATTESTATION_HEADER_TYP -> Err(VcSdJwtError.createInvalidAttestationTypeError()).bind()
        }

        val kid = attestationJwt.keyId
        val attestationSignatureDid = kid?.let { keyId ->
            val did = didResolverHelper.getDidStringFromAbsoluteKeyId(keyId)
                .mapError { throwable -> VcSdJwtError.createGeneralError(throwable = throwable) }
                .bind()

            verifyJwtSignatureFromDid(
                kid = keyId,
                jwt = attestationJwt,
            ).mapError(VerifyJwtSignatureFromDidError::toVerifyRequestObjectSignatureError)
                .bind()

            did
        }

        val requestObjectPublicKey = resolvePublicKeyFromAttestation(attestationJwt = attestationJwt).bind()

        // validate signature of request object jwt with the cnf of the attestation jwt
        verifyJwtSignature(jwt = jwt, publicKey = requestObjectPublicKey)
            .mapError(VerifyJwtSignatureError::toVerifyRequestObjectSignatureError)
            .bind()

        if (attestationSignatureDid !in trustedAttestationDids) {
            Err(VcSdJwtError.createUnverifiedVerifierError()).bind()
        }

        RequestObjectVerificationOutcome.ATTESTATION_TRUSTED
    }

    private suspend fun resolvePublicKeyFromAttestation(
        attestationJwt: Jwt,
    ): Result<Jwk, VerifyRequestObjectSignatureError> = coroutineBinding {
        val jwkJson = runSuspendCatching {
            checkNotNull(attestationJwt.payloadJson["cnf"]?.jsonObject["jwk"]?.jsonObject) { "No confirmation key found" }
        }.mapError { throwable -> VcSdJwtError.createMissingConfirmationKeyError(throwable) }.bind()

        safeJson.safeDecodeFromJsonElement<Jwk>(jwkJson)
            .mapError(JsonParsingError::toVerifyRequestObjectSignatureError).bind()
    }

    private companion object {
        const val ATTESTATION_HEADER_TYP = "verifier-attestation+jwt"
        val DID_REGEX = Regex("^did:[a-z0-9]+:[a-zA-Z0-9.\\-_:]+$")
    }
}
