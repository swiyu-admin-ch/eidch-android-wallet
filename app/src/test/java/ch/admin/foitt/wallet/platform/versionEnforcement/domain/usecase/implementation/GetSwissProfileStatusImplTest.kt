package ch.admin.foitt.wallet.platform.versionEnforcement.domain.usecase.implementation

import ch.admin.foitt.wallet.platform.versionEnforcement.domain.model.SwissProfile
import ch.admin.foitt.wallet.platform.versionEnforcement.domain.model.VersionEnforcementError
import ch.admin.foitt.wallet.platform.versionEnforcement.domain.usecase.GetSwissProfile
import ch.admin.foitt.wallet.platform.versionEnforcement.domain.usecase.GetSwissProfileStatus
import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Ok
import io.mockk.MockKAnnotations
import io.mockk.coEvery
import io.mockk.every
import io.mockk.impl.annotations.MockK
import io.mockk.unmockkAll
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertNull

class GetSwissProfileStatusImplTest {
    @MockK
    private lateinit var mockGetSwissProfile: GetSwissProfile

    @MockK
    private lateinit var mockSwissProfile: SwissProfile

    private lateinit var useCase: GetSwissProfileStatus

    @BeforeEach
    fun setUp() {
        MockKAnnotations.init(this)

        coEvery { mockGetSwissProfile(PROFILE_VERSION) } returns Ok(mockSwissProfile)
        every { mockSwissProfile.status } returns SwissProfile.Status.CURRENT

        useCase = GetSwissProfileStatusImpl(mockGetSwissProfile)
    }

    @AfterEach
    fun tearDown() {
        unmockkAll()
    }

    @Test
    fun `valid profile returns the status`() = runTest {
        assertEquals(SwissProfile.Status.CURRENT, useCase(PROFILE_VERSION))
    }

    @Test
    fun `profile error returns null`() = runTest {
        coEvery { mockGetSwissProfile(PROFILE_VERSION) } returns Err(VersionEnforcementError.createNoSwissProfileInfoError())
        assertNull(useCase(PROFILE_VERSION))
    }

    private companion object {
        const val PROFILE_VERSION = "swiss-profile-vc:1"
    }
}
