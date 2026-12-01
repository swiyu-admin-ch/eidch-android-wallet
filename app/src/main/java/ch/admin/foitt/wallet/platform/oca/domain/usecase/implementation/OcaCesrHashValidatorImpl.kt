package ch.admin.foitt.wallet.platform.oca.domain.usecase.implementation

import ch.admin.foitt.wallet.platform.oca.domain.model.OcaCesrHashAlgorithm
import ch.admin.foitt.wallet.platform.oca.domain.model.OcaCesrHashValidatorError
import ch.admin.foitt.wallet.platform.oca.domain.model.OcaError
import ch.admin.foitt.wallet.platform.oca.domain.model.toCesrHashValidatorError
import ch.admin.foitt.wallet.platform.oca.domain.usecase.OcaCesrHashValidator
import ch.admin.foitt.wallet.platform.utils.JsonParsingError
import ch.admin.foitt.wallet.platform.utils.SafeJson
import ch.admin.foitt.wallet.platform.utils.toBase64StringUrlEncodedWithoutPadding
import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Ok
import com.github.michaelbull.result.Result
import com.github.michaelbull.result.coroutines.coroutineBinding
import com.github.michaelbull.result.coroutines.runSuspendCatching
import com.github.michaelbull.result.mapError
import com.github.michaelbull.result.toErrorIfNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.jsonPrimitive
import org.erdtman.jcs.JsonCanonicalizer
import java.security.MessageDigest
import javax.inject.Inject

/**
 * Implementation of [OcaCesrHashValidator].
 *
 * Follows the Swiss E-ID OCA spec, documented [here](https://github.com/e-id-admin/open-source-community/blob/main/tech-roadmap/rfcs/oca/spec.md)
 */
class OcaCesrHashValidatorImpl @Inject constructor(
    private val safeJson: SafeJson,
) : OcaCesrHashValidator {

    override suspend operator fun invoke(ocaObjectJson: String): Result<Unit, OcaCesrHashValidatorError> = coroutineBinding {
        val originalOCAJson: JsonObject = safeJson.safeDecodeStringTo<JsonObject>(ocaObjectJson)
            .mapError(JsonParsingError::toCesrHashValidatorError)
            .bind()

        val originalDigest = runSuspendCatching {
            originalOCAJson[DIGEST_KEY]?.jsonPrimitive?.content
        }.mapError { throwable ->
            OcaError.createMissingDigestKeyError(throwable)
        }.toErrorIfNull {
            OcaError.createMissingDigestKeyError(null)
        }.bind()

        val digestAlgorithm = OcaCesrHashAlgorithm.fromDigest(originalDigest)
            ?: Err(OcaError.createUnknownDigestAlgorithmError()).bind()

        val dummyDigestOCAJsonMap = originalOCAJson.toMutableMap().apply {
            put(DIGEST_KEY, JsonPrimitive(digestAlgorithm.dummyDigest))
        }
        val dummyDigestOCAJsonString = JsonObject(dummyDigestOCAJsonMap).toString()

        // JSON Canonicalization Scheme following [RFC8785](https://datatracker.ietf.org/doc/html/rfc8785)
        val canonicalJsonBytes = runSuspendCatching {
            JsonCanonicalizer(dummyDigestOCAJsonString).encodedUTF8
        }.mapError { throwable ->
            OcaError.createCanonicalizationError(throwable)
        }.bind()

        val rawDigest = runSuspendCatching {
            MessageDigest.getInstance(digestAlgorithm.name).digest(canonicalJsonBytes)
        }.mapError { throwable ->
            OcaError.createDigestComputationError(throwable)
        }.bind()

        val rawDigestWithPadding = ByteArray(digestAlgorithm.paddingSize) + rawDigest
        val base64EncodedSha256Without1stChar = rawDigestWithPadding.toBase64StringUrlEncodedWithoutPadding().drop(CHAR_TO_DROP)
        val computedDigest = "${digestAlgorithm.prefix}$base64EncodedSha256Without1stChar"

        if (originalDigest == computedDigest) {
            Ok(Unit)
        } else {
            Err(OcaError.createDigestMismatchError())
        }.bind()
    }

    private companion object {
        const val DIGEST_KEY = "digest"
        const val CHAR_TO_DROP = 1
    }
}
