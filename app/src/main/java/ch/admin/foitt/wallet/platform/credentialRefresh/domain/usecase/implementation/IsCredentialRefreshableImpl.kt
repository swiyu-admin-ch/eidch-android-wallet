package ch.admin.foitt.wallet.platform.credentialRefresh.domain.usecase.implementation

import ch.admin.foitt.wallet.platform.credentialRefresh.domain.repository.CredentialRefreshDataRepository
import ch.admin.foitt.wallet.platform.credentialRefresh.domain.usecase.FetchCredentialRefreshDisabled
import ch.admin.foitt.wallet.platform.credentialRefresh.domain.usecase.IsCredentialRefreshable
import com.github.michaelbull.result.get
import com.github.michaelbull.result.onErr
import timber.log.Timber
import javax.inject.Inject

internal class IsCredentialRefreshableImpl @Inject constructor(
    private val credentialRefreshDataRepository: CredentialRefreshDataRepository,
    private val fetchCredentialRefreshDisabled: FetchCredentialRefreshDisabled,
) : IsCredentialRefreshable {
    override suspend fun invoke(credentialId: Long): Boolean {
        val hasRefreshToken = credentialRefreshDataRepository
            .getCredentialAuthenticationById(credentialId)
            .get()?.refreshToken != null
        if (!hasRefreshToken) {
            return false
        }

        val refreshDisabled = fetchCredentialRefreshDisabled(credentialId)
            .onErr { error -> Timber.w(message = "Fetching credential_refresh_disabled failed: $error") }
            .get()

        return refreshDisabled != true
    }
}
