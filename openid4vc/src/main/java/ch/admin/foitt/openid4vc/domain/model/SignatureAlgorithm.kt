package ch.admin.foitt.openid4vc.domain.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Algorithms the wallet supports for signature validation.
 *
 * In contrast to [SigningAlgorithm], these algorithms are only used to verify
 * signatures of received artifacts (JWTs, trust statements, credentials, ...),
 * not to generate keys or create signatures.
 */
@Serializable
enum class SignatureAlgorithm(override val stdName: String) : Algorithm {
    @SerialName("ES512")
    ES512("ES512"),

    @SerialName("ES256")
    ES256("ES256"),

    @SerialName("Ed25519")
    Ed25519("Ed25519"),
    ;

    companion object {
        fun fromStdName(name: String): SignatureAlgorithm? = entries.firstOrNull { it.stdName == name }
    }
}
