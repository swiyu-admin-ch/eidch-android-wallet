package ch.admin.foitt.wallet.platform.announcement.domain.usecase.implementation

import ch.admin.foitt.wallet.platform.announcement.domain.model.AnnouncementError
import ch.admin.foitt.wallet.platform.announcement.domain.repository.AnnouncementStateRepository
import ch.admin.foitt.wallet.platform.announcement.domain.usecase.DismissAnnouncement
import ch.admin.foitt.wallet.util.assertErrorType
import ch.admin.foitt.wallet.util.assertOk
import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Ok
import io.mockk.MockKAnnotations
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.impl.annotations.MockK
import io.mockk.unmockkAll
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

class DismissAnnouncementImplTest {
    @MockK
    private lateinit var mockAnnouncementStateRepository: AnnouncementStateRepository

    private lateinit var useCase: DismissAnnouncement

    @BeforeEach
    fun setUp() {
        MockKAnnotations.init(this)

        useCase = DismissAnnouncementImpl(
            announcementStateRepository = mockAnnouncementStateRepository,
        )

        coEvery { mockAnnouncementStateRepository.hideAnnouncement(ANNOUNCEMENT_ID) } returns Ok(Unit)
    }

    @AfterEach
    fun tearDown() {
        unmockkAll()
    }

    @Test
    fun `Dismissing an announcement hides it and returns success`() = runTest {
        useCase(ANNOUNCEMENT_ID).assertOk()

        coVerify { mockAnnouncementStateRepository.hideAnnouncement(ANNOUNCEMENT_ID) }
    }

    @Test
    fun `Dismissing an announcement error maps to a general errors`() = runTest {
        coEvery {
            mockAnnouncementStateRepository.hideAnnouncement(ANNOUNCEMENT_ID)
        } returns Err(AnnouncementError.createGeneralError())

        useCase(ANNOUNCEMENT_ID).assertErrorType(AnnouncementError.General::class)
    }

    private companion object {
        const val ANNOUNCEMENT_ID = "announcement"
    }
}
