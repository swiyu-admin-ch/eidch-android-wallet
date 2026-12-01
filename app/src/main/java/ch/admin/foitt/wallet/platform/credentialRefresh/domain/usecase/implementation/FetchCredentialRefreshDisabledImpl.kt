package ch.admin.foitt.wallet.platform.credentialRefresh.domain.usecase.implementation

import ch.admin.foitt.openid4vc.domain.model.credentialoffer.FetchIssuerCredentialInfoError
import ch.admin.foitt.openid4vc.domain.usecase.FetchRawAndParsedIssuerCredentialInfo
import ch.admin.foitt.wallet.platform.credential.domain.model.FetchCredentialError
import ch.admin.foitt.wallet.platform.credential.domain.model.GetCredentialConfigError
import ch.admin.foitt.wallet.platform.credential.domain.model.toFetchCredentialError
import ch.admin.foitt.wallet.platform.credential.domain.usecase.GetCredentialConfig
import ch.admin.foitt.wallet.platform.credentialRefresh.domain.usecase.FetchCredentialRefreshDisabled
import ch.admin.foitt.wallet.platform.ssi.domain.model.CredentialRepositoryError
import ch.admin.foitt.wallet.platform.ssi.domain.repository.CredentialRepo
import com.github.michaelbull.result.Result
import com.github.michaelbull.result.coroutines.coroutineBinding
import com.github.michaelbull.result.mapError
import javax.inject.Inject

internal class FetchCredentialRefreshDisabledImpl @Inject constructor(
    private val credentialRepo: CredentialRepo,
    private val fetchRawAndParsedIssuerCredentialInfo: FetchRawAndParsedIssuerCredentialInfo,
    private val getCredentialConfig: GetCredentialConfig,
) : FetchCredentialRefreshDisabled {
    override suspend fun invoke(credentialId: Long): Result<Boolean, FetchCredentialError> = coroutineBinding {
        val credential = credentialRepo.getById(credentialId)
            .mapError(CredentialRepositoryError::toFetchCredentialError).bind()

        val issuerCredentialInfo = fetchRawAndParsedIssuerCredentialInfo(
            issuerEndpoint = credential.issuerUrl,
            forceRefresh = true,
        ).mapError(FetchIssuerCredentialInfoError::toFetchCredentialError).bind().issuerCredentialInfo

        val credentialConfig = getCredentialConfig(
            credentials = credential.selectedConfigurationId?.let(::listOf).orEmpty(),
            credentialConfigurations = issuerCredentialInfo.credentialConfigurations,
        ).mapError(GetCredentialConfigError::toFetchCredentialError).bind()

        credentialConfig.credentialRefreshDisabled
    }
}
