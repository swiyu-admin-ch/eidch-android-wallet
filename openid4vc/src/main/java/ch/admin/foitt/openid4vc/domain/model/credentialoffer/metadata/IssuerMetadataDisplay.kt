package ch.admin.foitt.openid4vc.domain.model.credentialoffer.metadata

import ch.admin.foitt.openid4vc.domain.model.jwt.Jwt

data class IssuerMetadataDisplay(
    val issuerDisplays: List<OidIssuerDisplay>?,
    val credentialDisplays: List<OidCredentialDisplay>?,
    val identityTrustStatement: Jwt?,
)
