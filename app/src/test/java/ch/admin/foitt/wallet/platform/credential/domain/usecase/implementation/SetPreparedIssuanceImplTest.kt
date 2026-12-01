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
import io.mockk.verify
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

class SetPreparedIssuanceImplTest {

    @MockK
    private lateinit var mockDestinationScopedComponentManager: DestinationScopedComponentManager

    @MockK
    private lateinit var mockCredentialIssuerEntryPoint: CredentialIssuerEntryPoint

    @MockK(relaxed = true)
    private lateinit var mockPreparedIssuanceRepository: PreparedIssuanceRepository

    private val preparedIssuance = mockk<PreparedIssuance>()

    private lateinit var useCase: SetPreparedIssuanceImpl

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

        useCase = SetPreparedIssuanceImpl(
            destinationScopedComponentManager = mockDestinationScopedComponentManager,
        )
    }

    @AfterEach
    fun tearDown() {
        unmockkAll()
    }

    @Test
    fun `Setting the prepared issuance stores it in the credential issuer scope`() {
        useCase(preparedIssuance)

        verify(exactly = 1) { mockPreparedIssuanceRepository.setPreparedIssuance(preparedIssuance) }
    }
}
