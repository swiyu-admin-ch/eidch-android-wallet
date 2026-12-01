package ch.admin.foitt.wallet.feature.backup.domain.usecase.implementation

import ch.admin.foitt.wallet.feature.backup.domain.model.BackupError
import ch.admin.foitt.wallet.feature.backup.domain.repository.BackupMetadataRepository
import ch.admin.foitt.wallet.feature.backup.domain.usecase.GetLastBackupFlow
import ch.admin.foitt.wallet.util.assertErrorType
import ch.admin.foitt.wallet.util.assertOk
import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Ok
import io.mockk.MockKAnnotations
import io.mockk.coEvery
import io.mockk.impl.annotations.MockK
import io.mockk.unmockkAll
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.last
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

class GetLastBackupFlowImplTest {
    @MockK
    private lateinit var mockBackupMetadataRepository: BackupMetadataRepository

    private lateinit var useCase: GetLastBackupFlow

    @BeforeEach
    fun setUp() {
        MockKAnnotations.init(this)

        useCase = GetLastBackupFlowImpl(
            backupMetadataRepository = mockBackupMetadataRepository,
        )

        coEvery { mockBackupMetadataRepository.getLastCreatedAtFlow() } returns flowOf(Ok(TIMESTAMP))
    }

    @AfterEach
    fun tearDown() {
        unmockkAll()
    }

    @Test
    fun `Getting the backup timestamp returns success`() = runTest {
        useCase().first().assertOk()
    }

    @Test
    fun `Getting the backup timestamp with updates returns the latest value`() = runTest {
        val updatedTimestamp = 2L
        coEvery { mockBackupMetadataRepository.getLastCreatedAtFlow() } returns flowOf(Ok(TIMESTAMP), Ok(updatedTimestamp))

        val result = useCase().last().assertOk()
        assertEquals(updatedTimestamp, result)
    }

    @Test
    fun `Getting the backup timestamp maps errors`() = runTest {
        coEvery { mockBackupMetadataRepository.getLastCreatedAtFlow() } returns flowOf(Err(BackupError.createGeneralError()))

        useCase().first().assertErrorType(BackupError.General::class)
    }

    private companion object {
        const val TIMESTAMP = 1L
    }
}
