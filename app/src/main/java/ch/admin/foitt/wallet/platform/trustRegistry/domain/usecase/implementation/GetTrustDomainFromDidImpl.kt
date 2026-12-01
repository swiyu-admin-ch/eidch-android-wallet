package ch.admin.foitt.wallet.platform.trustRegistry.domain.usecase.implementation

import ch.admin.foitt.didResolver.domain.DidResolverHelper
import ch.admin.foitt.wallet.platform.environmentSetup.domain.repository.EnvironmentSetupRepository
import ch.admin.foitt.wallet.platform.trustRegistry.domain.model.GetTrustDomainFromDidError
import ch.admin.foitt.wallet.platform.trustRegistry.domain.model.TrustRegistryError
import ch.admin.foitt.wallet.platform.trustRegistry.domain.model.toTrustRegistryError
import ch.admin.foitt.wallet.platform.trustRegistry.domain.usecase.GetTrustDomainFromDid
import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Result
import com.github.michaelbull.result.binding
import com.github.michaelbull.result.mapError
import javax.inject.Inject

internal class GetTrustDomainFromDidImpl @Inject constructor(
    private val didResolverHelper: DidResolverHelper,
    private val repo: EnvironmentSetupRepository
) : GetTrustDomainFromDid {
    override fun invoke(
        actorDid: String,
    ): Result<String, GetTrustDomainFromDidError> = binding {
        val didUrl = didResolverHelper.getHttpsUrl(actorDid)
            .mapError(Throwable::toTrustRegistryError).bind()

        val trustDomain = repo.trustRegistryMapping[didUrl.host]
        if (trustDomain.isNullOrBlank()) {
            Err(TrustRegistryError.createNoTrustRegistryMappingError()).bind()
        }

        trustDomain
    }
}
