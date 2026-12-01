package ch.admin.foitt.wallet.platform.appAttestation.domain.model

import ch.admin.foitt.openid4vc.domain.model.SignatureAlgorithm
import ch.admin.foitt.openid4vc.domain.model.jwt.Jwt

enum class AttestationAlgorithm(val value: String) {
    ES256("ES256"),
    Ed25519("Ed25519"),
    ;

    companion object {
        fun fromJwt(jwt: Jwt): AttestationAlgorithm? = when (SignatureAlgorithm.fromStdName(jwt.algorithm)) {
            SignatureAlgorithm.ES256 -> ES256
            SignatureAlgorithm.Ed25519 -> Ed25519
            else -> null
        }
    }
}
