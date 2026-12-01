package ch.admin.foitt.wallet.platform.credential.domain.usecase

import ch.admin.foitt.openid4vc.domain.model.credentialoffer.CredentialOffer
import ch.admin.foitt.wallet.platform.credential.domain.model.FetchCredentialError
import ch.admin.foitt.wallet.platform.credential.domain.model.PreparedIssuance
import com.github.michaelbull.result.Result

fun interface PrepareCredentialIssuance {
    suspend operator fun invoke(
        credentialOffer: CredentialOffer,
    ): Result<PreparedIssuance, FetchCredentialError>
}
