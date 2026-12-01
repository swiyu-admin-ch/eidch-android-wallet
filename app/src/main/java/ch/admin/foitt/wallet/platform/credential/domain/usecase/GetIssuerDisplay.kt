package ch.admin.foitt.wallet.platform.credential.domain.usecase

import ch.admin.foitt.wallet.platform.credential.domain.model.AnyIssuerDisplay
import ch.admin.foitt.wallet.platform.credential.domain.model.GetIssuerDisplayError
import com.github.michaelbull.result.Result
import kotlinx.coroutines.flow.Flow

fun interface GetIssuerDisplay {
    operator fun invoke(credentialId: Long): Flow<Result<List<AnyIssuerDisplay>, GetIssuerDisplayError>>
}
