package ch.admin.foitt.wallet.platform.contentHash

import ch.admin.foitt.wallet.platform.contentHash.domain.usecase.implementation.ComputeContentHashImpl
import ch.admin.foitt.wallet.util.assertErr
import ch.admin.foitt.wallet.util.assertOk
import io.mockk.MockKAnnotations
import io.mockk.unmockkAll
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.Arguments
import org.junit.jupiter.params.provider.MethodSource
import java.util.stream.Stream

class ComputeContentHashImplTest {

    private lateinit var useCase: ComputeContentHashImpl

    @BeforeEach
    fun setUp() {
        MockKAnnotations.init(this)

        useCase = ComputeContentHashImpl()
    }

    @AfterEach
    fun tearDown() {
        unmockkAll()
    }

    @Test
    fun `hashing a plain string as plain string content should return a valid SHA-256 hash`() = runTest {
        val result = useCase("test content", isJsonContent = false)

        val hash = result.assertOk()
        assertTrue(hash.value.isNotEmpty())
        assertEquals(32, hash.value.size) // SHA-256 digest is 32 bytes
    }

    @Suppress("UnusedParameter")
    @ParameterizedTest(name = "{0}")
    @MethodSource("equivalentJsonGroups")
    fun `hashing JSON with nested arrays and objects having different key orders should return the same content hash`(
        description: String,
        jsonVariants: List<String>
    ) = runTest {
        val firstHash = useCase(jsonVariants.first(), isJsonContent = true).assertOk()
        assertEquals(32, firstHash.value.size)

        for (json in jsonVariants.drop(1)) {
            val hash = useCase(json, isJsonContent = true).assertOk()
            assertTrue(firstHash.value.contentEquals(hash.value))
        }
    }

    @Test
    fun `hashing invalid JSON as json content should return error`() = runTest {
        val invalidJson = "{not valid json}"
        val result = useCase(invalidJson, isJsonContent = true)

        result.assertErr()
    }

    @Test
    fun `hashing an empty JSON object as json content should return OK`() = runTest {
        val invalidJson = "{}"
        val result = useCase(invalidJson, isJsonContent = true)

        result.assertOk()
    }

    @Test
    fun `hashing empty string as plain string should return a valid hash`() = runTest {
        val result = useCase("", isJsonContent = false)

        result.assertOk()
    }

    @Test
    fun `hashing empty string as a json should return error`() = runTest {
        val result = useCase("", isJsonContent = true)

        result.assertErr()
    }

    private companion object {
        @JvmStatic
        fun equivalentJsonGroups(): Stream<Arguments> = Stream.of(
            Arguments.of(
                "Simple object with reordered keys and spacing",
                listOf(
                    "{\"b\":2,\"a\":1}",
                    "{\"a\":1,\"b\":2}",
                    "{\n  \"a\": 1,\n  \"b\": 2\n}"
                )
            ),
            Arguments.of(
                "Object with null values, empty object and empty array corner cases",
                listOf(
                    "{\"c\":[],\"a\":null,\"b\":{}}",
                    "{\"a\":null,\"b\":{},\"c\":[]}",
                    "{\n  \"b\": {},\n  \"c\": [],\n  \"a\": null\n}"
                )
            ),
            Arguments.of(
                "Complex nested objects and arrays with reordered keys",
                listOf(
                    """
                    {
                      "b": 2,
                      "a": 1,
                      "nested": {
                        "d": 4,
                        "c": 3,
                        "array": [
                          {"f": 6, "e": 5},
                          [3, 1, 2]
                        ]
                      },
                      "topArray": [9, {"z": 26, "y": 25}, 7]
                    }
                    """.trimIndent(),
                    """
                    {
                      "topArray": [
                        9,
                        {
                          "y": 25,
                          "z": 26
                        },
                        7
                      ],
                      "nested": {
                        "array": [
                          {
                            "e": 5,
                            "f": 6
                          },
                          [
                            3,
                            1,
                            2
                          ]
                        ],
                        "c": 3,
                        "d": 4
                      },
                      "a": 1,
                      "b": 2
                    }
                    """.trimIndent(),
                    "{\"topArray\":[9,{\"y\":25,\"z\":26},7],\"nested\":{\"array\":[{\"e\":5,\"f\":6},[3,1,2]],\"c\":3,\"d\":4},\"a\":1,\"b\":2}"
                )
            )
        )
    }
}
