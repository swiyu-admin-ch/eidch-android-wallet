package ch.admin.foitt.wallet.platform.ssi.domain.repository

import ch.admin.foitt.openid4vc.domain.model.credentialoffer.TokenResponse
import ch.admin.foitt.wallet.platform.database.domain.model.DeferredCredentialEntity
import ch.admin.foitt.wallet.platform.database.domain.model.DeferredCredentialWithAuthenticationAndKeyBinding
import ch.admin.foitt.wallet.platform.database.domain.model.DeferredProgressionState
import ch.admin.foitt.wallet.platform.ssi.domain.model.DeferredCredentialRepositoryError
import com.github.michaelbull.result.Result
import kotlinx.coroutines.flow.Flow

interface DeferredCredentialRepository {
    suspend fun getAll(): Result<List<DeferredCredentialWithAuthenticationAndKeyBinding>, DeferredCredentialRepositoryError>

    suspend fun getAllIds(): Result<List<Long>, DeferredCredentialRepositoryError>

    suspend fun getById(credentialId: Long): Result<DeferredCredentialWithAuthenticationAndKeyBinding, DeferredCredentialRepositoryError>

    suspend fun updateStatus(
        credentialId: Long,
        progressionState: DeferredProgressionState,
        polledAt: Long,
        pollInterval: Int,
    ): Result<Int, DeferredCredentialRepositoryError>

    suspend fun updateTokens(
        credentialId: Long,
        tokenResponse: TokenResponse,
    ): Result<Int, DeferredCredentialRepositoryError>

    fun getByIdFlow(credentialId: Long): Flow<Result<DeferredCredentialEntity, DeferredCredentialRepositoryError>>

    fun getNullableByIdFlow(credentialId: Long): Flow<Result<DeferredCredentialEntity?, DeferredCredentialRepositoryError>>

    fun getAllFlow(): Flow<Result<List<DeferredCredentialEntity>, DeferredCredentialRepositoryError>>
}
