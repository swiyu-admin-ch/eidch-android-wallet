package ch.admin.foitt.wallet.platform.versionEnforcement.domain.usecase.implementation

import ch.admin.foitt.wallet.platform.locale.domain.usecase.GetLocalizedDisplay
import ch.admin.foitt.wallet.platform.utils.AppVersion
import ch.admin.foitt.wallet.platform.versionEnforcement.domain.model.AppVersionInfo
import ch.admin.foitt.wallet.platform.versionEnforcement.domain.model.EnforcementType
import ch.admin.foitt.wallet.platform.versionEnforcement.domain.model.VersionEnforcement
import ch.admin.foitt.wallet.platform.versionEnforcement.domain.model.VersionEnforcementError
import ch.admin.foitt.wallet.platform.versionEnforcement.domain.usecase.GetAppVersion
import ch.admin.foitt.wallet.platform.versionEnforcement.domain.usecase.GetDeviceModel
import ch.admin.foitt.wallet.platform.versionEnforcement.domain.usecase.GetOSVersion
import ch.admin.foitt.wallet.platform.versionEnforcement.domain.usecase.GetVersionEnforcement
import ch.admin.foitt.wallet.util.assertErrorType
import ch.admin.foitt.wallet.util.assertOk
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
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource
import java.time.LocalDate

class FetchAppVersionInfoImplTest {

    @MockK
    private lateinit var mockGetAppVersion: GetAppVersion

    @MockK
    private lateinit var mockGetOSVersion: GetOSVersion

    @MockK
    private lateinit var mockGetDeviceModel: GetDeviceModel

    @MockK
    private lateinit var mockGetVersionEnforcement: GetVersionEnforcement

    @MockK
    private lateinit var mockGetLocalizedDisplay: GetLocalizedDisplay

    private lateinit var useCase: FetchAppVersionInfoImpl

    @BeforeEach
    fun setUp() {
        MockKAnnotations.init(this)

        useCase = FetchAppVersionInfoImpl(
            getVersionEnforcement = mockGetVersionEnforcement,
            getAppVersion = mockGetAppVersion,
            getLocalizedDisplay = mockGetLocalizedDisplay,
            getOsVersion = mockGetOSVersion,
            getDeviceModel = mockGetDeviceModel,
        )

        setupDefaultMocks()
    }

    @AfterEach
    fun tearDown() {
        unmockkAll()
    }

    @Test
    fun `Fetching app version info where OS version is too low returns blocked`() = runTest {
        every { mockGetOSVersion() } returns "14"

        coEvery { mockGetVersionEnforcement() } returns Ok(
            defaultVersionEnforcement
        )

        val info = useCase().assertOk()

        assertTrue(info is AppVersionInfo.Blocked)
        info as AppVersionInfo.Blocked
        assertEquals(EnforcementType.OS_UPDATE, info.type)
    }

    @Test
    fun `Fetching app version info where device is blacklisted returns blocked`() = runTest {
        coEvery { mockGetVersionEnforcement() } returns Ok(
            defaultVersionEnforcement.copy(deviceBlacklist = listOf(DEVICE_MODEL))
        )

        val info = useCase().assertOk()

        assertTrue(info is AppVersionInfo.Blocked)
        info as AppVersionInfo.Blocked
        assertEquals(EnforcementType.DEVICE_BLACKLIST, info.type)
    }

    @Test
    fun `Fetching app version info where version is lower than a forced version returns blocked`() = runTest {
        mockVersions(
            appVersion = appVersion,
            forcedVersion = forcedVersion,
        )

        val info = useCase().assertOk()

        assertTrue(info is AppVersionInfo.Blocked)
        info as AppVersionInfo.Blocked
        assertEquals(TITLE, info.title)
        assertEquals(TEXT, info.text)
        assertEquals(EnforcementType.APP_BLOCKED, info.type)
    }

    @Test
    fun `Fetching app version info where a newer optional version exists returns update suggested`() = runTest {
        val suggestedVersion = VersionEnforcement.Versions(
            message = listOf(display),
            releaseDate = LocalDate.now(),
            supportUntil = LocalDate.now().plusDays(365),
            updateType = "optional",
            version = forcedVersion,
        )

        coEvery { mockGetVersionEnforcement() } returns Ok(
            defaultVersionEnforcement.copy(versions = listOf(suggestedVersion))
        )

        val info = useCase().assertOk()

        assertTrue(info is AppVersionInfo.Blocked)
        info as AppVersionInfo.Blocked
        assertEquals(EnforcementType.UPDATE_SUGGESTED, info.type)
    }

    @Test
    fun `Fetching app version info where optional version has supportUntil in the past returns blocked (BR-MVS-04)`() = runTest {
        val expiredVersion = VersionEnforcement.Versions(
            message = listOf(display),
            releaseDate = LocalDate.now().minusDays(100),
            supportUntil = LocalDate.now().minusDays(1),
            updateType = "optional",
            version = appVersion,
        )

        coEvery { mockGetVersionEnforcement() } returns Ok(
            defaultVersionEnforcement.copy(versions = listOf(expiredVersion))
        )

        val info = useCase().assertOk()

        assertTrue(info is AppVersionInfo.Blocked)
        info as AppVersionInfo.Blocked
        assertEquals(EnforcementType.APP_BLOCKED, info.type)
    }

    @Test
    fun `Fetching app version info where optional version has no supportUntil and expired lifetime returns blocked (BR-MVS-05)`() = runTest {
        val expiredVersion = VersionEnforcement.Versions(
            message = listOf(display),
            releaseDate = LocalDate.now().minusDays(31),
            supportUntil = null,
            updateType = "optional",
            version = appVersion,
        )

        coEvery { mockGetVersionEnforcement() } returns Ok(
            defaultVersionEnforcement.copy(
                lifetime = 30,
                versions = listOf(expiredVersion),
            )
        )

        val info = useCase().assertOk()

        assertTrue(info is AppVersionInfo.Blocked)
        info as AppVersionInfo.Blocked
        assertEquals(EnforcementType.APP_BLOCKED, info.type)
    }

    @Test
    fun `Fetching app version info where optional version has no supportUntil and valid lifetime returns update suggested (BR-MVS-06)`() = runTest {
        val suggestedVersion = VersionEnforcement.Versions(
            message = listOf(display),
            releaseDate = LocalDate.now().minusDays(10),
            supportUntil = null,
            updateType = "optional",
            version = forcedVersion,
        )

        coEvery { mockGetVersionEnforcement() } returns Ok(
            defaultVersionEnforcement.copy(
                lifetime = 30,
                versions = listOf(suggestedVersion),
            )
        )

        val info = useCase().assertOk()

        assertTrue(info is AppVersionInfo.Blocked)
        info as AppVersionInfo.Blocked
        assertEquals(EnforcementType.UPDATE_SUGGESTED, info.type)
    }

    @Test
    fun `Fetching app version info where optional version has future supportUntil even if lifetime expired returns update suggested`() = runTest {
        val validVersion = VersionEnforcement.Versions(
            message = listOf(display),
            releaseDate = LocalDate.now().minusDays(100),
            supportUntil = LocalDate.now().plusDays(30),
            updateType = "optional",
            version = forcedVersion,
        )

        coEvery { mockGetVersionEnforcement() } returns Ok(
            defaultVersionEnforcement.copy(
                lifetime = 30,
                versions = listOf(validVersion),
            )
        )

        val info = useCase().assertOk()

        assertTrue(info is AppVersionInfo.Blocked)
        info as AppVersionInfo.Blocked
        assertEquals(EnforcementType.UPDATE_SUGGESTED, info.type)
    }

    @ParameterizedTest
    @ValueSource(strings = [APP_VERSION, FORCED_APP_VERSION])
    fun `Fetching app version info where version is equal or higher than forced version returns valid`(
        version: String
    ) = runTest {
        mockVersions(
            appVersion = AppVersion(version),
            forcedVersion = appVersion,
        )

        val info = useCase().assertOk()

        assertTrue(info is AppVersionInfo.Valid)
    }

    @Test
    fun `Fetching app version info where version is blocked and no localized display is found returns blocked`() = runTest {
        mockVersions(
            appVersion = appVersion,
            forcedVersion = forcedVersion,
        )
        every { mockGetLocalizedDisplay.invoke<VersionEnforcement.Display>(any()) } returns null

        val info = useCase().assertOk()

        assertTrue(info is AppVersionInfo.Blocked)
        info as AppVersionInfo.Blocked
        assertEquals(null, info.title)
        assertEquals(null, info.text)
    }

    @Test
    fun `Fetching app version info where no info is available returns valid`() = runTest {
        coEvery { mockGetVersionEnforcement() } returns Ok(null)

        val info = useCase().assertOk()

        assertTrue(info is AppVersionInfo.Valid)
    }

    @Test
    fun `Fetching app version info where repository has an error returns the error`() = runTest {
        coEvery {
            mockGetVersionEnforcement()
        } returns Err(VersionEnforcementError.createGeneralError(null))

        useCase().assertErrorType(VersionEnforcementError.General::class)
    }

    private fun setupDefaultMocks() {
        every { mockGetAppVersion() } returns appVersion
        every { mockGetOSVersion() } returns CURRENT_OS_VERSION
        every { mockGetDeviceModel() } returns DEVICE_MODEL

        every { mockGetLocalizedDisplay.invoke<VersionEnforcement.Display>(any()) } returns display

        coEvery {
            mockGetVersionEnforcement()
        } returns Ok(defaultVersionEnforcement)
    }

    private fun mockVersions(
        appVersion: AppVersion,
        forcedVersion: AppVersion? = null,
    ) {
        every { mockGetAppVersion() } returns appVersion

        val versions = forcedVersion?.let {
            listOf(
                VersionEnforcement.Versions(
                    message = listOf(display),
                    releaseDate = LocalDate.now(),
                    supportUntil = LocalDate.now().plusDays(30),
                    updateType = "forced",
                    version = it
                )
            )
        } ?: defaultVersionEnforcement.versions

        coEvery {
            mockGetVersionEnforcement()
        } returns Ok(defaultVersionEnforcement.copy(versions = versions))
    }

    private companion object {
        const val TITLE = "title"
        const val TEXT = "text"
        const val APP_VERSION = "1.1.0"
        const val FORCED_APP_VERSION = "1.2.0"
        const val CURRENT_OS_VERSION = "16"
        const val DEVICE_MODEL = "Pixel 9"

        val appVersion = AppVersion(APP_VERSION)
        val forcedVersion = AppVersion(FORCED_APP_VERSION)

        val display = VersionEnforcement.Display(
            title = TITLE,
            text = TEXT,
            locale = "en"
        )

        val defaultVersionEnforcement = VersionEnforcement(
            appId = "ch.admin.foitt.wallet",
            displays = listOf(display),
            lifetime = 30,
            deviceBlacklist = emptyList(),
            minOSVersion = AppVersion("15"),
            platform = VersionEnforcement.Platform.ANDROID,
            storeUrl = "https://play.google.com/store/apps/details?id=ch.admin.foitt.wallet",
            versions = listOf(
                VersionEnforcement.Versions(
                    message = listOf(display),
                    releaseDate = LocalDate.now().minusDays(10),
                    supportUntil = LocalDate.now().plusDays(365),
                    updateType = "optional",
                    version = appVersion
                )
            )
        )
    }
}
