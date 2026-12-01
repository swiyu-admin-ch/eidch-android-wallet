package ch.admin.foitt.wallet.platform.credential.domain.model

import ch.admin.foitt.openid4vc.domain.model.VerifiableCredentialParams
import ch.admin.foitt.openid4vc.domain.model.credentialoffer.CredentialOffer
import ch.admin.foitt.openid4vc.domain.model.credentialoffer.metadata.AnyCredentialConfiguration
import ch.admin.foitt.openid4vc.domain.model.credentialoffer.metadata.RawAndParsedIssuerCredentialInfo
import ch.admin.foitt.wallet.platform.trustRegistry.domain.model.IdentityV2TrustStatement

/**
 * Everything needed to request a credential that can be gathered without user interaction.
 * Contains plain data only (no keys), so it can be discarded at any time.
 */
data class PreparedIssuance(
    val credentialOffer: CredentialOffer,
    val rawAndParsedCredentialInfo: RawAndParsedIssuerCredentialInfo,
    val actorDid: String,
    val identityTrustStatement: IdentityV2TrustStatement?,
    val credentialConfig: AnyCredentialConfiguration,
    val verifiableCredentialParams: VerifiableCredentialParams,
    val batchSize: Int,
)
