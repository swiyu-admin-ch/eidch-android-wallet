package ch.admin.foitt.openid4vc.domain.usecase.implementation

import ch.admin.foitt.openid4vc.domain.model.credentialoffer.ParseCredentialIssuerMetadataError
import ch.admin.foitt.openid4vc.domain.model.credentialoffer.metadata.Logo
import ch.admin.foitt.openid4vc.domain.model.credentialoffer.metadata.OidCredentialDisplay
import ch.admin.foitt.openid4vc.domain.model.credentialoffer.metadata.OidIssuerDisplay
import ch.admin.foitt.openid4vc.domain.usecase.ParseCredentialIssuerMetadata
import ch.admin.foitt.openid4vc.util.SafeJsonTestInstance
import ch.admin.foitt.openid4vc.util.assertErrorType
import ch.admin.foitt.openid4vc.util.assertOk
import ch.admin.foitt.openid4vc.utils.compress
import io.mockk.unmockkAll
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

class ParseCredentialIssuerMetadataImplTest {

    private val testSafeJson = SafeJsonTestInstance.safeJson

    private lateinit var useCase: ParseCredentialIssuerMetadata

    @BeforeEach
    fun setUp() {
        useCase = ParseCredentialIssuerMetadataImpl(
            safeJson = testSafeJson,
        )
    }

    @AfterEach
    fun tearDown() {
        unmockkAll()
    }

    @Test
    fun `Parsing valid raw OID metadata with selectedConfigurationId returns decoded IssuerMetadataDisplay`() = runTest {
        val compressed = validMetadataJson.toByteArray().compress()

        val result = useCase(rawData = compressed, selectedConfigurationId = "cfg").assertOk()

        val expectedIssuerDisplay = OidIssuerDisplay(
            name = "Example Issuer",
            locale = "de-CH",
            logo = Logo(uri = "https://example.com/issuer-logo.png", altText = "Issuer Logo"),
        )

        val expectedCredentialDisplay = OidCredentialDisplay(
            name = "Example Credential",
            locale = "de-CH",
            logo = Logo(uri = "https://example.com/credential-logo.png", altText = "Credential Logo"),
            description = "A sample credential description",
            backgroundColor = "#FFFFFF",
            textColor = "#000000",
        )

        assertNotNull(result.identityTrustStatement)
        assertEquals(listOf(expectedIssuerDisplay), result.issuerDisplays)
        assertEquals(listOf(expectedCredentialDisplay), result.credentialDisplays)
    }

    @Test
    fun `Parsing metadata with null selectedConfigurationId returns IssuerMetadataDisplay without credentialDisplays`() = runTest {
        val compressed = validMetadataJson.toByteArray().compress()

        val result = useCase(rawData = compressed, selectedConfigurationId = null).assertOk()

        assertNotNull(result.identityTrustStatement)
        assertNotNull(result.issuerDisplays)
        assertEquals(1, result.issuerDisplays?.size)
        assertNull(result.credentialDisplays)
    }

    @Test
    fun `Parsing metadata with non-existing selectedConfigurationId returns null credentialDisplays`() = runTest {
        val compressed = validMetadataJson.toByteArray().compress()

        val result = useCase(rawData = compressed, selectedConfigurationId = "non_existent_config").assertOk()

        assertNotNull(result.identityTrustStatement)
        assertNotNull(result.issuerDisplays)
        assertNull(result.credentialDisplays)
    }

    @Test
    fun `Parsing metadata without credential_configurations_supported returns null credentialDisplays`() = runTest {
        val jsonWithoutConfigs = """
            {
                "credential_issuer": "https://example.com"
            }
        """.trimIndent()
        val compressed = jsonWithoutConfigs.toByteArray().compress()

        val result = useCase(rawData = compressed, selectedConfigurationId = "cfg").assertOk()

        assertNull(result.credentialDisplays)
        assertNull(result.issuerDisplays)
        assertNull(result.identityTrustStatement)
    }

    @Test
    fun `Parsing metadata with null credential_metadata returns null credentialDisplays`() = runTest {
        val jsonWithNullMetadata = """
            {
                "credential_configurations_supported": {
                    "cfg": {
                        "credential_metadata": null
                    }
                }
            }
        """.trimIndent()
        val compressed = jsonWithNullMetadata.toByteArray().compress()

        val result = useCase(rawData = compressed, selectedConfigurationId = "cfg").assertOk()

        assertNull(result.credentialDisplays)
    }

    @Test
    fun `Parsing metadata with null display in credential_metadata returns null credentialDisplays`() = runTest {
        val jsonWithNullDisplay = """
            {
                "credential_configurations_supported": {
                    "cfg": {
                        "credential_metadata": {
                            "display": null
                        }
                    }
                }
            }
        """.trimIndent()
        val compressed = jsonWithNullDisplay.toByteArray().compress()

        val result = useCase(rawData = compressed, selectedConfigurationId = "cfg").assertOk()

        assertNull(result.credentialDisplays)
    }

    @Test
    fun `Parsing metadata where credential_metadata is not a JSON object returns null credentialDisplays`() = runTest {
        val jsonWithFaultyMetadata = """
            {
                "credential_configurations_supported": {
                    "cfg": {
                        "credential_metadata": "faulty string entry"
                    }
                }
            }
        """.trimIndent()
        val compressed = jsonWithFaultyMetadata.toByteArray().compress()

        val result = useCase(rawData = compressed, selectedConfigurationId = "cfg").assertOk()

        assertNull(result.credentialDisplays)
    }

    @Test
    fun `Parsing metadata where display in credential_metadata is not a JSON array returns null credentialDisplays`() = runTest {
        val jsonWithNonArrayDisplay = """
            {
                "credential_configurations_supported": {
                    "cfg": {
                        "credential_metadata": {
                            "display": "not an array"
                        }
                    }
                }
            }
        """.trimIndent()
        val compressed = jsonWithNonArrayDisplay.toByteArray().compress()

        val result = useCase(rawData = compressed, selectedConfigurationId = "cfg").assertOk()

        assertNull(result.credentialDisplays)
    }

    @Test
    fun `Parsing metadata where other configurations in credential_configurations_supported are faulty parses selected configuration correctly`() = runTest {
        val jsonWithFaultyOtherConfigs = """
            {
                "credential_configurations_supported": {
                    "broken_primitive": "broken",
                    "broken_null": null,
                    "broken_metadata": {
                        "credential_metadata": 12345
                    },
                    "cfg": {
                        "credential_metadata": {
                            "display": [
                                {
                                    "name": "Valid Credential",
                                    "locale": "en"
                                }
                            ]
                        }
                    }
                }
            }
        """.trimIndent()
        val compressed = jsonWithFaultyOtherConfigs.toByteArray().compress()

        val result = useCase(rawData = compressed, selectedConfigurationId = "cfg").assertOk()

        assertEquals(1, result.credentialDisplays?.size)
        assertEquals("Valid Credential", result.credentialDisplays?.first()?.name)
    }

    @Test
    fun `Parsing metadata where all display entries in credential_metadata are faulty returns empty credentialDisplays`() = runTest {
        val jsonWithAllFaultyDisplayEntries = """
            {
                "credential_configurations_supported": {
                    "cfg": {
                        "credential_metadata": {
                            "display": [
                                "invalid string entry",
                                12345,
                                {
                                    "locale": 123
                                }
                            ]
                        }
                    }
                }
            }
        """.trimIndent()
        val compressed = jsonWithAllFaultyDisplayEntries.toByteArray().compress()

        val result = useCase(rawData = compressed, selectedConfigurationId = "cfg").assertOk()

        assertNotNull(result.credentialDisplays)
        assertTrue(result.credentialDisplays?.isEmpty() == true)
    }

    @Test
    fun `Parsing metadata with empty display array in credential_metadata returns empty credentialDisplays`() = runTest {
        val jsonWithEmptyDisplay = """
            {
                "credential_configurations_supported": {
                    "cfg": {
                        "credential_metadata": {
                            "display": []
                        }
                    }
                }
            }
        """.trimIndent()
        val compressed = jsonWithEmptyDisplay.toByteArray().compress()

        val result = useCase(rawData = compressed, selectedConfigurationId = "cfg").assertOk()

        assertNotNull(result.credentialDisplays)
        assertTrue(result.credentialDisplays?.isEmpty() == true)
    }

    @Test
    fun `Parsing metadata with null display in root returns null issuerDisplays`() = runTest {
        val jsonWithNullRootDisplay = """
            {
                "display": null
            }
        """.trimIndent()
        val compressed = jsonWithNullRootDisplay.toByteArray().compress()

        val result = useCase(rawData = compressed, selectedConfigurationId = null).assertOk()

        assertNull(result.issuerDisplays)
    }

    @Test
    fun `Parsing metadata with missing or null identity trust statement returns null identityTrustStatement`() = runTest {
        val jsonWithNullTrustStatement = """
            {
                "credential_issuer_identity_trust_statement": null
            }
        """.trimIndent()
        val compressed = jsonWithNullTrustStatement.toByteArray().compress()

        val result = useCase(rawData = compressed, selectedConfigurationId = null).assertOk()

        assertNull(result.identityTrustStatement)
    }

    @Test
    fun `Parsing metadata with invalid JWT in identity trust statement returns null identityTrustStatement`() = runTest {
        val jsonWithInvalidJwt = """
            {
                "credential_issuer_identity_trust_statement": "not-a-valid-jwt"
            }
        """.trimIndent()
        val compressed = jsonWithInvalidJwt.toByteArray().compress()

        val result = useCase(rawData = compressed, selectedConfigurationId = null).assertOk()

        assertNull(result.identityTrustStatement)
    }

    @Test
    fun `Corrupt display elements in issuer and credential displays are skipped gracefully`() = runTest {
        val jsonWithCorruptDisplays = """
            {
                "display": [
                    {
                        "name": "Valid Issuer",
                        "locale": "en"
                    },
                    "not an object",
                    {
                        "name": null
                    }
                ],
                "credential_configurations_supported": {
                    "cfg": {
                        "credential_metadata": {
                            "display": [
                                "invalid string entry",
                                {
                                    "name": "Valid Credential",
                                    "locale": "en"
                                }
                            ]
                        }
                    }
                }
            }
        """.trimIndent()
        val compressed = jsonWithCorruptDisplays.toByteArray().compress()

        val result = useCase(rawData = compressed, selectedConfigurationId = "cfg").assertOk()

        assertEquals(2, result.issuerDisplays?.size)
        assertEquals("Valid Issuer", result.issuerDisplays?.get(0)?.name)
        assertEquals(null, result.issuerDisplays?.get(1)?.name)

        assertEquals(1, result.credentialDisplays?.size)
        assertEquals("Valid Credential", result.credentialDisplays?.first()?.name)
    }

    @Test
    fun `Missing raw OID metadata returns error`() = runTest {
        useCase(rawData = null, selectedConfigurationId = null)
            .assertErrorType(ParseCredentialIssuerMetadataError::class)
    }

    @Test
    fun `Uncompressed raw OID metadata returns error`() = runTest {
        val uncompressed = validMetadataJson.toByteArray()
        useCase(rawData = uncompressed, selectedConfigurationId = null)
            .assertErrorType(ParseCredentialIssuerMetadataError::class)
    }

    @Test
    fun `Invalid JSON in raw OID metadata returns error`() = runTest {
        val invalidJsonCompressed = "invalid json".toByteArray().compress()
        useCase(rawData = invalidJsonCompressed, selectedConfigurationId = null)
            .assertErrorType(ParseCredentialIssuerMetadataError::class)
    }

    @Test
    fun `Non-object JSON array in raw OID metadata returns error`() = runTest {
        val jsonArrayCompressed = "[]".toByteArray().compress()
        useCase(rawData = jsonArrayCompressed, selectedConfigurationId = null)
            .assertErrorType(ParseCredentialIssuerMetadataError::class)
    }

    private companion object {
        val validMetadataJson = """
            {
                "credential_issuer": "https://example.com",
                "credential_endpoint": "https://example.com/credential",
                "nonce_endpoint": "https://example.com/nonce",
                "credential_issuer_identity_trust_statement": "eyJ0eXAiOiJzd2l5dS1pZGVudGl0eS10cnVzdC1zdGF0ZW1lbnQrand0IiwiYWxnIjoiRVMyNTYiLCJraWQiOiJkaWQ6ZXhhbXBsZTp0cnVzdC1pc3N1ZXIja2V5LTEiLCJwcm9maWxlX3ZlcnNpb24iOiJzd2lzcy1wcm9maWxlLXRydXN0OjEuMC4wIn0.eyJzdWIiOiJkaWQ6ZXhhbXBsZTphY3RvciIsImp0aSI6IjA3ZjI4OWQ1LThiMWYtNDYwNC1iZjcyLTUzYmRjYjcxZWUwNSIsImlhdCI6MTY5MDM2MDk2OCwiZXhwIjoxNzUzNDMyOTY4LCJzdGF0dXMiOnsic3RhdHVzX2xpc3QiOnsiaWR4IjowLCJ1cmkiOiJodHRwczovL2V4YW1wbGUuY29tL3N0YXR1c2xpc3RzLzEifX0sImVudGl0eV9uYW1lIjoiZW50aXR5TmFtZSIsImVudGl0eV9uYW1lI2RlLUNIIjoiZW50aXR5TmFtZSBkZS1DSCIsImVudGl0eV9uYW1lI2VuLVVTIjoiZW50aXR5TmFtZSBlbi1VUyIsImlzX3N0YXRlX2FjdG9yIjpmYWxzZSwicmVnaXN0cnlfaWRzIjpbeyJ0eXBlIjoidHlwZSIsInZhbHVlIjoidmFsdWUifV19.RtmKqjvL6ZZwT5HiAnkzPQftcQR-IVS0pId0VVSYFMJRxb7jEGP3Fn55e8YSMBg0IwAiKWFNHE-aQMSSNfZJTg",
                "display": [
                    {
                        "name": "Example Issuer",
                        "locale": "de-CH",
                        "logo": {
                            "uri": "https://example.com/issuer-logo.png",
                            "alt_text": "Issuer Logo"
                        }
                    }
                ],
                "credential_configurations_supported": {
                    "cfg": {
                        "format": "vc+sd-jwt",
                        "vct": "vct",
                        "credential_signing_alg_values_supported": ["ES256"],
                        "credential_metadata": {
                            "display": [
                                {
                                    "name": "Example Credential",
                                    "locale": "de-CH",
                                    "logo": {
                                        "uri": "https://example.com/credential-logo.png",
                                        "alt_text": "Credential Logo"
                                    },
                                    "description": "A sample credential description",
                                    "background_color": "#FFFFFF",
                                    "text_color": "#000000"
                                }
                            ]
                        }
                    }
                }
            }
        """.trimIndent()
    }
}
