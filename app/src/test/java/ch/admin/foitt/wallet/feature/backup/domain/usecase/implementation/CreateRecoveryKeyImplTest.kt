package ch.admin.foitt.wallet.feature.backup.domain.usecase.implementation

import ch.admin.foitt.wallet.feature.backup.domain.model.BackupError
import ch.admin.foitt.wallet.feature.backup.domain.repository.BackupMetadataRepository
import ch.admin.foitt.wallet.feature.backup.domain.usecase.CreateRecoveryKey
import ch.admin.foitt.wallet.util.assertErrorType
import ch.admin.foitt.wallet.util.assertOk
import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Ok
import io.mockk.MockKAnnotations
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.impl.annotations.MockK
import io.mockk.unmockkAll
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

class CreateRecoveryKeyImplTest {
    @MockK
    private lateinit var mockBackupMetadataRepository: BackupMetadataRepository

    private lateinit var useCase: CreateRecoveryKey

    @BeforeEach
    fun setUp() {
        MockKAnnotations.init(this)

        useCase = CreateRecoveryKeyImpl(
            backupMetadataRepository = mockBackupMetadataRepository,
        )

        coEvery { mockBackupMetadataRepository.saveRecoveryKey(RECOVERY_KEY) } returns Ok(Unit)
    }

    @AfterEach
    fun tearDown() {
        unmockkAll()
    }

    @Test
    fun `Creating the recovery key saves it and returns success`() = runTest {
        useCase().assertOk()

        coVerify { mockBackupMetadataRepository.saveRecoveryKey(RECOVERY_KEY) }
    }

    @Test
    fun `Creating the recovery maps errors`() = runTest {
        coEvery { mockBackupMetadataRepository.saveRecoveryKey(RECOVERY_KEY) } returns Err(BackupError.createGeneralError())

        useCase().assertErrorType(BackupError.General::class)
    }

    private companion object {
        const val RECOVERY_KEY = "mockKey123456789"
    }
}
