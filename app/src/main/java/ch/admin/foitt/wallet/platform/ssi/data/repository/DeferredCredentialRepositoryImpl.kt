package ch.admin.foitt.wallet.platform.ssi.data.repository

import ch.admin.foitt.openid4vc.domain.model.credentialoffer.TokenResponse
import ch.admin.foitt.wallet.platform.database.data.dao.CredentialAuthenticationDao
import ch.admin.foitt.wallet.platform.database.data.dao.DaoProvider
import ch.admin.foitt.wallet.platform.database.domain.model.DeferredCredentialEntity
import ch.admin.foitt.wallet.platform.database.domain.model.DeferredCredentialWithAuthenticationAndKeyBinding
import ch.admin.foitt.wallet.platform.database.domain.model.DeferredProgressionState
import ch.admin.foitt.wallet.platform.di.IoDispatcher
import ch.admin.foitt.wallet.platform.ssi.domain.model.DeferredCredentialRepositoryError
import ch.admin.foitt.wallet.platform.ssi.domain.model.SsiError
import ch.admin.foitt.wallet.platform.ssi.domain.repository.DeferredCredentialRepository
import ch.admin.foitt.wallet.platform.utils.catchAndMap
import ch.admin.foitt.wallet.platform.utils.suspendUntilNonNull
import com.github.michaelbull.result.Result
import com.github.michaelbull.result.coroutines.runSuspendCatching
import com.github.michaelbull.result.mapError
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.withContext
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
class DeferredCredentialRepositoryImpl @Inject constructor(
    daoProvider: DaoProvider,
    @param:IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : DeferredCredentialRepository {

    override suspend fun getAll():
        Result<List<DeferredCredentialWithAuthenticationAndKeyBinding>, DeferredCredentialRepositoryError> = runSuspendCatching {
        withContext(ioDispatcher) {
            dao().getAll()
        }
    }.mapError { throwable ->
        SsiError.createGeneralError(
            throwable = throwable,
            details = "Failed to get all deferred credentials",
        )
    }

    override suspend fun getAllIds(): Result<List<Long>, DeferredCredentialRepositoryError> = runSuspendCatching {
        withContext(ioDispatcher) {
            dao().getAllIds()
        }
    }.mapError { throwable ->
        SsiError.createGeneralError(
            throwable = throwable,
            details = "Failed to get all deferred credential ids",
        )
    }

    override suspend fun updateStatus(
        credentialId: Long,
        progressionState: DeferredProgressionState,
        polledAt: Long,
        pollInterval: Int,
    ): Result<Int, DeferredCredentialRepositoryError> = runSuspendCatching {
        withContext(ioDispatcher) {
            dao().updateStatusByCredentialId(
                credentialId = credentialId,
                progressionState = progressionState,
                polledAt = polledAt,
                pollInterval = pollInterval,
            )
        }
    }.mapError { throwable ->
        SsiError.createGeneralError(
            throwable = throwable,
            details = "Failed to update deferred credential",
        )
    }

    override suspend fun getById(
        credentialId: Long
    ): Result<DeferredCredentialWithAuthenticationAndKeyBinding, DeferredCredentialRepositoryError> = runSuspendCatching {
        withContext(ioDispatcher) {
            dao().getById(credentialId)
        }
    }.mapError { throwable -> SsiError.createGeneralError(throwable) }

    override suspend fun updateTokens(
        credentialId: Long,
        tokenResponse: TokenResponse,
    ): Result<Int, DeferredCredentialRepositoryError> = runSuspendCatching {
        withContext(ioDispatcher) {
            credentialAuthenticationDao().updateTokensByCredentialId(
                credentialId = credentialId,
                accessToken = tokenResponse.accessToken,
                tokenType = tokenResponse.tokenType,
                refreshToken = tokenResponse.refreshToken,
            )
        }
    }.mapError { throwable ->
        SsiError.createGeneralError(
            throwable = throwable,
            details = "Failed to update deferred credential tokens",
        )
    }

    override fun getByIdFlow(credentialId: Long): Flow<Result<DeferredCredentialEntity, DeferredCredentialRepositoryError>> =
        daoFlow.flatMapLatest { dao ->
            dao?.getByIdFlow(credentialId)?.catchAndMap {
                SsiError.createGeneralError(it)
            } ?: emptyFlow()
        }

    override fun getNullableByIdFlow(credentialId: Long): Flow<Result<DeferredCredentialEntity?, DeferredCredentialRepositoryError>> =
        daoFlow.flatMapLatest { dao ->
            dao?.getNullableByIdFlow(credentialId)?.catchAndMap {
                SsiError.createGeneralError(it)
            } ?: emptyFlow()
        }

    override fun getAllFlow(): Flow<Result<List<DeferredCredentialEntity>, DeferredCredentialRepositoryError>> =
        daoFlow.flatMapLatest { dao ->
            dao?.getAllFlow()?.catchAndMap {
                SsiError.createGeneralError(it)
            } ?: emptyFlow()
        }

    private suspend fun dao() = suspendUntilNonNull { daoFlow.value }
    private suspend fun credentialAuthenticationDao(): CredentialAuthenticationDao = suspendUntilNonNull {
        credentialAuthenticationDaoFlow.value
    }
    private val daoFlow = daoProvider.deferredCredentialDao
    private val credentialAuthenticationDaoFlow = daoProvider.credentialAuthenticationDaoFlow
}
