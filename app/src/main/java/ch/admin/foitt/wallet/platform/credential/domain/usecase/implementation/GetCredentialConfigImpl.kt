package ch.admin.foitt.wallet.platform.credential.domain.usecase.implementation

import ch.admin.foitt.openid4vc.domain.model.credentialoffer.metadata.AnyCredentialConfiguration
import ch.admin.foitt.wallet.platform.credential.domain.model.CredentialError
import ch.admin.foitt.wallet.platform.credential.domain.model.GetCredentialConfigError
import ch.admin.foitt.wallet.platform.credential.domain.usecase.GetCredentialConfig
import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Ok
import com.github.michaelbull.result.Result
import javax.inject.Inject

internal class GetCredentialConfigImpl @Inject constructor() : GetCredentialConfig {
    override suspend fun invoke(
        credentials: List<String>,
        credentialConfigurations: List<AnyCredentialConfiguration>
    ): Result<AnyCredentialConfiguration, GetCredentialConfigError> {
        val matchingCredentialConfigurations = credentialConfigurations.filter { it.identifier in credentials }
        return if (matchingCredentialConfigurations.isEmpty()) {
            Err(CredentialError.createUnsupportedCredentialIdentifierError())
        } else {
            Ok(matchingCredentialConfigurations.first())
        }
    }
}
