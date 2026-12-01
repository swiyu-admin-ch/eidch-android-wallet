package ch.admin.foitt.wallet.platform.login.domain.usecase.implementation

import ch.admin.foitt.errorhandling.domain.model.AppError
import ch.admin.foitt.wallet.platform.credential.domain.model.CredentialError
import ch.admin.foitt.wallet.platform.credential.domain.repository.CredentialRefreshRepository
import ch.admin.foitt.wallet.platform.credential.domain.usecase.RefreshDeferredCredentials
import ch.admin.foitt.wallet.platform.credential.domain.usecase.RefreshVerifiableCredentials
import ch.admin.foitt.wallet.platform.credentialStatus.domain.model.CredentialStatusError
import ch.admin.foitt.wallet.platform.credentialStatus.domain.usecase.UpdateAllCredentialStatuses
import ch.admin.foitt.wallet.platform.database.domain.model.DatabaseState
import ch.admin.foitt.wallet.platform.database.domain.repository.DatabaseRepository
import ch.admin.foitt.wallet.platform.eIdApplicationProcess.domain.usecase.UpdateAllSIdStatuses
import ch.admin.foitt.wallet.platform.login.domain.usecase.AfterLoginWork
import ch.admin.foitt.wallet.platform.pushNotification.domain.model.PushNotificationError
import ch.admin.foitt.wallet.platform.pushNotification.domain.usecase.UpdatePushToken
import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Ok
import io.mockk.MockKAnnotations
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.coVerifyOrder
import io.mockk.impl.annotations.MockK
import io.mockk.just
import io.mockk.runs
import io.mockk.unmockkAll
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AfterLoginWorkImplTest {
    @MockK
    private lateinit var mockDatabaseRepository: DatabaseRepository

    @MockK
    private lateinit var mockUpdateAllCredentialStatuses: UpdateAllCredentialStatuses

    @MockK
    private lateinit var mockUpdateAllSIdStatuses: UpdateAllSIdStatuses

    @MockK
    private lateinit var mockRefreshDeferredCredentials: RefreshDeferredCredentials

    @MockK
    private lateinit var mockRefreshVerifiableCredentials: RefreshVerifiableCredentials

    @MockK
    private lateinit var mockUpdatePushToken: UpdatePushToken

    @MockK(relaxed = true)
    private lateinit var mockCredentialRefreshRepository: CredentialRefreshRepository

    private lateinit var stateFlow: MutableStateFlow<DatabaseState>

    private lateinit var useCase: AfterLoginWork

    @BeforeEach
    fun setUp() {
        MockKAnnotations.init(this)

        coEvery { mockUpdateAllCredentialStatuses() } returns emptyList()
        coEvery { mockUpdateAllSIdStatuses() } just runs
        coEvery { mockRefreshDeferredCredentials() } returns emptyList()
        coEvery { mockRefreshVerifiableCredentials() } returns emptyList()
        coEvery { mockUpdatePushToken() } returns Ok(Unit)

        useCase = AfterLoginWorkImpl(
            databaseRepository = mockDatabaseRepository,
            updateAllCredentialStatuses = mockUpdateAllCredentialStatuses,
            updateAllSIdStatuses = mockUpdateAllSIdStatuses,
            refreshDeferredCredentials = mockRefreshDeferredCredentials,
            refreshVerifiableCredentials = mockRefreshVerifiableCredentials,
            credentialRefreshRepository = mockCredentialRefreshRepository,
            updatePushToken = mockUpdatePushToken,
        )
    }

    @AfterEach
    fun tearDown() {
        unmockkAll()
    }

    @Test
    fun `AfterLoginWork updates the status of all credentials and EId when the DB state changes to open`() = runTest {
        assertEquals(emptyList<AppError>(), collectErrorsOnLogin())

        verifyAllWorkDone()
    }

    @Test
    fun `AfterLoginWork continues when refreshing the deferred credentials fails with an error`() = runTest {
        val error = CredentialError.createGeneralError(Exception())
        coEvery { mockRefreshDeferredCredentials() } returns listOf(error)

        assertEquals(listOf(error), collectErrorsOnLogin())

        verifyAllWorkDone()
    }

    @Test
    fun `AfterLoginWork continues when refreshing the verifiable credentials fails with an error`() = runTest {
        val error = CredentialError.createGeneralError(Exception())
        coEvery { mockRefreshVerifiableCredentials() } returns listOf(error)

        assertEquals(listOf(error), collectErrorsOnLogin())

        verifyAllWorkDone()
    }

    @Test
    fun `AfterLoginWork continues when updating the push token fails with an error`() = runTest {
        val error = PushNotificationError.createGeneralError(Exception())
        coEvery { mockUpdatePushToken() } returns Err(error)

        assertEquals(listOf(error), collectErrorsOnLogin())

        verifyAllWorkDone()
    }

    @Test
    fun `AfterLoginWork continues when updating the credential statuses fails with an error`() = runTest {
        val error = CredentialStatusError.createGeneralError(Exception())
        coEvery { mockUpdateAllCredentialStatuses() } returns listOf(error)

        assertEquals(listOf(error), collectErrorsOnLogin())

        verifyAllWorkDone()
    }

    @Test
    fun `AfterLoginWork does not update the status of all credential and EId when the DB state changes to closed`() = runTest {
        // initially open
        stateFlow = MutableStateFlow(DatabaseState.OPEN)

        coEvery { mockDatabaseRepository.databaseState } returns stateFlow

        // because of the hot StateFlow we need to cancel the collection after some time
        val job = launch {
            useCase().collect {}
        }

        // change to closed
        stateFlow.value = DatabaseState.CLOSED

        advanceUntilIdle()
        job.cancel()

        coVerify(exactly = 0) {
            mockCredentialRefreshRepository.markRefreshed()
            mockRefreshVerifiableCredentials()
            mockRefreshDeferredCredentials()
            mockUpdateAllSIdStatuses()
            mockUpdateAllCredentialStatuses()
            mockUpdatePushToken()
        }
    }

    private fun TestScope.collectErrorsOnLogin(): List<AppError> {
        // initially closed
        stateFlow = MutableStateFlow(DatabaseState.CLOSED)

        coEvery { mockDatabaseRepository.databaseState } returns stateFlow

        val errors = mutableListOf<AppError>()
        // because of the hot StateFlow we need to cancel the collection after some time
        val job = launch {
            useCase().collect { error -> errors.add(error) }
        }

        // change to open (= login is done)
        stateFlow.value = DatabaseState.OPEN

        advanceUntilIdle()
        job.cancel()

        return errors
    }

    private fun verifyAllWorkDone() = coVerifyOrder {
        mockCredentialRefreshRepository.markRefreshed()
        mockRefreshDeferredCredentials()
        mockRefreshVerifiableCredentials()
        mockUpdateAllSIdStatuses()
        mockUpdatePushToken()
        mockUpdateAllCredentialStatuses()
    }
}
