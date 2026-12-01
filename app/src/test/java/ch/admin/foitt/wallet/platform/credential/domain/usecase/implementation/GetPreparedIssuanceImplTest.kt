package ch.admin.foitt.wallet.platform.credential.domain.usecase.implementation

import ch.admin.foitt.wallet.platform.credential.di.CredentialIssuerEntryPoint
import ch.admin.foitt.wallet.platform.credential.domain.model.PreparedIssuance
import ch.admin.foitt.wallet.platform.credential.domain.repository.PreparedIssuanceRepository
import ch.admin.foitt.wallet.platform.navigation.DestinationScopedComponentManager
import ch.admin.foitt.wallet.platform.navigation.domain.model.ComponentScope
import io.mockk.MockKAnnotations
import io.mockk.every
import io.mockk.impl.annotations.MockK
import io.mockk.mockk
import io.mockk.unmockkAll
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

class GetPreparedIssuanceImplTest {

    @MockK
    private lateinit var mockDestinationScopedComponentManager: DestinationScopedComponentManager

    @MockK
    private lateinit var mockCredentialIssuerEntryPoint: CredentialIssuerEntryPoint

    @MockK(relaxed = true)
    private lateinit var mockPreparedIssuanceRepository: PreparedIssuanceRepository

    private val preparedIssuance = mockk<PreparedIssuance>()

    private lateinit var useCase: GetPreparedIssuanceImpl

    @BeforeEach
    fun setUp() {
        MockKAnnotations.init(this)

        every {
            mockDestinationScopedComponentManager.getEntryPoint(
                entryPointClass = CredentialIssuerEntryPoint::class.java,
                componentScope = ComponentScope.CredentialIssuer,
            )
        } returns mockCredentialIssuerEntryPoint
        every { mockCredentialIssuerEntryPoint.preparedIssuanceRepository() } returns mockPreparedIssuanceRepository

        useCase = GetPreparedIssuanceImpl(
            destinationScopedComponentManager = mockDestinationScopedComponentManager,
        )
    }

    @AfterEach
    fun tearDown() {
        unmockkAll()
    }

    @Test
    fun `Getting the prepared issuance returns the one of the credential issuer scope`() {
        every { mockPreparedIssuanceRepository.preparedIssuance } returns preparedIssuance

        assertEquals(preparedIssuance, useCase())
    }

    @Test
    fun `Getting the prepared issuance returns null if none was set`() {
        every { mockPreparedIssuanceRepository.preparedIssuance } returns null

        assertEquals(null, useCase())
    }
}
