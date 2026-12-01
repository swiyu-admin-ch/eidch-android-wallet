package ch.admin.foitt.openid4vc.domain.usecase.implementation

import ch.admin.foitt.openid4vc.domain.model.credentialoffer.ParseCredentialIssuerMetadataError
import ch.admin.foitt.openid4vc.domain.model.credentialoffer.metadata.AnyCredentialConfiguration.Companion.CREDENTIAL_METADATA
import ch.admin.foitt.openid4vc.domain.model.credentialoffer.metadata.CredentialMetadata.Companion.CREDENTIAL_DISPLAY
import ch.admin.foitt.openid4vc.domain.model.credentialoffer.metadata.IssuerCredentialInfo.Companion.CREDENTIAL_CONFIGURATIONS_SUPPORTED
import ch.admin.foitt.openid4vc.domain.model.credentialoffer.metadata.IssuerCredentialInfo.Companion.CREDENTIAL_ISSUER_IDENTITY_TRUST_STATEMENT
import ch.admin.foitt.openid4vc.domain.model.credentialoffer.metadata.IssuerCredentialInfo.Companion.ISSUER_DISPLAY
import ch.admin.foitt.openid4vc.domain.model.credentialoffer.metadata.IssuerMetadataDisplay
import ch.admin.foitt.openid4vc.domain.model.credentialoffer.metadata.OidCredentialDisplay
import ch.admin.foitt.openid4vc.domain.model.credentialoffer.metadata.OidIssuerDisplay
import ch.admin.foitt.openid4vc.domain.model.credentialoffer.toParseCredentialIssuerMetadataError
import ch.admin.foitt.openid4vc.domain.model.jwt.Jwt
import ch.admin.foitt.openid4vc.domain.usecase.ParseCredentialIssuerMetadata
import ch.admin.foitt.openid4vc.utils.JsonParsingError
import ch.admin.foitt.openid4vc.utils.SafeJson
import ch.admin.foitt.openid4vc.utils.decompress
import com.github.michaelbull.result.Result
import com.github.michaelbull.result.coroutines.coroutineBinding
import com.github.michaelbull.result.coroutines.runSuspendCatching
import com.github.michaelbull.result.get
import com.github.michaelbull.result.mapError
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import javax.inject.Inject

internal class ParseCredentialIssuerMetadataImpl @Inject constructor(
    private val safeJson: SafeJson,
) : ParseCredentialIssuerMetadata {
    override suspend fun invoke(
        rawData: ByteArray?,
        selectedConfigurationId: String?,
    ): Result<IssuerMetadataDisplay, ParseCredentialIssuerMetadataError> = coroutineBinding {
        val rawIssuerCredentialInfo = runSuspendCatching {
            requireNotNull(rawData?.decompress()?.decodeToString())
        }.mapError(Throwable::toParseCredentialIssuerMetadataError).bind()

        val rootJson = safeJson.safeDecodeStringTo<JsonObject>(rawIssuerCredentialInfo)
            .mapError(JsonParsingError::toParseCredentialIssuerMetadataError).bind()

        val idTS = (rootJson[CREDENTIAL_ISSUER_IDENTITY_TRUST_STATEMENT] as? JsonPrimitive)?.contentOrNull?.let { rawJwt ->
            runSuspendCatching { Jwt(rawJwt) }.get()
        }

        val issuerDisplays: List<OidIssuerDisplay>? = (rootJson[ISSUER_DISPLAY] as? JsonArray)
            ?.mapNotNull { element ->
                safeJson.safeDecodeFromJsonElement<OidIssuerDisplay>(element).get()
            }

        val credentialConfigurationJson: JsonObject? = selectedConfigurationId?.let { configId ->
            (rootJson[CREDENTIAL_CONFIGURATIONS_SUPPORTED] as? JsonObject)?.get(configId) as? JsonObject
        }

        val credentialMetadataJson = credentialConfigurationJson?.get(CREDENTIAL_METADATA) as? JsonObject
        val credentialDisplays: List<OidCredentialDisplay>? = (credentialMetadataJson?.get(CREDENTIAL_DISPLAY) as? JsonArray)
            ?.mapNotNull { element ->
                safeJson.safeDecodeFromJsonElement<OidCredentialDisplay>(element).get()
            }

        IssuerMetadataDisplay(
            issuerDisplays = issuerDisplays,
            credentialDisplays = credentialDisplays,
            identityTrustStatement = idTS,
        )
    }
}
