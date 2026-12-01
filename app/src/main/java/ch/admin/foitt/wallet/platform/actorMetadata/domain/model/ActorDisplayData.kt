package ch.admin.foitt.wallet.platform.actorMetadata.domain.model

import ch.admin.foitt.wallet.platform.database.domain.model.LocalizedDisplay
import ch.admin.foitt.wallet.platform.trustRegistry.domain.model.ActorComplianceState
import ch.admin.foitt.wallet.platform.trustRegistry.domain.model.TrustStatus
import kotlinx.serialization.Serializable

@Serializable
data class ActorDisplayData(
    val name: List<ActorField<String>>?,
    val imageData: List<ActorField<ByteArray>>?,
    val preferredLanguage: String?,
    val trustStatus: TrustStatus,
    val actorType: ActorType,
    val actorComplianceState: ActorComplianceState,
    val nonComplianceReason: List<ActorField<String>>?,
) {
    companion object {
        val EMPTY by lazy {
            ActorDisplayData(
                name = listOf(),
                imageData = listOf(),
                preferredLanguage = null,
                trustStatus = TrustStatus.UNKNOWN,
                actorType = ActorType.UNKNOWN,
                actorComplianceState = ActorComplianceState.NOT_REPORTED,
                nonComplianceReason = null,
            )
        }
    }
}

@Serializable
data class ActorField<T>(
    val value: T?,
    override val locale: String,
) : LocalizedDisplay {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is ActorField<*>) return false

        return locale == other.locale &&
            java.util.Objects.deepEquals(this.value, other.value)
    }

    override fun hashCode(): Int {
        var result = locale.hashCode()
        result = 31 * result + arrayOf<Any?>(value).contentDeepHashCode()
        return result
    }
}
