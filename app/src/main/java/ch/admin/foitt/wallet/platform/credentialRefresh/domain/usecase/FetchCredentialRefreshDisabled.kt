package ch.admin.foitt.wallet.platform.credentialRefresh.domain.usecase

import androidx.annotation.CheckResult
import ch.admin.foitt.wallet.platform.credential.domain.model.FetchCredentialError
import com.github.michaelbull.result.Result

fun interface FetchCredentialRefreshDisabled {
    @CheckResult
    suspend operator fun invoke(credentialId: Long): Result<Boolean, FetchCredentialError>
}
