package ch.admin.foitt.wallet.platform.ssi.domain.usecase.implementation

import ch.admin.foitt.wallet.platform.credential.domain.model.CredentialDisplayData
import ch.admin.foitt.wallet.platform.credential.domain.model.MapToCredentialDisplayDataError
import ch.admin.foitt.wallet.platform.credential.domain.usecase.MapToCredentialDisplayData
import ch.admin.foitt.wallet.platform.database.domain.model.VerifiableCredentialWithDisplaysAndClusters
import ch.admin.foitt.wallet.platform.ssi.domain.model.CredentialWithDisplaysRepositoryError
import ch.admin.foitt.wallet.platform.ssi.domain.model.GetCredentialDisplayError
import ch.admin.foitt.wallet.platform.ssi.domain.model.GetCredentialsWithDetailsFlowError
import ch.admin.foitt.wallet.platform.ssi.domain.model.toGetCredentialsWithDetailsFlowError
import ch.admin.foitt.wallet.platform.ssi.domain.model.toGetCredentialsWithDisplaysFlowError
import ch.admin.foitt.wallet.platform.ssi.domain.repository.VerifiableCredentialWithDisplaysAndClustersRepository
import ch.admin.foitt.wallet.platform.ssi.domain.usecase.GetCredentialDisplay
import ch.admin.foitt.wallet.platform.ssi.domain.usecase.GetCredentialsWithDetailsFlow
import ch.admin.foitt.wallet.platform.utils.andThen
import ch.admin.foitt.wallet.platform.utils.mapError
import com.github.michaelbull.result.Result
import com.github.michaelbull.result.coroutines.coroutineBinding
import com.github.michaelbull.result.mapError
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import javax.inject.Inject

class GetCredentialsWithDetailsFlowImpl @Inject constructor(
    private val verifiableCredentialWithDisplaysAndClustersRepository: VerifiableCredentialWithDisplaysAndClustersRepository,
    private val mapToCredentialDisplayData: MapToCredentialDisplayData,
    private val getCredentialDisplay: GetCredentialDisplay,
) : GetCredentialsWithDetailsFlow {
    override fun invoke(): Flow<Result<List<CredentialDisplayData>, GetCredentialsWithDetailsFlowError>> {
        val verifiableCredentialWithClusterFlow =
            verifiableCredentialWithDisplaysAndClustersRepository.getVerifiableCredentialsWithClustersFlow()
                .mapError(CredentialWithDisplaysRepositoryError::toGetCredentialsWithDetailsFlowError)
                .andThen { credentials ->
                    coroutineBinding {
                        createCredentialDisplayData(
                            credentials = credentials,
                        ).bind()
                    }
                }
        return verifiableCredentialWithClusterFlow
    }

    private suspend fun createCredentialDisplayData(
        credentials: List<VerifiableCredentialWithDisplaysAndClusters>
    ): Result<List<CredentialDisplayData>, GetCredentialsWithDetailsFlowError> = coroutineBinding {
        credentials.map { verifiableCredentialWithDetail ->
            val credentialDisplays = getCredentialDisplay(verifiableCredentialWithDetail.credential.id)
                .mapError(GetCredentialDisplayError::toGetCredentialsWithDetailsFlowError)
                .first()
                .bind()

            mapToCredentialDisplayData(
                verifiableCredential = verifiableCredentialWithDetail.verifiableCredential,
                credentialDisplays = credentialDisplays,
                claims = verifiableCredentialWithDetail.clusters.flatMap { it.claimsWithDisplays },
                credentialFormat = verifiableCredentialWithDetail.credential.format,
                status = verifiableCredentialWithDetail.nextPresentableStatus,
            ).mapError(MapToCredentialDisplayDataError::toGetCredentialsWithDisplaysFlowError).bind()
        }
    }
}
