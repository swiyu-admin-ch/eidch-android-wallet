package ch.admin.foitt.wallet.platform.credentialRefresh.domain.usecase

interface IsCredentialRevoked {
    suspend operator fun invoke(credentialId: Long): Boolean
}
