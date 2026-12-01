package ch.admin.foitt.openid4vc.domain.usecase.jwe.implementation

import ch.admin.foitt.openid4vc.domain.model.jwe.CreateJWEError
import ch.admin.foitt.openid4vc.domain.model.jwe.JWEError
import ch.admin.foitt.openid4vc.domain.model.jwk.Jwk
import ch.admin.foitt.openid4vc.domain.usecase.jwe.CreateJWE
import com.github.michaelbull.result.Result
import com.github.michaelbull.result.coroutines.runSuspendCatching
import com.github.michaelbull.result.mapError
import com.nimbusds.jose.CompressionAlgorithm
import com.nimbusds.jose.EncryptionMethod
import com.nimbusds.jose.JWEAlgorithm
import com.nimbusds.jose.JWEHeader
import com.nimbusds.jose.JWEObject
import com.nimbusds.jose.Payload
import com.nimbusds.jose.crypto.ECDHEncrypter
import com.nimbusds.jose.jwk.Curve.parse
import com.nimbusds.jose.jwk.ECKey
import com.nimbusds.jose.jwk.KeyType
import com.nimbusds.jose.util.Base64URL
import timber.log.Timber
import javax.inject.Inject

internal class CreateJWEImpl @Inject constructor() : CreateJWE {
    override fun invoke(
        algorithm: String,
        encryptionMethod: String,
        compressionAlgorithm: String?,
        payload: String,
        encryptionKey: Jwk
    ): Result<String, CreateJWEError> = runSuspendCatching {
        val algorithm = JWEAlgorithm.parse(algorithm)
        val encryptionMethod = EncryptionMethod.parse(encryptionMethod)

        val jweHeader = JWEHeader.Builder(algorithm, encryptionMethod)
            .keyID(encryptionKey.kid)
            .apply {
                // setting the compressionAlgorithm header automatically compresses the payload
                if (compressionAlgorithm == CompressionAlgorithm.DEF.name) {
                    compressionAlgorithm(CompressionAlgorithm.DEF)
                }
            }
            .build()

        val jwePayload = Payload(payload)

        val jwe = JWEObject(jweHeader, jwePayload)

        // use encryption key to encrypt
        val issuerPublicKey = when (encryptionKey.kty) {
            KeyType.EC.value -> ECKey.Builder(
                parse(encryptionKey.crv),
                Base64URL.from(encryptionKey.x),
                Base64URL.from(checkNotNull(encryptionKey.y) { "EC encryption key is missing the y coordinate" }),
            ).build()

            else -> error("unsupported key type for jwe creation")
        }

        jwe.encrypt(ECDHEncrypter(issuerPublicKey))

        jwe.serialize()
    }.mapError { throwable ->
        Timber.e(t = throwable, message = "error during jwe creation")
        JWEError.createGeneralError(throwable)
    }
}
