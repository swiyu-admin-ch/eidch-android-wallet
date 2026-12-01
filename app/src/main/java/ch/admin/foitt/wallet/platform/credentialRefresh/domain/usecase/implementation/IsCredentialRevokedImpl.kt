package ch.admin.foitt.wallet.platform.credentialRefresh.domain.usecase.implementation

import ch.admin.foitt.wallet.platform.credentialRefresh.domain.usecase.IsCredentialRevoked
import ch.admin.foitt.wallet.platform.database.domain.model.CredentialStatus
import ch.admin.foitt.wallet.platform.ssi.domain.repository.VerifiableCredentialWithBundleItemsWithKeyBindingRepository
import com.github.michaelbull.result.get
import javax.inject.Inject

class IsCredentialRevokedImpl @Inject constructor(
    private val verifiableCredentialWithBundleItemsWithKeyBindingRepository: VerifiableCredentialWithBundleItemsWithKeyBindingRepository,
) : IsCredentialRevoked {
    override suspend fun invoke(credentialId: Long): Boolean {
        val credential = verifiableCredentialWithBundleItemsWithKeyBindingRepository
            .getByCredentialId(credentialId)
            .get() ?: return false

        val status = runCatching { credential.nextBundleItemToPresent.status }.getOrNull()
        return status == CredentialStatus.REVOKED
    }
}
