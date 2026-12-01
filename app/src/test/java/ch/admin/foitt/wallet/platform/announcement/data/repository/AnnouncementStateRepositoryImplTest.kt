package ch.admin.foitt.wallet.platform.announcement.data.repository

import ch.admin.foitt.wallet.platform.announcement.domain.model.AnnouncementError
import ch.admin.foitt.wallet.platform.database.data.dao.AnnouncementStateDao
import ch.admin.foitt.wallet.platform.database.data.dao.DaoProvider
import ch.admin.foitt.wallet.platform.database.domain.model.AnnouncementStateEntity
import ch.admin.foitt.wallet.util.assertErrorType
import ch.admin.foitt.wallet.util.assertOk
import io.mockk.MockKAnnotations
import io.mockk.every
import io.mockk.impl.annotations.MockK
import io.mockk.unmockkAll
import io.mockk.verify
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

class AnnouncementStateRepositoryImplTest {

    @MockK
    private lateinit var mockDaoProvider: DaoProvider

    @MockK(relaxed = true)
    private lateinit var mockAnnouncementStateDao: AnnouncementStateDao

    private val testDispatcher = StandardTestDispatcher()

    private lateinit var repository: AnnouncementStateRepositoryImpl

    @BeforeEach
    fun setUp() {
        MockKAnnotations.init(this)
        every { mockDaoProvider.announcementStateDaoFlow } returns MutableStateFlow(mockAnnouncementStateDao)

        repository = AnnouncementStateRepositoryImpl(
            ioDispatcher = testDispatcher,
            daoProvider = mockDaoProvider,
        )
    }

    @AfterEach
    fun tearDown() {
        unmockkAll()
    }

    @Test
    fun `Getting the announcement states returns the stored states`() = runTest(testDispatcher) {
        every { mockAnnouncementStateDao.getAllFlow() } returns flowOf(listOf(ANNOUNCEMENT_STATE))

        assertEquals(listOf(ANNOUNCEMENT_STATE), repository.getAnnouncementStatesFlow().first().assertOk())
    }

    @Test
    fun `Getting the announcement states errors are mapped to general error`() = runTest(testDispatcher) {
        every { mockAnnouncementStateDao.getAllFlow() } returns flow { throw IllegalStateException() }

        repository.getAnnouncementStatesFlow().first().assertErrorType(AnnouncementError.General::class)
    }

    @Test
    fun `Hiding an announcement stores it as not shown`() = runTest(testDispatcher) {
        repository.hideAnnouncement(ANNOUNCEMENT_ID).assertOk()

        verify { mockAnnouncementStateDao.insert(ANNOUNCEMENT_STATE) }
    }

    @Test
    fun `Hiding an announcement error is mapped to a general error`() = runTest(testDispatcher) {
        every { mockAnnouncementStateDao.insert(any()) } throws IllegalStateException()

        repository.hideAnnouncement(ANNOUNCEMENT_ID).assertErrorType(AnnouncementError.General::class)
    }

    private companion object {
        const val ANNOUNCEMENT_ID = "announcement"

        val ANNOUNCEMENT_STATE = AnnouncementStateEntity(announcementId = ANNOUNCEMENT_ID, show = false)
    }
}
