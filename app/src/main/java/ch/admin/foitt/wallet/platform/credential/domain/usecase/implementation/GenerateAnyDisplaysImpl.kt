package ch.admin.foitt.wallet.platform.credential.domain.usecase.implementation

import ch.admin.foitt.openid4vc.domain.model.anycredential.AnyCredential
import ch.admin.foitt.openid4vc.domain.model.credentialoffer.metadata.AnyCredentialConfiguration
import ch.admin.foitt.wallet.platform.credential.domain.model.GenerateCredentialDisplaysError
import ch.admin.foitt.wallet.platform.credential.domain.model.GenerateMetadataDisplaysError
import ch.admin.foitt.wallet.platform.credential.domain.model.toGenerateCredentialDisplaysError
import ch.admin.foitt.wallet.platform.credential.domain.usecase.GenerateAnyDisplays
import ch.admin.foitt.wallet.platform.credential.domain.usecase.GenerateMetadataDisplays
import ch.admin.foitt.wallet.platform.database.domain.model.Cluster
import ch.admin.foitt.wallet.platform.oca.domain.model.GenerateOcaDisplaysError
import ch.admin.foitt.wallet.platform.oca.domain.model.OcaBundle
import ch.admin.foitt.wallet.platform.oca.domain.usecase.GenerateOcaDisplays
import com.github.michaelbull.result.Result
import com.github.michaelbull.result.coroutines.coroutineBinding
import com.github.michaelbull.result.coroutines.runSuspendCatching
import com.github.michaelbull.result.mapError
import kotlinx.serialization.json.JsonObject
import javax.inject.Inject

class GenerateAnyDisplaysImpl @Inject constructor(
    private val generateOcaDisplays: GenerateOcaDisplays,
    private val generateMetadataDisplays: GenerateMetadataDisplays,
) : GenerateAnyDisplays {
    override suspend fun invoke(
        anyCredential: AnyCredential?,
        credentialConfiguration: AnyCredentialConfiguration,
        ocaBundle: OcaBundle?,
    ): Result<List<Cluster>, GenerateCredentialDisplaysError> = coroutineBinding {
        val jsonObject = anyCredential?.let {
            getCredentialClaims(anyCredential).bind()
        }
        val clusters = if (ocaBundle != null) {
            generateOcaDisplays(
                jsonObject = jsonObject,
                credentialFormat = anyCredential?.format?.format ?: credentialConfiguration.format.format,
                ocaBundle = ocaBundle,
            ).mapError(GenerateOcaDisplaysError::toGenerateCredentialDisplaysError)
                .bind()
        } else {
            generateMetadataDisplays(jsonObject, credentialConfiguration)
                .mapError(GenerateMetadataDisplaysError::toGenerateCredentialDisplaysError)
                .bind()
        }
        clusters
    }

    private fun getCredentialClaims(
        anyCredential: AnyCredential,
    ): Result<JsonObject, GenerateCredentialDisplaysError> =
        runSuspendCatching {
            anyCredential.getClaimsToSave()
        }.mapError { throwable -> throwable.toGenerateCredentialDisplaysError("getClaimsToSave error") }
}
