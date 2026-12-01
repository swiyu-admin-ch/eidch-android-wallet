package ch.admin.foitt.wallet.platform.credentialRefresh

import ch.admin.foitt.openid4vc.domain.model.TokenType
import ch.admin.foitt.wallet.platform.credential.domain.model.CredentialError
import ch.admin.foitt.wallet.platform.credentialRefresh.domain.model.CredentialRefreshDataError
import ch.admin.foitt.wallet.platform.credentialRefresh.domain.repository.CredentialRefreshDataRepository
import ch.admin.foitt.wallet.platform.credentialRefresh.domain.usecase.FetchCredentialRefreshDisabled
import ch.admin.foitt.wallet.platform.credentialRefresh.domain.usecase.implementation.IsCredentialRefreshableImpl
import ch.admin.foitt.wallet.platform.database.domain.model.CredentialAuthenticationEntity
import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Ok
import io.mockk.MockKAnnotations
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.impl.annotations.MockK
import io.mockk.unmockkAll
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

class IsCredentialRefreshableImplTest {

    @MockK
    private lateinit var mockCredentialRefreshDataRepository: CredentialRefreshDataRepository

    @MockK
    private lateinit var mockFetchCredentialRefreshDisabled: FetchCredentialRefreshDisabled

    private lateinit var useCase: IsCredentialRefreshableImpl

    private val credentialId = 1L

    private val credentialAuthentication = CredentialAuthenticationEntity(
        id = 1,
        credentialId = credentialId,
        tokenType = TokenType.BEARER,
        accessToken = "accessToken",
        refreshToken = "refreshToken",
    )

    @BeforeEach
    fun setUp() {
        MockKAnnotations.init(this)

        useCase = IsCredentialRefreshableImpl(
            credentialRefreshDataRepository = mockCredentialRefreshDataRepository,
            fetchCredentialRefreshDisabled = mockFetchCredentialRefreshDisabled,
        )

        setupDefaultMocks()
    }

    @AfterEach
    fun tearDown() {
        unmockkAll()
    }

    @Test
    fun `A credential with a refresh token and refreshing enabled is refreshable`() = runTest {
        assertEquals(true, useCase(credentialId))
    }

    @Test
    fun `A credential without a refresh token is not refreshable and does not fetch the metadata`() = runTest {
        coEvery {
            mockCredentialRefreshDataRepository.getCredentialAuthenticationById(credentialId)
        } returns Ok(credentialAuthentication.copy(refreshToken = null))

        assertEquals(false, useCase(credentialId))

        coVerify(exactly = 0) {
            mockFetchCredentialRefreshDisabled(any())
        }
    }

    @Test
    fun `A credential without authentication data is not refreshable and does not fetch the metadata`() = runTest {
        coEvery {
            mockCredentialRefreshDataRepository.getCredentialAuthenticationById(credentialId)
        } returns Ok(null)

        assertEquals(false, useCase(credentialId))

        coVerify(exactly = 0) {
            mockFetchCredentialRefreshDisabled(any())
        }
    }

    @Test
    fun `A repository error is reported as not refreshable and does not fetch the metadata`() = runTest {
        coEvery {
            mockCredentialRefreshDataRepository.getCredentialAuthenticationById(credentialId)
        } returns Err(CredentialRefreshDataError.createGeneralError(IllegalStateException("get credential authentication error")))

        assertEquals(false, useCase(credentialId))

        coVerify(exactly = 0) {
            mockFetchCredentialRefreshDisabled(any())
        }
    }

    @Test
    fun `A credential with refreshing disabled is not refreshable`() = runTest {
        coEvery { mockFetchCredentialRefreshDisabled(credentialId) } returns Ok(true)

        assertEquals(false, useCase(credentialId))
    }

    @Test
    fun `A credential whose metadata cannot be fetched is refreshable`() = runTest {
        coEvery {
            mockFetchCredentialRefreshDisabled(credentialId)
        } returns Err(CredentialError.createGeneralError(null))

        assertEquals(true, useCase(credentialId))
    }

    private fun setupDefaultMocks() {
        coEvery {
            mockCredentialRefreshDataRepository.getCredentialAuthenticationById(any())
        } returns Ok(credentialAuthentication)
        coEvery { mockFetchCredentialRefreshDisabled(any()) } returns Ok(false)
    }
}
