package ch.admin.foitt.wallet.platform.credential.domain.usecase

import ch.admin.foitt.wallet.platform.credential.domain.model.FetchCredentialError
import ch.admin.foitt.wallet.platform.credential.domain.model.FetchCredentialResult
import ch.admin.foitt.wallet.platform.credential.domain.model.PreparedIssuance
import com.github.michaelbull.result.Result

fun interface ExecuteCredentialIssuance {
    suspend operator fun invoke(
        preparedIssuance: PreparedIssuance,
        txCode: String?,
    ): Result<FetchCredentialResult, FetchCredentialError>
}
