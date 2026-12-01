package ch.admin.foitt.wallet.platform.credential.domain.model

import ch.admin.foitt.wallet.platform.database.domain.model.LocalizedDisplay

data class AnyIssuerDisplay(
    override val locale: String,
    override val name: String? = null,
    val image: ByteArray? = null,
    val imageAltText: String? = null,
) : AnyDisplay, LocalizedDisplay {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as AnyIssuerDisplay

        if (name != other.name) return false
        if (!image.contentEquals(other.image)) return false
        if (imageAltText != other.imageAltText) return false
        if (locale != other.locale) return false

        return true
    }

    override fun hashCode(): Int {
        var result = name?.hashCode() ?: 0
        result = 31 * result + (image?.contentHashCode() ?: 0)
        result = 31 * result + (imageAltText?.hashCode() ?: 0)
        result = 31 * result + locale.hashCode()
        return result
    }
}
