package ch.admin.foitt.wallet.platform.appAttestation.domain.usecase.implementation

import ch.admin.foitt.didResolver.domain.DidResolverHelper
import ch.admin.foitt.openid4vc.domain.model.KeyStorageSecurityLevel
import ch.admin.foitt.openid4vc.domain.model.jwk.Jwk
import ch.admin.foitt.openid4vc.domain.model.jwk.hasSameCurveAs
import ch.admin.foitt.openid4vc.domain.model.jwt.Jwt
import ch.admin.foitt.openid4vc.domain.model.jwt.ValidateJwtError
import ch.admin.foitt.openid4vc.domain.usecase.jwt.ValidateJwt
import ch.admin.foitt.wallet.platform.appAttestation.domain.model.AttestationAlgorithm
import ch.admin.foitt.wallet.platform.appAttestation.domain.model.AttestationError
import ch.admin.foitt.wallet.platform.appAttestation.domain.model.KeyAttestationJwt
import ch.admin.foitt.wallet.platform.appAttestation.domain.model.ValidateKeyAttestationError
import ch.admin.foitt.wallet.platform.appAttestation.domain.model.toValidateKeyAttestationError
import ch.admin.foitt.wallet.platform.appAttestation.domain.usecase.ValidateKeyAttestation
import ch.admin.foitt.wallet.platform.environmentSetup.domain.repository.EnvironmentSetupRepository
import ch.admin.foitt.wallet.platform.utils.SafeJson
import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Result
import com.github.michaelbull.result.coroutines.coroutineBinding
import com.github.michaelbull.result.coroutines.runSuspendCatching
import com.github.michaelbull.result.get
import com.github.michaelbull.result.mapError
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.jsonPrimitive
import javax.inject.Inject

internal class ValidateKeyAttestationImpl @Inject constructor(
    private val validateJwt: ValidateJwt,
    private val didResolverHelper: DidResolverHelper,
    private val environmentSetupRepo: EnvironmentSetupRepository,
    private val safeJson: SafeJson,
) : ValidateKeyAttestation {
    override suspend fun invoke(
        originalJwk: Jwk,
        keyAttestationJwt: KeyAttestationJwt,
    ): Result<Jwt, ValidateKeyAttestationError> = coroutineBinding {
        val attestation = runSuspendCatching {
            Jwt(keyAttestationJwt.value)
        }.mapError { throwable ->
            AttestationError.createInvalidJwtError(throwable)
        }.bind()

        validateJwt(attestation).mapError(ValidateJwtError::toValidateKeyAttestationError).bind()

        val keyId = attestation.keyId ?: Err(AttestationError.createMissingKeyIdError()).bind()
        val did = didResolverHelper.getDidStringFromAbsoluteKeyId(keyId)
            .mapError { throwable -> AttestationError.createInvalidKeyIdError(throwable) }
            .bind()

        when {
            did !in environmentSetupRepo.attestationsServiceTrustedDids -> Err(AttestationError.createUntrustedDidError()).bind()
            attestation.type != SUPPORTED_ATTESTATION_TYPE -> Err(AttestationError.createUnsupportedTypeError()).bind()
            AttestationAlgorithm.fromJwt(attestation) == null -> Err(AttestationError.createUnsupportedAlgorithmError()).bind()
            attestation.issuedAt == null -> Err(AttestationError.createMissingIssuedAtError()).bind()
            attestation.expInstant == null -> Err(AttestationError.createMissingExpirationError()).bind()
        }

        val attestedKeys = attestation.payloadJson[KEY_ATTESTED_KEYS] as? JsonArray
            ?: Err(AttestationError.createMissingAttestedKeyError()).bind()
        val attestedKey = attestedKeys.firstOrNull() ?: Err(AttestationError.createMissingAttestedKeyError()).bind()
        val attestedJwk = safeJson.safeDecodeElementTo<Jwk>(attestedKey).get()
            ?: Err(AttestationError.createInvalidAttestedJwkError()).bind()

        if (!attestedJwk.hasSameCurveAs(originalJwk)) {
            Err(AttestationError.createAttestedKeyMismatchError()).bind()
        }

        attestation.hasValidKeyStorageValues().bind()

        attestation
    }

    private suspend fun Jwt.hasValidKeyStorageValues(): Result<Unit, ValidateKeyAttestationError> = coroutineBinding {
        val keyStorage: JsonArray = (payloadJson[KEY_KEY_STORAGE] as? JsonArray)
            ?: Err(AttestationError.createMissingKeyStorageError()).bind()

        if (keyStorage.any {
                runSuspendCatching {
                    KeyStorageSecurityLevel.get(it.jsonPrimitive.content) == null
                }.mapError { throwable -> AttestationError.createInvalidKeyStorageError(throwable) }.bind()
            }
        ) {
            Err(AttestationError.createUnsupportedKeyStorageError()).bind()
        }
    }

    companion object {
        private const val SUPPORTED_ATTESTATION_TYPE = "key-attestation+jwt"
        private const val KEY_ATTESTED_KEYS = "attested_keys"
        private const val KEY_KEY_STORAGE = "key_storage"
    }
}
