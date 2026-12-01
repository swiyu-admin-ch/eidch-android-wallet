package ch.admin.foitt.wallet.feature.backup.data.repository

import ch.admin.foitt.wallet.feature.backup.domain.model.BackupError
import ch.admin.foitt.wallet.platform.database.data.dao.BackupMetadataDao
import ch.admin.foitt.wallet.platform.database.data.dao.DaoProvider
import ch.admin.foitt.wallet.platform.database.domain.model.BackupMetadataEntity
import ch.admin.foitt.wallet.util.assertErrorType
import ch.admin.foitt.wallet.util.assertOk
import ch.admin.foitt.wallet.util.assertOkNullable
import io.mockk.MockKAnnotations
import io.mockk.every
import io.mockk.impl.annotations.MockK
import io.mockk.mockkStatic
import io.mockk.unmockkAll
import io.mockk.verifyOrder
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import java.time.Instant

class BackupMetadataRepositoryImplTest {

    @MockK
    private lateinit var mockDaoProvider: DaoProvider

    @MockK(relaxed = true)
    private lateinit var mockBackupMetadataDao: BackupMetadataDao

    private val testDispatcher = StandardTestDispatcher()

    private lateinit var repository: BackupMetadataRepositoryImpl

    @BeforeEach
    fun setUp() {
        MockKAnnotations.init(this)
        val now = Instant.ofEpochSecond(TIMESTAMP)
        mockkStatic(Instant::class)
        every { Instant.now() } returns now
        every { mockDaoProvider.backupMetadataDaoFlow } returns MutableStateFlow(mockBackupMetadataDao)

        repository = BackupMetadataRepositoryImpl(
            ioDispatcher = testDispatcher,
            daoProvider = mockDaoProvider,
        )
    }

    @AfterEach
    fun tearDown() {
        unmockkAll()
    }

    @Test
    fun `Saving the recovery key makes sure the row exists before updating it`() = runTest(testDispatcher) {
        repository.saveRecoveryKey(RECOVERY_KEY).assertOk()

        verifyOrder {
            mockBackupMetadataDao.insertIfMissing()
            mockBackupMetadataDao.updateRecoveryKey(RECOVERY_KEY)
        }
    }

    @Test
    fun `Saving the recovery key maps exceptions to a general error`() = runTest(testDispatcher) {
        every { mockBackupMetadataDao.updateRecoveryKey(any()) } throws IllegalStateException()

        repository.saveRecoveryKey(RECOVERY_KEY).assertErrorType(BackupError.General::class)
    }

    @Test
    fun `Getting the recovery key returns the stored value`() = runTest(testDispatcher) {
        every { mockBackupMetadataDao.get() } returns BackupMetadataEntity(recoveryKey = RECOVERY_KEY)

        assertEquals(RECOVERY_KEY, repository.getRecoveryKey().assertOkNullable())
    }

    @Test
    fun `Getting the recovery key returns null when nothing is stored`() = runTest(testDispatcher) {
        every { mockBackupMetadataDao.get() } returns null

        assertNull(repository.getRecoveryKey().assertOkNullable())
    }

    @Test
    fun `Getting the recovery key maps exceptions to a general error`() = runTest(testDispatcher) {
        every { mockBackupMetadataDao.get() } throws IllegalStateException()

        repository.getRecoveryKey().assertErrorType(BackupError.General::class)
    }

    @Test
    fun `Updating lastCreatedAt maps exceptions to a general error`() = runTest(testDispatcher) {
        every { mockBackupMetadataDao.updateLastCreatedAt(any()) } throws IllegalStateException()

        repository.updateLastCreatedAt().assertErrorType(BackupError.General::class)
    }

    @Test
    fun `Getting lastCreatedAt returns the stored timestamp`() = runTest(testDispatcher) {
        every { mockBackupMetadataDao.getLastCreatedAtFlow() } returns flowOf(TIMESTAMP)

        assertEquals(TIMESTAMP, repository.getLastCreatedAtFlow().first().assertOkNullable())
    }

    @Test
    fun `Getting lastCreatedAt returns null when nothing is stored`() = runTest(testDispatcher) {
        every { mockBackupMetadataDao.getLastCreatedAtFlow() } returns flowOf(null)

        assertNull(repository.getLastCreatedAtFlow().first().assertOkNullable())
    }

    @Test
    fun `Getting lastCreatedAt maps exceptions to a general error`() = runTest(testDispatcher) {
        every { mockBackupMetadataDao.getLastCreatedAtFlow() } returns flow { throw IllegalStateException() }

        repository.getLastCreatedAtFlow().first().assertErrorType(BackupError.General::class)
    }

    private companion object {
        const val RECOVERY_KEY = "recovery key"
        const val TIMESTAMP = 1L
    }
}
