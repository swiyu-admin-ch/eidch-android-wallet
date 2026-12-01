package ch.admin.foitt.wallet.platform.versionEnforcement.domain.usecase.implementation

import ch.admin.foitt.wallet.platform.versionEnforcement.domain.model.SwissProfile
import ch.admin.foitt.wallet.platform.versionEnforcement.domain.model.VersionEnforcement
import ch.admin.foitt.wallet.platform.versionEnforcement.domain.model.VersionEnforcementError
import ch.admin.foitt.wallet.platform.versionEnforcement.domain.usecase.GetSwissProfile
import ch.admin.foitt.wallet.platform.versionEnforcement.domain.usecase.GetVersionEnforcement
import ch.admin.foitt.wallet.util.assertErrorType
import ch.admin.foitt.wallet.util.assertOk
import ch.admin.foitt.wallet.util.assertOkNullable
import com.github.michaelbull.result.Ok
import io.mockk.MockKAnnotations
import io.mockk.coEvery
import io.mockk.every
import io.mockk.impl.annotations.MockK
import io.mockk.mockk
import io.mockk.unmockkAll
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

class GetSwissProfileImplTest {
    @MockK
    private lateinit var mockGetVersionEnforcement: GetVersionEnforcement

    private lateinit var useCase: GetSwissProfile

    @BeforeEach
    fun setUp() {
        MockKAnnotations.init(this)
        useCase = GetSwissProfileImpl(mockGetVersionEnforcement)
    }

    @AfterEach
    fun tearDown() {
        unmockkAll()
    }

    @Test
    fun `no version enforcement data returns error`() = runTest {
        coEvery { mockGetVersionEnforcement() } returns Ok(null)

        useCase("swiss-profile-vc:1").assertErrorType(VersionEnforcementError.NoSwissProfileInfo::class)
    }

    @Test
    fun `no vc profiles returns error`() = runTest {
        coEvery { mockGetVersionEnforcement() } returns Ok(versionEnforcement(emptyList()))

        useCase("swiss-profile-vc:1").assertErrorType(VersionEnforcementError.NoSwissProfileInfo::class)
    }

    @Test
    fun `missing swiss profile lifecycle returns error`() = runTest {
        val enforcement = mockk<VersionEnforcement> { every { swissProfileLifecycle } returns null }
        coEvery { mockGetVersionEnforcement() } returns Ok(enforcement)

        useCase("swiss-profile-vc:1").assertErrorType(VersionEnforcementError.NoSwissProfileInfo::class)
    }

    @Test
    fun `no vc profile of type verifiable credential returns error`() = runTest {
        val profiles = listOf(profile(type = SwissProfile.ProfileType.ISSUANCE, version = "1"))
        coEvery { mockGetVersionEnforcement() } returns Ok(versionEnforcement(profiles))

        useCase("swiss-profile-vc:1").assertErrorType(VersionEnforcementError.NoSwissProfileInfo::class)
    }

    @Test
    fun `matching version returns profile`() = runTest {
        val profile = profile(status = SwissProfile.Status.DEPRECATED, version = "1")
        coEvery { mockGetVersionEnforcement() } returns Ok(versionEnforcement(listOf(profile)))

        val result = useCase("swiss-profile-vc:1").assertOk()
        assertEquals(profile, result)
    }

    @Test
    fun `multiple versions returns the first matching profile`() = runTest {
        val profile = profile(status = SwissProfile.Status.DEPRECATED, version = "1")
        val profile2 = profile(status = SwissProfile.Status.END_OF_LIFE, version = "1")
        coEvery { mockGetVersionEnforcement() } returns Ok(versionEnforcement(listOf(profile, profile2)))

        val result = useCase("swiss-profile-vc:1").assertOk()
        assertEquals(profile, result)
    }

    @Test
    fun `unknown version returns null`() = runTest {
        val profiles = listOf(profile(status = SwissProfile.Status.CURRENT, version = "1"))
        coEvery { mockGetVersionEnforcement() } returns Ok(versionEnforcement(profiles))

        useCase("swiss-profile-vc:99").assertOkNullable()
    }

    @Test
    fun `version without swiss-profile-vc prefix returns null`() = runTest {
        val profiles = listOf(profile(status = SwissProfile.Status.CURRENT, version = "1"))
        coEvery { mockGetVersionEnforcement() } returns Ok(versionEnforcement(profiles))

        useCase("1").assertOkNullable()
    }

    @Test
    fun `null profile version returns null`() = runTest {
        val profiles = listOf(profile(status = SwissProfile.Status.CURRENT, version = "1"))
        coEvery { mockGetVersionEnforcement() } returns Ok(versionEnforcement(profiles))

        useCase(null).assertOkNullable()
    }

    private fun versionEnforcement(vc: List<SwissProfile>): VersionEnforcement = mockk {
        every { swissProfileLifecycle } returns VersionEnforcement.SwissProfileLifecycle(vc = vc)
    }

    private fun profile(
        type: SwissProfile.ProfileType = SwissProfile.ProfileType.VERIFIABLE_CREDENTIAL,
        status: SwissProfile.Status = SwissProfile.Status.CURRENT,
        version: String,
    ) = SwissProfile(type = type, status = status, version = version)
}
