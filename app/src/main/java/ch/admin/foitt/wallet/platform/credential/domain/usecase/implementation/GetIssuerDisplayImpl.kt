package ch.admin.foitt.wallet.platform.credential.domain.usecase.implementation

import ch.admin.foitt.openid4vc.domain.model.credentialoffer.ParseCredentialIssuerMetadataError
import ch.admin.foitt.openid4vc.domain.model.credentialoffer.metadata.OidIssuerDisplay
import ch.admin.foitt.openid4vc.domain.model.jwt.Jwt
import ch.admin.foitt.openid4vc.domain.usecase.ParseCredentialIssuerMetadata
import ch.admin.foitt.wallet.platform.credential.domain.model.AnyIssuerDisplay
import ch.admin.foitt.wallet.platform.credential.domain.model.GetIssuerDisplayError
import ch.admin.foitt.wallet.platform.credential.domain.model.toGetIssuerDisplayError
import ch.admin.foitt.wallet.platform.credential.domain.usecase.GetIssuerDisplay
import ch.admin.foitt.wallet.platform.credential.domain.util.addFallbackLanguage
import ch.admin.foitt.wallet.platform.database.domain.model.DisplayLanguage
import ch.admin.foitt.wallet.platform.locale.domain.usecase.GetLocalizedCredentialInformationDisplay
import ch.admin.foitt.wallet.platform.ssi.domain.model.RawCredentialDataRepositoryError
import ch.admin.foitt.wallet.platform.ssi.domain.repository.RawCredentialDataRepository
import ch.admin.foitt.wallet.platform.trustRegistry.domain.model.IdentityV2TrustStatement.Companion.CLAIM_NAME_ENTITY_NAME
import ch.admin.foitt.wallet.platform.utils.domain.usecase.GetImageDataFromUri
import com.github.michaelbull.result.Result
import com.github.michaelbull.result.andThen
import com.github.michaelbull.result.coroutines.coroutineBinding
import com.github.michaelbull.result.get
import com.github.michaelbull.result.getError
import com.github.michaelbull.result.mapError
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import javax.inject.Inject

internal class GetIssuerDisplayImpl @Inject constructor(
    private val rawCredentialDataRepository: RawCredentialDataRepository,
    private val getLocalizedCredentialInformationDisplay: GetLocalizedCredentialInformationDisplay,
    private val getImageDataFromUri: GetImageDataFromUri,
    private val parseCredentialIssuerMetadata: ParseCredentialIssuerMetadata,
) : GetIssuerDisplay {
    override fun invoke(
        credentialId: Long
    ): Flow<Result<List<AnyIssuerDisplay>, GetIssuerDisplayError>> {
        return rawCredentialDataRepository.getByCredentialIdFlow(credentialId).map { result ->
            result
                .mapError(RawCredentialDataRepositoryError::toGetIssuerDisplayError)
                .andThen { rawCredentialData ->
                    coroutineBinding {
                        val issuerInfo = parseCredentialIssuerMetadata(
                            rawData = rawCredentialData.rawOIDMetadata,
                            selectedConfigurationId = null,
                        ).mapError(ParseCredentialIssuerMetadataError::toGetIssuerDisplayError).bind()
                        generateIssuerDisplays(
                            identityTrustStatement = issuerInfo.identityTrustStatement,
                            issuerDisplays = issuerInfo.issuerDisplays,
                        )
                    }
                }
        }.distinctUntilChanged(
            areEquivalent = { oldResult, newResult ->
                oldResult.get() == newResult.get() &&
                    oldResult.getError() == newResult.getError()
            },
        )
    }

    private suspend fun generateIssuerDisplays(
        identityTrustStatement: Jwt?,
        issuerDisplays: List<OidIssuerDisplay>?,
    ): List<AnyIssuerDisplay> {
        val trustedNames = identityTrustStatement?.trustedEntityNames()

        return if (!trustedNames.isNullOrEmpty()) {
            createTrustedIssuerDisplays(trustedNames, issuerDisplays)
        } else {
            createMetadataIssuerDisplays(issuerDisplays)
        }.addFallbackLanguage {
            AnyIssuerDisplay(name = null, locale = DisplayLanguage.FALLBACK)
        }
    }

    private fun Jwt.trustedEntityNames(): Map<String, String> = payloadJson.mapNotNull { (key, value) ->
        if (key.startsWith(CLAIM_NAME_ENTITY_NAME)) {
            val locale = key.split("#").getOrNull(1) ?: DisplayLanguage.FALLBACK
            (value as? JsonPrimitive)?.contentOrNull?.let { name ->
                if (name.isNotBlank()) {
                    Pair(locale, name)
                } else {
                    null
                }
            }
        } else {
            null
        }
    }.toMap()

    private suspend fun createTrustedIssuerDisplays(
        trustedNames: Map<String, String>,
        issuerDisplays: List<OidIssuerDisplay>?,
    ): List<AnyIssuerDisplay> = trustedNames
        .map { (locale, entityName) ->
            val metadataDisplay = issuerDisplays?.let { displays ->
                getLocalizedCredentialInformationDisplay(
                    displays = displays,
                    preferredLocaleString = locale,
                )
            }

            val imageBytes = getImageDataFromUri(metadataDisplay?.logo?.uri)

            AnyIssuerDisplay(
                locale = locale,
                name = entityName,
                image = imageBytes,
                imageAltText = metadataDisplay?.logo?.altText,
            )
        }

    private suspend fun createMetadataIssuerDisplays(
        issuerDisplays: List<OidIssuerDisplay>?,
    ): List<AnyIssuerDisplay> =
        issuerDisplays?.map { oidDisplay ->
            val imageBytes = getImageDataFromUri(oidDisplay.logo?.uri)

            AnyIssuerDisplay(
                locale = oidDisplay.locale ?: DisplayLanguage.UNKNOWN,
                name = oidDisplay.name,
                image = imageBytes,
                imageAltText = oidDisplay.logo?.altText,
            )
        }.orEmpty()
}
