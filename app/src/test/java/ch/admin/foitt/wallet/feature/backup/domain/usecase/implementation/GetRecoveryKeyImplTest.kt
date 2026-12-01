package ch.admin.foitt.wallet.feature.backup.domain.usecase.implementation

import ch.admin.foitt.wallet.feature.backup.domain.model.BackupError
import ch.admin.foitt.wallet.feature.backup.domain.repository.BackupMetadataRepository
import ch.admin.foitt.wallet.feature.backup.domain.usecase.GetRecoveryKey
import ch.admin.foitt.wallet.util.assertErrorType
import ch.admin.foitt.wallet.util.assertOk
import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Ok
import io.mockk.MockKAnnotations
import io.mockk.coEvery
import io.mockk.impl.annotations.MockK
import io.mockk.unmockkAll
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

class GetRecoveryKeyImplTest {
    @MockK
    private lateinit var mockBackupMetadataRepository: BackupMetadataRepository

    private lateinit var useCase: GetRecoveryKey

    @BeforeEach
    fun setUp() {
        MockKAnnotations.init(this)

        useCase = GetRecoveryKeyImpl(
            backupMetadataRepository = mockBackupMetadataRepository,
        )

        coEvery { mockBackupMetadataRepository.getRecoveryKey() } returns Ok(RECOVERY_KEY)
    }

    @AfterEach
    fun tearDown() {
        unmockkAll()
    }

    @Test
    fun `Getting the recovery key returns success`() = runTest {
        val result = useCase().assertOk()
        assertEquals(RECOVERY_KEY, result)
    }

    @Test
    fun `Getting the recovery maps errors`() = runTest {
        coEvery { mockBackupMetadataRepository.getRecoveryKey() } returns Err(BackupError.createGeneralError())

        useCase().assertErrorType(BackupError.General::class)
    }

    private companion object {
        const val RECOVERY_KEY = "testKey"
    }
}
