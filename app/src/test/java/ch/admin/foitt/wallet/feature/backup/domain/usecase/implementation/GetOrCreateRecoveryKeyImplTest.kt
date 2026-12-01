package ch.admin.foitt.wallet.feature.backup.domain.usecase.implementation

import ch.admin.foitt.wallet.feature.backup.domain.model.BackupError
import ch.admin.foitt.wallet.feature.backup.domain.usecase.CreateRecoveryKey
import ch.admin.foitt.wallet.feature.backup.domain.usecase.GetOrCreateRecoveryKey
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

class GetOrCreateRecoveryKeyImplTest {
    @MockK
    private lateinit var mockGetRecoveryKey: GetRecoveryKey

    @MockK
    private lateinit var mockCreateRecoveryKey: CreateRecoveryKey

    private lateinit var useCase: GetOrCreateRecoveryKey

    @BeforeEach
    fun setUp() {
        MockKAnnotations.init(this)

        useCase = GetOrCreateRecoveryKeyImpl(
            getRecoveryKey = mockGetRecoveryKey,
            createRecoveryKey = mockCreateRecoveryKey,
        )

        coEvery { mockGetRecoveryKey() } returns Ok(RECOVERY_KEY)
        coEvery { mockCreateRecoveryKey() } returns Ok(CREATED_RECOVERY_KEY)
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
    fun `Getting the recovery creates a new key when none is present`() = runTest {
        coEvery { mockGetRecoveryKey() } returns Ok(null)

        val result = useCase().assertOk()
        assertEquals(CREATED_RECOVERY_KEY, result)
    }

    @Test
    fun `Getting the recovery when error during get returns error`() = runTest {
        coEvery { mockGetRecoveryKey() } returns Err(BackupError.createGeneralError())

        useCase().assertErrorType(BackupError.General::class)
    }

    @Test
    fun `Getting the recovery where saving new key fails returns error`() = runTest {
        coEvery { mockGetRecoveryKey() } returns Ok(null)
        coEvery { mockCreateRecoveryKey() } returns Err(BackupError.createGeneralError())

        useCase().assertErrorType(BackupError.General::class)
    }

    private companion object {
        const val RECOVERY_KEY = "testKey"
        const val CREATED_RECOVERY_KEY = "mockKey"
    }
}
