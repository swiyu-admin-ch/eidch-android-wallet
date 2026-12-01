package ch.admin.foitt.wallet.platform.database.domain.model

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import java.time.Instant

@Entity(
    indices = [
        Index(value = ["type"])
    ]
)
data class MediaEntity(
    @PrimaryKey(autoGenerate = false)
    val hash: ByteArray,
    val type: MediaType,
    val mimeType: String,
    val data: ByteArray,
    val createdAt: Long = Instant.now().epochSecond,
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as MediaEntity

        if (createdAt != other.createdAt) return false
        if (!hash.contentEquals(other.hash)) return false
        if (type != other.type) return false
        if (mimeType != other.mimeType) return false
        if (!data.contentEquals(other.data)) return false

        return true
    }

    override fun hashCode(): Int {
        var result = createdAt.hashCode()
        result = 31 * result + hash.contentHashCode()
        result = 31 * result + type.hashCode()
        result = 31 * result + mimeType.hashCode()
        result = 31 * result + data.contentHashCode()
        return result
    }
}
