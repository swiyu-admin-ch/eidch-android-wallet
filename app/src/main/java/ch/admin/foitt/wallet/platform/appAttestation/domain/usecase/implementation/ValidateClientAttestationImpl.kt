package ch.admin.foitt.wallet.platform.appAttestation.domain.usecase.implementation

import ch.admin.foitt.didResolver.domain.DidResolverHelper
import ch.admin.foitt.openid4vc.domain.model.jwk.Jwk
import ch.admin.foitt.openid4vc.domain.model.jwk.hasSameCurveAs
import ch.admin.foitt.openid4vc.domain.model.jwt.Jwt
import ch.admin.foitt.openid4vc.domain.model.jwt.ValidateJwtError
import ch.admin.foitt.openid4vc.domain.usecase.jwt.ValidateJwt
import ch.admin.foitt.wallet.platform.appAttestation.domain.model.AttestationAlgorithm
import ch.admin.foitt.wallet.platform.appAttestation.domain.model.AttestationError
import ch.admin.foitt.wallet.platform.appAttestation.domain.model.ClientAttestation
import ch.admin.foitt.wallet.platform.appAttestation.domain.model.ClientAttestationResponse
import ch.admin.foitt.wallet.platform.appAttestation.domain.model.ValidateClientAttestationError
import ch.admin.foitt.wallet.platform.appAttestation.domain.model.toValidateClientAttestationError
import ch.admin.foitt.wallet.platform.appAttestation.domain.usecase.ValidateClientAttestation
import ch.admin.foitt.wallet.platform.environmentSetup.domain.repository.EnvironmentSetupRepository
import ch.admin.foitt.wallet.platform.utils.SafeJson
import ch.admin.foitt.wallet.platform.utils.toBase64StringUrlEncodedWithoutPadding
import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Result
import com.github.michaelbull.result.coroutines.coroutineBinding
import com.github.michaelbull.result.coroutines.runSuspendCatching
import com.github.michaelbull.result.get
import com.github.michaelbull.result.mapError
import com.github.michaelbull.result.onErr
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.erdtman.jcs.JsonCanonicalizer
import timber.log.Timber
import javax.inject.Inject

class ValidateClientAttestationImpl @Inject constructor(
    private val validateJwt: ValidateJwt,
    private val didResolverHelper: DidResolverHelper,
    private val environmentSetupRepo: EnvironmentSetupRepository,
    private val safeJson: SafeJson,
) : ValidateClientAttestation {
    override suspend operator fun invoke(
        keyStoreAlias: String,
        originalJwk: Jwk,
        clientAttestationResponse: ClientAttestationResponse,
    ): Result<ClientAttestation, ValidateClientAttestationError> = coroutineBinding {
        val attestation = runSuspendCatching {
            Jwt(clientAttestationResponse.clientAttestation)
        }.mapError { throwable -> AttestationError.createInvalidJwtError(throwable) }.bind()

        validateJwt(attestation).mapError(ValidateJwtError::toValidateClientAttestationError).bind()

        val keyId = attestation.keyId ?: Err(AttestationError.createMissingKeyIdError()).bind()
        val did = didResolverHelper.getDidStringFromAbsoluteKeyId(keyId)
            .mapError { throwable -> AttestationError.createInvalidKeyIdError(throwable) }
            .bind()

        val walletName = runSuspendCatching {
            attestation.payloadJson[KEY_WALLET_NAME]?.jsonPrimitive?.content
        }.mapError { throwable -> AttestationError.createGeneralError(throwable) }.bind()

        when {
            did !in environmentSetupRepo.attestationsServiceTrustedDids -> Err(AttestationError.createUntrustedDidError()).bind()
            attestation.type != SUPPORTED_ATTESTATION_TYPE -> Err(AttestationError.createUnsupportedTypeError()).bind()
            AttestationAlgorithm.fromJwt(attestation) == null -> Err(AttestationError.createUnsupportedAlgorithmError()).bind()
            // Our own spec does not define an iat field for client attestation
            // attestation.issuedAt == null -> Err(AttestationError.createMissingIssuedAtError()).bind()
            attestation.expInstant == null -> Err(AttestationError.createMissingExpirationError()).bind()
            attestation.nbfInstant == null -> Err(AttestationError.createMissingNotBeforeError()).bind()
            walletName != environmentSetupRepo.appId -> Err(AttestationError.createInvalidWalletNameError()).bind()
        }

        val attestedKey = runSuspendCatching {
            attestation.payloadJson[KEY_CONFIRMATION]?.jsonObject?.get(KEY_JWK)
        }.mapError { throwable -> AttestationError.createGeneralError(throwable) }.bind()
            ?: Err(AttestationError.createMissingConfirmationKeyError()).bind()
        val attestedJwk = safeJson.safeDecodeElementTo<Jwk>(attestedKey).get()
            ?: Err(AttestationError.createInvalidAttestedJwkError()).bind()

        if (!attestedJwk.hasSameCurveAs(originalJwk)) {
            Err(AttestationError.createAttestedKeyMismatchError()).bind()
        }

        val attestedDidJwk = "did:jwk:" + JsonCanonicalizer(attestedKey.toString())
            .encodedUTF8
            .toBase64StringUrlEncodedWithoutPadding()

        if (attestedDidJwk != attestation.subject) {
            Err(AttestationError.createSubjectKeyMismatchError()).bind()
        }

        ClientAttestation(keyStoreAlias, attestation)
    }.onErr { error ->
        Timber.e(t = error.errorOccurrence.throwable, message = "validate client attestation error: $error")
    }

    companion object {
        private const val SUPPORTED_ATTESTATION_TYPE = "oauth-client-attestation+jwt"
        private const val KEY_WALLET_NAME = "wallet_name"
        private const val KEY_CONFIRMATION = "cnf"
        private const val KEY_JWK = "jwk"
    }
}
