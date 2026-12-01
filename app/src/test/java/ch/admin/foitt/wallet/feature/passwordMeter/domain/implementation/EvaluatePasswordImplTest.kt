package ch.admin.foitt.wallet.feature.passwordMeter.domain.implementation

import ch.admin.foitt.swiyu.shared.passwordstrengthestimator.PasswordEvaluator
import ch.admin.foitt.swiyu.shared.passwordstrengthestimator.model.PasswordStrength
import ch.admin.foitt.wallet.feature.passwordMeter.domain.EvaluatePassword
import ch.admin.foitt.wallet.platform.passphraseInput.domain.model.PassphraseConstraints
import io.mockk.MockKAnnotations
import io.mockk.every
import io.mockk.impl.annotations.MockK
import io.mockk.mockk
import io.mockk.unmockkAll
import io.mockk.verify
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

class EvaluatePasswordImplTest {

    @MockK
    private lateinit var mockPasswordEvaluator: PasswordEvaluator

    private val passphraseConstraints = PassphraseConstraints(minLength = MIN_LENGTH)

    private val testDispatcher = StandardTestDispatcher()

    private lateinit var useCase: EvaluatePassword

    private val passwordStrength: PasswordStrength = mockk()

    @BeforeEach
    fun setUp() {
        MockKAnnotations.init(this)

        useCase = EvaluatePasswordImpl(
            passwordEvaluator = mockPasswordEvaluator,
            passphraseConstraints = passphraseConstraints,
            dispatcher = testDispatcher,
        )

        every { mockPasswordEvaluator.evaluate(any()) } returns passwordStrength
    }

    @AfterEach
    fun tearDown() {
        unmockkAll()
    }

    @Test
    fun `Evaluating an empty password returns null without evaluating`() = runTest(testDispatcher) {
        val result = useCase("")

        assertNull(result)
        verify(exactly = 0) { mockPasswordEvaluator.evaluate(any()) }
    }

    @Test
    fun `Evaluating a password shorter than the min length returns null without evaluating`() = runTest(testDispatcher) {
        val result = useCase("a".repeat(MIN_LENGTH - 1))

        assertNull(result)
        verify(exactly = 0) { mockPasswordEvaluator.evaluate(any()) }
    }

    @Test
    fun `Evaluating a password with exactly the min length returns the evaluated strength`() = runTest(testDispatcher) {
        val password = "a".repeat(MIN_LENGTH)

        val result = useCase(password)

        assertEquals(passwordStrength, result)
        verify(exactly = 1) { mockPasswordEvaluator.evaluate(password) }
    }

    @Test
    fun `Evaluating a password longer than the min length returns the evaluated strength`() = runTest(testDispatcher) {
        val password = "a".repeat(MIN_LENGTH + 10)

        val result = useCase(password)

        assertEquals(passwordStrength, result)
        verify(exactly = 1) { mockPasswordEvaluator.evaluate(password) }
    }

    private companion object {
        const val MIN_LENGTH = 6
    }
}
