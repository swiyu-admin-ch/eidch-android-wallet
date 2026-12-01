package ch.admin.foitt.wallet.platform.ssi.domain.usecase.implementation

import ch.admin.foitt.openid4vc.domain.model.credentialoffer.ParseCredentialIssuerMetadataError
import ch.admin.foitt.openid4vc.domain.model.credentialoffer.metadata.OidCredentialDisplay
import ch.admin.foitt.openid4vc.domain.usecase.ParseCredentialIssuerMetadata
import ch.admin.foitt.wallet.platform.credential.domain.model.AnyCredentialDisplay
import ch.admin.foitt.wallet.platform.credential.domain.model.toAnyCredentialDisplay
import ch.admin.foitt.wallet.platform.credential.domain.util.addFallbackLanguage
import ch.admin.foitt.wallet.platform.database.domain.model.DisplayLanguage
import ch.admin.foitt.wallet.platform.oca.domain.model.OcaBundle
import ch.admin.foitt.wallet.platform.oca.domain.usecase.OcaBundler
import ch.admin.foitt.wallet.platform.ssi.domain.model.CredentialRepositoryError
import ch.admin.foitt.wallet.platform.ssi.domain.model.GetCredentialDisplayError
import ch.admin.foitt.wallet.platform.ssi.domain.model.RawCredentialDataRepositoryError
import ch.admin.foitt.wallet.platform.ssi.domain.model.SsiError
import ch.admin.foitt.wallet.platform.ssi.domain.model.toGetCredentialDisplayError
import ch.admin.foitt.wallet.platform.ssi.domain.repository.CredentialRepo
import ch.admin.foitt.wallet.platform.ssi.domain.repository.RawCredentialDataRepository
import ch.admin.foitt.wallet.platform.ssi.domain.usecase.GetCredentialDisplay
import ch.admin.foitt.wallet.platform.utils.decompress
import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Result
import com.github.michaelbull.result.coroutines.coroutineBinding
import com.github.michaelbull.result.get
import com.github.michaelbull.result.mapError
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

internal class GetCredentialDisplayImpl @Inject constructor(
    private val rawCredentialDataRepository: RawCredentialDataRepository,
    private val parseCredentialIssuerMetadata: ParseCredentialIssuerMetadata,
    private val credentialRepo: CredentialRepo,
    private val ocaBundler: OcaBundler,
) : GetCredentialDisplay {
    override fun invoke(credentialId: Long): Flow<Result<List<AnyCredentialDisplay>, GetCredentialDisplayError>> {
        val rawCredentialDataFlow = rawCredentialDataRepository.getByCredentialIdFlow(credentialId)

        return rawCredentialDataFlow.map { rawCredentialDataResult ->
            coroutineBinding {
                val rawCredentialData = rawCredentialDataResult
                    .mapError(RawCredentialDataRepositoryError::toGetCredentialDisplayError)
                    .bind()
                val credential = credentialRepo.getById(credentialId)
                    .mapError(CredentialRepositoryError::toGetCredentialDisplayError)
                    .bind()
                val selectedConfigId = credential.selectedConfigurationId
                    ?: Err(SsiError.createGeneralError(IllegalStateException("No selected configuration id"))).bind()

                val parsedIssuerConfig = parseCredentialIssuerMetadata(
                    rawData = rawCredentialData.rawOIDMetadata,
                    selectedConfigurationId = selectedConfigId,
                ).mapError(ParseCredentialIssuerMetadataError::toGetCredentialDisplayError).bind()

                val parsedOcaBundle = parseOcaBundle(rawCredentialData.rawOcaBundle)

                val credentialDisplays = parsedOcaBundle?.let {
                    generateOcaCredentialDisplays(parsedOcaBundle)
                } ?: generateMetaDataCredentialDisplays(
                    selectedConfigurationId = selectedConfigId,
                    credentialDisplays = parsedIssuerConfig.credentialDisplays,
                )

                credentialDisplays
            }
        }
    }

    private suspend fun parseOcaBundle(compressedRawOcaBundle: ByteArray?): OcaBundle? {
        val rawOcaBundle = compressedRawOcaBundle?.decompress()?.decodeToString()
            ?: return null // No bundle: the credential displays legitimately come from metadata

        return ocaBundler(rawOcaBundle).get()
    }

    private fun generateOcaCredentialDisplays(ocaBundle: OcaBundle) =
        ocaBundle.ocaCredentialData.map { credentialData ->
            credentialData.toAnyCredentialDisplay()
        }

    private fun generateMetaDataCredentialDisplays(
        selectedConfigurationId: String,
        credentialDisplays: List<OidCredentialDisplay>?,
    ): List<AnyCredentialDisplay> =
        credentialDisplays?.map { credentialDisplay ->
            credentialDisplay.toAnyCredentialDisplay()
        }.addFallbackLanguage {
            AnyCredentialDisplay(name = selectedConfigurationId, locale = DisplayLanguage.FALLBACK)
        }
}
