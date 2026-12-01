package ch.admin.foitt.wallet.platform.credential.domain.usecase

import ch.admin.foitt.openid4vc.domain.model.credentialoffer.metadata.IssuerCredentialInfo
import ch.admin.foitt.wallet.platform.credential.domain.model.ValidateIssuerCredentialInfoError
import com.github.michaelbull.result.Result

interface ValidateIssuerCredentialInfo {
    operator fun invoke(issuerCredentialInfo: IssuerCredentialInfo): Result<Unit, ValidateIssuerCredentialInfoError>
}
