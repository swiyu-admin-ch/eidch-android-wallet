package ch.admin.foitt.wallet.platform.announcement.domain.usecase.implementation

import ch.admin.foitt.wallet.platform.announcement.domain.model.Announcement
import ch.admin.foitt.wallet.platform.announcement.domain.model.AnnouncementError
import ch.admin.foitt.wallet.platform.announcement.domain.repository.AnnouncementStateRepository
import ch.admin.foitt.wallet.platform.announcement.domain.usecase.GetVisibleAnnouncementsFlow
import ch.admin.foitt.wallet.platform.database.domain.model.AnnouncementStateEntity
import ch.admin.foitt.wallet.platform.utils.AppVersion
import ch.admin.foitt.wallet.platform.versionEnforcement.domain.usecase.GetAppVersion
import ch.admin.foitt.wallet.util.assertErrorType
import ch.admin.foitt.wallet.util.assertOk
import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Ok
import io.mockk.MockKAnnotations
import io.mockk.every
import io.mockk.impl.annotations.MockK
import io.mockk.unmockkAll
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.last
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

class GetVisibleAnnouncementsFlowImplTest {
    @MockK
    private lateinit var mockAnnouncementStateRepository: AnnouncementStateRepository

    @MockK
    private lateinit var mockGetAppVersion: GetAppVersion

    private lateinit var useCase: GetVisibleAnnouncementsFlow

    @BeforeEach
    fun setUp() {
        MockKAnnotations.init(this)

        useCase = GetVisibleAnnouncementsFlowImpl(
            announcementStateRepository = mockAnnouncementStateRepository,
            getAppVersion = mockGetAppVersion,
            announcements = listOf(OLD_ANNOUNCEMENT, CURRENT_ANNOUNCEMENT, NEW_ANNOUNCEMENT, HIDDEN_IF_NO_ENTRY_ANNOUNCEMENT),
        )

        every { mockGetAppVersion() } returns AppVersion(CURRENT_VERSION)
        every { mockAnnouncementStateRepository.getAnnouncementStatesFlow() } returns flowOf(Ok(emptyList()))
    }

    @AfterEach
    fun tearDown() {
        unmockkAll()
    }

    @Test
    fun `Announcements without a db entry are visible`() = runTest {
        val result = useCase().first().assertOk()

        assertEquals(listOf(CURRENT_ANNOUNCEMENT, OLD_ANNOUNCEMENT), result)
    }

    @Test
    fun `Announcements with a db entry with show true are visible`() = runTest {
        every { mockAnnouncementStateRepository.getAnnouncementStatesFlow() } returns flowOf(
            Ok(
                listOf(
                    AnnouncementStateEntity(announcementId = OLD_ANNOUNCEMENT.id, show = true),
                    AnnouncementStateEntity(announcementId = CURRENT_ANNOUNCEMENT.id, show = true)
                )
            )
        )

        val result = useCase().first().assertOk()

        assertEquals(listOf(CURRENT_ANNOUNCEMENT, OLD_ANNOUNCEMENT), result)
    }

    @Test
    fun `Announcements with a db entry with show false are not visible`() = runTest {
        every { mockAnnouncementStateRepository.getAnnouncementStatesFlow() } returns flowOf(
            Ok(listOf(AnnouncementStateEntity(announcementId = OLD_ANNOUNCEMENT.id, show = false)))
        )

        val result = useCase().first().assertOk()

        assertFalse(OLD_ANNOUNCEMENT in result)
    }

    @Test
    fun `Announcements without a db entry but with showIfNoEntry false are not visible`() = runTest {
        val result = useCase().first().assertOk()

        assertFalse(HIDDEN_IF_NO_ENTRY_ANNOUNCEMENT in result)
    }

    @Test
    fun `Announcements for a newer app version are not visible`() = runTest {
        val result = useCase().first().assertOk()

        assertFalse(NEW_ANNOUNCEMENT in result)
    }

    @Test
    fun `Getting the visible announcements with updates returns the latest value`() = runTest {
        every { mockAnnouncementStateRepository.getAnnouncementStatesFlow() } returns flowOf(
            Ok(emptyList()),
            Ok(listOf(AnnouncementStateEntity(announcementId = CURRENT_ANNOUNCEMENT.id, show = false))),
        )

        val result = useCase().last().assertOk()

        assertFalse(CURRENT_ANNOUNCEMENT in result)
    }

    @Test
    fun `Getting the visible announcements error is mapped`() = runTest {
        every {
            mockAnnouncementStateRepository.getAnnouncementStatesFlow()
        } returns flowOf(Err(AnnouncementError.createGeneralError()))

        useCase().first().assertErrorType(AnnouncementError.General::class)
    }

    private companion object {
        const val OLD_VERSION = "1.9.0"
        const val CURRENT_VERSION = "1.10.0"
        const val NEW_VERSION = "2.0.0"

        val OLD_ANNOUNCEMENT = Announcement(
            id = "old",
            sinceVersion = AppVersion(OLD_VERSION),
            title = 1,
            body = 2,
            detailTitle = 3,
            detailBody = 4,
            detailImage = 5,
        )
        val CURRENT_ANNOUNCEMENT = Announcement(
            id = "current",
            sinceVersion = AppVersion(CURRENT_VERSION),
            title = 6,
            body = 7,
            detailTitle = 8,
            detailBody = 9,
            detailImage = 10,
        )
        val NEW_ANNOUNCEMENT = Announcement(
            id = "future",
            sinceVersion = AppVersion(NEW_VERSION),
            title = 11,
            body = 12,
            detailTitle = 13,
            detailBody = 14,
            detailImage = 15,
        )
        val HIDDEN_IF_NO_ENTRY_ANNOUNCEMENT = Announcement(
            id = "hiddenIfNoEntry",
            sinceVersion = AppVersion(OLD_VERSION),
            title = 16,
            body = 17,
            detailTitle = 18,
            detailBody = 19,
            detailImage = 20,
            showIfNoEntry = false,
        )
    }
}
