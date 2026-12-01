package ch.admin.foitt.wallet.platform.invitation

import android.webkit.URLUtil
import ch.admin.foitt.openid4vc.domain.model.credentialoffer.CredentialOffer
import ch.admin.foitt.openid4vc.domain.model.credentialoffer.Grant
import ch.admin.foitt.openid4vc.domain.model.credentialoffer.PreAuthorizedContent
import ch.admin.foitt.openid4vc.domain.model.credentialoffer.TxCode
import ch.admin.foitt.openid4vc.domain.model.credentialoffer.TxCodeInputMode
import ch.admin.foitt.wallet.platform.credential.domain.usecase.implementation.mock.MockFetchCredential.CREDENTIAL_ISSUER
import ch.admin.foitt.wallet.platform.invitation.domain.model.InvitationError
import ch.admin.foitt.wallet.platform.invitation.domain.usecase.GetCredentialOfferFromUri
import ch.admin.foitt.wallet.platform.invitation.domain.usecase.implementation.GetCredentialOfferFromUriImpl
import ch.admin.foitt.wallet.util.SafeJsonTestInstance.safeJson
import ch.admin.foitt.wallet.util.assertErrorType
import com.github.michaelbull.result.Ok
import com.github.michaelbull.result.get
import com.github.michaelbull.result.getError
import io.mockk.every
import io.mockk.mockkStatic
import io.mockk.unmockkAll
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource
import java.net.URI
import java.net.URLEncoder

class GetCredentialOfferFlowDataFromUriTest {
    lateinit var getCredentialOfferUseCase: GetCredentialOfferFromUri

    @BeforeEach
    fun setup() {
        mockkStatic(URLUtil::class)
        every { URLUtil.isHttpsUrl(any()) } returns true
        getCredentialOfferUseCase = GetCredentialOfferFromUriImpl(safeJson)
    }

    @AfterEach
    fun tearDown() {
        unmockkAll()
    }

    @Test
    fun `valid VC invitation should return a CredentialOffer`() {
        val input = VALID_URI
        val expected = Ok(
            CredentialOffer(
                credentialIssuer = CREDENTIAL_ISSUER,
                credentialConfigurationIds = listOf("testcred"),
                grants = Grant(
                    preAuthorizedCode = PreAuthorizedContent(preAuthorizedCode = "test"),
                    authorizedCode = null
                )
            )
        )
        assertEquals(expected, getCredentialOfferUseCase(uri = input))
    }

    @Test
    fun `invalid VC invitation should return an error`() {
        assertTrue(
            getCredentialOfferUseCase(uri = URI("")).getError() is InvitationError.CredentialOfferDeserializationFailed,
            "empty input should return an error"
        )

        // Known schema, no valid query
        assertTrue(
            getCredentialOfferUseCase(
                uri = URI("openid-credential-offer://foo")
            ).getError() is InvitationError.CredentialOfferDeserializationFailed,
            "input without a query should return an error"
        )

        // Known schema, no valid query
        assertTrue(
            getCredentialOfferUseCase(
                uri = URI("openid-credential-offer://?foo")
            ).getError() is InvitationError.CredentialOfferDeserializationFailed,
            "input without a valid query should return an error"
        )

        // Known schema, no valid query
        assertTrue(
            getCredentialOfferUseCase(
                uri = URI("openid-credential-offer://?foo=")
            ).getError() is InvitationError.CredentialOfferDeserializationFailed,
            "input without a valid query should return an error"
        )

        // Known schema, valid query but no credential offer
        assertTrue(
            getCredentialOfferUseCase(
                uri = URI("openid-credential-offer://?foo=bar")
            ).getError() is InvitationError.CredentialOfferDeserializationFailed,
            "input without a valid query should return an error"
        )

        // Known schema, valid query and credential offer but unsupported grant type
        assertTrue(
            getCredentialOfferUseCase(
                uri = URI(
                    "openid-credential-offer://?credential_offer=%7B%22credential_issuer%22%3A%22https%3A%2F%2Fissuer.example.com%22%2C%22credential_configuration_ids%22%3A%5B%22testcred%22%5D%2C%22grants%22%3A%7B%7D%7D"
                )
            ).getError() is InvitationError.UnsupportedGrantType,
            "input with unsupported grant type should return an error"
        )
    }

    @Test
    fun `Getting credential offer maps json parsing errors`() = runTest {
        val result = getCredentialOfferUseCase(INVALID_JSON_URI)
        result.assertErrorType(InvitationError.CredentialOfferDeserializationFailed::class)
    }

    @Test
    fun `credential offer without tx_code has no tx code`() {
        val txCode = getTxCode(preAuthorizedGrant = """{"pre-authorized_code":"test"}""")

        assertNull(txCode)
    }

    @Test
    fun `credential offer with empty tx_code requires a tx code with defaults`() {
        val txCode = getTxCode(preAuthorizedGrant = """{"pre-authorized_code":"test","tx_code":{}}""")

        assertEquals(TxCode(), txCode)
        assertEquals(TxCodeInputMode.NUMERIC, txCode?.inputMode)
        assertNull(txCode?.requiredLength)
        assertNull(txCode?.description)
    }

    @Test
    fun `credential offer with full tx_code is parsed`() {
        val txCode = getTxCode(
            preAuthorizedGrant = """{"pre-authorized_code":"test","tx_code":{"length":6,"input_mode":"text","description":"$TX_CODE_DESCRIPTION"}}"""
        )

        assertEquals(
            TxCode(length = 6, inputMode = TxCodeInputMode.TEXT, description = TX_CODE_DESCRIPTION),
            txCode,
        )
        assertEquals(6, txCode?.requiredLength)
    }

    @Test
    fun `credential offer with numeric tx_code input mode is parsed`() {
        val txCode = getTxCode(
            preAuthorizedGrant = """{"pre-authorized_code":"test","tx_code":{"input_mode":"numeric"}}"""
        )

        assertEquals(TxCodeInputMode.NUMERIC, txCode?.inputMode)
    }

    @Test
    fun `credential offer with unknown tx_code input mode falls back to numeric`() {
        val txCode = getTxCode(
            preAuthorizedGrant = """{"pre-authorized_code":"test","tx_code":{"input_mode":"alphanumeric"}}"""
        )

        assertEquals(TxCodeInputMode.NUMERIC, txCode?.inputMode)
    }

    @ParameterizedTest(name = "length {0}")
    @ValueSource(ints = [0, -1])
    fun `credential offer with non-positive tx_code length has no required length`(length: Int) {
        val txCode = getTxCode(
            preAuthorizedGrant = """{"pre-authorized_code":"test","tx_code":{"length":$length}}"""
        )

        assertEquals(length, txCode?.length)
        assertNull(txCode?.requiredLength)
    }

    private fun getTxCode(preAuthorizedGrant: String): TxCode? {
        val offerJson = """{"credential_issuer":"https://issuer.example.com","credential_configuration_ids":["testcred"],""" +
            """"grants":{"urn:ietf:params:oauth:grant-type:pre-authorized_code":$preAuthorizedGrant}}"""
        val uri = URI("openid-credential-offer://?credential_offer=${URLEncoder.encode(offerJson, "utf-8")}")
        val credentialOffer = getCredentialOfferUseCase(uri = uri).get()
        return credentialOffer?.grants?.preAuthorizedCode?.txCode
    }

    companion object {
        private const val TX_CODE_DESCRIPTION = "Please provide the one-time code that was sent via e-mail"
        private val VALID_URI = URI(
            "openid-credential-offer://?credential_offer=%7B%22credential_issuer%22%3A%22https%3A%2F%2Fissuer.example.com%22%2C%22credential_configuration_ids%22%3A%5B%22testcred%22%5D%2C%22grants%22%3A%7B%22urn%3Aietf%3Aparams%3Aoauth%3Agrant-type%3Apre-authorized_code%22%3A%7B%22pre-authorized_code%22%3A%22test%22%7D%7D%7D"
        )

        private val INVALID_JSON_URI = URI(
            "openid-credential-offer://?credential_offer=invalidJson"
        )
    }
}
