package ch.admin.foitt.openid4vc.domain.usecase.implementation

import ch.admin.foitt.openid4vc.domain.model.presentationRequest.AuthorizationResponseErrorBody
import ch.admin.foitt.openid4vc.domain.model.presentationRequest.AuthorizationResponseResponse
import ch.admin.foitt.openid4vc.domain.model.presentationRequest.PresentationRequestError
import ch.admin.foitt.openid4vc.domain.repository.PresentationRequestRepository
import ch.admin.foitt.openid4vc.domain.usecase.DeclinePresentation
import ch.admin.foitt.openid4vc.util.assertErrorType
import ch.admin.foitt.openid4vc.util.assertOk
import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Ok
import io.mockk.MockKAnnotations
import io.mockk.coEvery
import io.mockk.impl.annotations.MockK
import io.mockk.unmockkAll
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

class DeclinePresentationImplTest {

    @MockK
    private lateinit var mockPresentationRequestRepository: PresentationRequestRepository

    @MockK
    private lateinit var mockAuthorizationResponseResponse: AuthorizationResponseResponse

    private lateinit var useCase: DeclinePresentation

    @BeforeEach
    fun setUp() {
        MockKAnnotations.init(this)

        coEvery {
            mockPresentationRequestRepository.submitPresentationError(URL, authorizationResponseErrorBody)
        } returns Ok(mockAuthorizationResponseResponse)

        useCase = DeclinePresentationImpl(
            presentationRequestRepository = mockPresentationRequestRepository,
        )
    }

    @AfterEach
    fun tearDown() {
        unmockkAll()
    }

    @Test
    fun `Successfully submitting a presentation error returns a success`() = runTest {
        val result = useCase(URL, errorType, STATE).assertOk()

        assertEquals(mockAuthorizationResponseResponse, result)
    }

    @Test
    fun `Missing uri returns an error`() = runTest {
        useCase(null, errorType, STATE).assertErrorType(PresentationRequestError.ValidationError::class)
    }

    @Test
    fun `Error during submission returns the error`() = runTest {
        coEvery {
            mockPresentationRequestRepository.submitPresentationError(URL, authorizationResponseErrorBody)
        } returns Err(PresentationRequestError.createNetworkError(Exception("network error")))

        useCase(URL, errorType, STATE).assertErrorType(PresentationRequestError.NetworkError::class)
    }

    private companion object {
        const val URL = "url"
        val errorType = AuthorizationResponseErrorBody.ErrorType.ACCESS_DENIED
        const val STATE = "state"
        val authorizationResponseErrorBody = AuthorizationResponseErrorBody(error = errorType, state = STATE)
    }
}
