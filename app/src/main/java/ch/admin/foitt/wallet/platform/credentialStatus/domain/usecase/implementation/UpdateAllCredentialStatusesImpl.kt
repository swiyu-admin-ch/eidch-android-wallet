package ch.admin.foitt.wallet.platform.credentialStatus.domain.usecase.implementation

import ch.admin.foitt.errorhandling.domain.model.AppError
import ch.admin.foitt.wallet.platform.credentialStatus.domain.usecase.UpdateAllCredentialStatuses
import ch.admin.foitt.wallet.platform.credentialStatus.domain.usecase.UpdateCredentialStatus
import ch.admin.foitt.wallet.platform.ssi.domain.repository.VerifiableCredentialRepository
import com.github.michaelbull.result.getOrElse
import com.github.michaelbull.result.onErr
import javax.inject.Inject

class UpdateAllCredentialStatusesImpl @Inject constructor(
    private val verifiableCredentialRepository: VerifiableCredentialRepository,
    private val updateCredentialStatus: UpdateCredentialStatus,
) : UpdateAllCredentialStatuses {
    override suspend fun invoke(): List<AppError> = buildList {
        val credentialIds = verifiableCredentialRepository.getAllIds()
            .getOrElse { error -> return listOf(error) }

        credentialIds.forEach { id ->
            updateCredentialStatus(id).onErr { error -> add(error) }
        }
    }
}
