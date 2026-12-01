package ch.admin.foitt.wallet.platform.ssi.domain.usecase.implementation

import android.content.Context
import ch.admin.foitt.wallet.platform.credential.domain.model.AnyCredentialDisplay
import ch.admin.foitt.wallet.platform.database.domain.model.DeferredCredentialEntity
import ch.admin.foitt.wallet.platform.locale.domain.usecase.GetLocalizedAndThemedDisplay
import ch.admin.foitt.wallet.platform.ssi.domain.model.GetCredentialsWithDetailsFlowError
import ch.admin.foitt.wallet.platform.ssi.domain.model.SsiError
import ch.admin.foitt.wallet.platform.ssi.domain.repository.DeferredCredentialRepository
import ch.admin.foitt.wallet.platform.ssi.domain.usecase.GetCredentialDisplay
import ch.admin.foitt.wallet.platform.utils.domain.usecase.GetImageDataFromUri
import ch.admin.foitt.wallet.util.assertErrorType
import ch.admin.foitt.wallet.util.assertOk
import ch.admin.foitt.wallet.util.assertOkNullable
import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Ok
import io.mockk.MockKAnnotations
import io.mockk.coEvery
import io.mockk.coVerifyOrder
import io.mockk.impl.annotations.MockK
import io.mockk.unmockkAll
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

class GetDeferredCredentialWithDetailFlowImplTest {

    @MockK
    private lateinit var mockAppContext: Context

    @MockK
    private lateinit var mockGetLocalizedAndThemedDisplay: GetLocalizedAndThemedDisplay

    @MockK
    private lateinit var mockDeferredCredentialRepository: DeferredCredentialRepository

    @MockK
    private lateinit var mockGetCredentialDisplay: GetCredentialDisplay

    @MockK
    private lateinit var mockGetImageDataFromUri: GetImageDataFromUri

    private val mockCredentialFlow = MutableStateFlow(Ok(deferredCredential))

    private lateinit var useCase: GetDeferredCredentialWithDetailFlowImpl

    @BeforeEach
    fun setUp() {
        MockKAnnotations.init(this)

        useCase = GetDeferredCredentialWithDetailFlowImpl(
            context = mockAppContext,
            deferredCredentialRepository = mockDeferredCredentialRepository,
            getLocalizedAndThemedDisplay = mockGetLocalizedAndThemedDisplay,
            getCredentialDisplay = mockGetCredentialDisplay,
            getImageDataFromUri = mockGetImageDataFromUri,
        )

        setupDefaultMocks()
    }

    @AfterEach
    fun tearDown() {
        unmockkAll()
    }

    @Test
    fun `A successful call returns the flow and follow specific steps`() = runTest {
        val result = useCase(CREDENTIAL_ID).firstOrNull()

        assertNotNull(result)
        result?.assertOk()

        coVerifyOrder {
            mockGetCredentialDisplay(CREDENTIAL_ID)
            mockDeferredCredentialRepository.getNullableByIdFlow(CREDENTIAL_ID)
            mockGetLocalizedAndThemedDisplay(any(), any())
        }
    }

    @Test
    fun `Errors returned by the DeferredCredentialWithDisplay repository are propagated`() = runTest {
        val exception = Exception("DB error")
        coEvery {
            mockDeferredCredentialRepository.getNullableByIdFlow(any())
        } returns flowOf(Err(SsiError.createGeneralError(exception)))

        val result = useCase(CREDENTIAL_ID).first()
        val error = result.assertErrorType(SsiError.General::class)
        assertEquals(exception, error.errorOccurrence.throwable)
    }

    @Test
    fun `Null result returned by the GetLocalizedDisplay usecase are propagated`() = runTest {
        coEvery { mockGetLocalizedAndThemedDisplay(any(), any()) } returns null
        val result = useCase(CREDENTIAL_ID).first()
        result.assertErrorType(GetCredentialsWithDetailsFlowError::class)
    }

    @Test
    fun `GetDeferredCredentialWithDetailFlow returns null when credential display fails`() = runTest {
        coEvery {
            mockGetCredentialDisplay(any())
        } returns flowOf(Err(SsiError.createGeneralError(IllegalStateException("display error"))))

        val result = useCase(CREDENTIAL_ID).firstOrNull()

        assertNotNull(result)
        val value = result?.assertOkNullable()
        assertEquals(null, value)
    }

    @Test
    fun `GetDeferredCredentialWithDetailFlow returns null when deferred credential is null`() = runTest {
        coEvery {
            mockDeferredCredentialRepository.getNullableByIdFlow(any())
        } returns flowOf(Ok(null))

        val result = useCase(CREDENTIAL_ID).firstOrNull()

        assertNotNull(result)
        val value = result?.assertOkNullable()
        assertEquals(null, value)
    }

    private fun setupDefaultMocks() {
        coEvery { mockAppContext.resources.configuration.isNightModeActive } returns false
        coEvery { mockDeferredCredentialRepository.getNullableByIdFlow(any()) } returns mockCredentialFlow
        coEvery { mockGetCredentialDisplay(any()) } returns flowOf(Ok(listOf(credentialDisplay)))
        coEvery { mockGetLocalizedAndThemedDisplay(any(), any()) } returns credentialDisplay
        coEvery { mockGetImageDataFromUri(any()) } returns null
    }

    companion object {
        const val CREDENTIAL_ID = 1L
        const val ENDPOINT = "endpoint"
        const val NAME = "name"
        const val LOCALE = "locale"

        val credentialDisplay = AnyCredentialDisplay(
            locale = LOCALE,
            name = NAME,
        )

        private val deferredCredential = DeferredCredentialEntity(
            credentialId = CREDENTIAL_ID,
            transactionId = "transactionId",
            endpoint = ENDPOINT,
        )
    }
}
