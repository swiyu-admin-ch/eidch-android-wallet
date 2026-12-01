package ch.admin.foitt.wallet.platform.ssi.data.repository

import ch.admin.foitt.wallet.platform.database.data.dao.DaoProvider
import ch.admin.foitt.wallet.platform.database.domain.model.RawCredentialData
import ch.admin.foitt.wallet.platform.di.IoDispatcher
import ch.admin.foitt.wallet.platform.ssi.domain.model.RawCredentialDataRepositoryError
import ch.admin.foitt.wallet.platform.ssi.domain.model.SsiError
import ch.admin.foitt.wallet.platform.ssi.domain.repository.RawCredentialDataRepository
import ch.admin.foitt.wallet.platform.utils.andThen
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

class RawCredentialDataRepositoryImpl @Inject constructor(
    daoProvider: DaoProvider,
    @param:IoDispatcher private val ioDispatcher: CoroutineDispatcher
) : RawCredentialDataRepository {
    override suspend fun getByCredentialId(credentialId: Long) = withContext(ioDispatcher) {
        runSuspendCatching {
            dao().getRawCredentialDataByCredentialId(credentialId = credentialId).first()
        }.mapError { throwable -> SsiError.createGeneralError(throwable = throwable, details = "getByCredentialId failed") }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    override fun getByCredentialIdFlow(credentialId: Long): Flow<Result<RawCredentialData, RawCredentialDataRepositoryError>> =
        daoFlow.flatMapLatest { dao ->
            dao?.getRawCredentialDataByCredentialIdFlow(credentialId = credentialId)
                ?.catchAndMap { throwable ->
                    SsiError.createGeneralError(throwable = throwable, details = "getRawCredentialDataByCredentialIdFlow failed")
                }?.andThen { rawCredentialDataList ->
                    runSuspendCatching {
                        rawCredentialDataList.first()
                    }.mapError { throwable -> SsiError.createGeneralError(throwable = throwable, details = "No raw credential data found") }
                } ?: emptyFlow()
        }

    override suspend fun updateMetadataByCredentialId(
        credentialId: Long,
        metadata: ByteArray
    ): Result<Int, RawCredentialDataRepositoryError> = withContext(ioDispatcher) {
        runSuspendCatching {
            dao().updateMetadataByCredentialId(credentialId = credentialId, metadata = metadata)
        }.mapError { throwable -> SsiError.createGeneralError(throwable = throwable, details = "updateMetadataByCredentialId failed") }
    }

    private suspend fun dao() = suspendUntilNonNull { daoFlow.value }
    private val daoFlow = daoProvider.rawCredentialDataDao
}
