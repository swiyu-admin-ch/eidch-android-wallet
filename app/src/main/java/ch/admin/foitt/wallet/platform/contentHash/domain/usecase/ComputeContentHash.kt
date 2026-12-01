package ch.admin.foitt.wallet.platform.contentHash.domain.usecase

import ch.admin.foitt.wallet.platform.contentHash.domain.model.ContentHash
import ch.admin.foitt.wallet.platform.contentHash.domain.model.ContentHashError
import com.github.michaelbull.result.Result

interface ComputeContentHash {
    suspend operator fun invoke(
        content: String,
        isJsonContent: Boolean = false,
    ): Result<ContentHash, ContentHashError>
}
