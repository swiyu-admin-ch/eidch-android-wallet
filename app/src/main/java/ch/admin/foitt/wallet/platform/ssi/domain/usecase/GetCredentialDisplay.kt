package ch.admin.foitt.wallet.platform.ssi.domain.usecase

import ch.admin.foitt.wallet.platform.credential.domain.model.AnyCredentialDisplay
import ch.admin.foitt.wallet.platform.ssi.domain.model.GetCredentialDisplayError
import com.github.michaelbull.result.Result
import kotlinx.coroutines.flow.Flow

fun interface GetCredentialDisplay {
    operator fun invoke(credentialId: Long): Flow<Result<List<AnyCredentialDisplay>, GetCredentialDisplayError>>
}
