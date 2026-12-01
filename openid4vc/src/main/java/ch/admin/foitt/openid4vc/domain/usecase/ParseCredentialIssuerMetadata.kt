package ch.admin.foitt.openid4vc.domain.usecase

import ch.admin.foitt.openid4vc.domain.model.credentialoffer.ParseCredentialIssuerMetadataError
import ch.admin.foitt.openid4vc.domain.model.credentialoffer.metadata.IssuerMetadataDisplay
import com.github.michaelbull.result.Result

fun interface ParseCredentialIssuerMetadata {
    suspend operator fun invoke(
        rawData: ByteArray?,
        selectedConfigurationId: String?,
    ): Result<IssuerMetadataDisplay, ParseCredentialIssuerMetadataError>
}
