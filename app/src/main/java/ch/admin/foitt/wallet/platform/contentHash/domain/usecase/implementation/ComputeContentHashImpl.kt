package ch.admin.foitt.wallet.platform.contentHash.domain.usecase.implementation

import ch.admin.foitt.wallet.platform.contentHash.domain.model.ContentHash
import ch.admin.foitt.wallet.platform.contentHash.domain.model.ContentHashError
import ch.admin.foitt.wallet.platform.contentHash.domain.usecase.ComputeContentHash
import com.github.michaelbull.result.Result
import com.github.michaelbull.result.coroutines.runSuspendCatching
import com.github.michaelbull.result.mapError
import org.erdtman.jcs.JsonCanonicalizer
import java.security.MessageDigest
import javax.inject.Inject

class ComputeContentHashImpl @Inject constructor() : ComputeContentHash {
    override suspend fun invoke(
        content: String,
        isJsonContent: Boolean,
    ): Result<ContentHash, ContentHashError> = runSuspendCatching {
        val contentBytes = if (isJsonContent) {
            content.canonicalize()
        } else {
            content.toByteArray(charset = Charsets.UTF_8)
        }
        val digest = contentBytes.digest()
        ContentHash(digest)
    }.mapError { throwable ->
        ContentHashError.createGeneralError(throwable)
    }

    private fun String.canonicalize() = JsonCanonicalizer(this).encodedUTF8

    private fun ByteArray.digest() = MessageDigest.getInstance(DIGEST_ALGORITHM).digest(this)

    private companion object {
        const val DIGEST_ALGORITHM = "SHA-256"
    }
}
