package ch.admin.foitt.wallet.platform.database.data.migrations

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import ch.admin.foitt.wallet.platform.database.data.migrations.util.onCascadeDelete
import ch.admin.foitt.wallet.platform.utils.decompress
import com.github.michaelbull.result.onErr
import com.github.michaelbull.result.onOk
import com.github.michaelbull.result.runCatching
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import timber.log.Timber

// DB schema v6.1 to v6.2
internal val Migration15to16 = Migration15To16()

internal class Migration15To16 : Migration(15, 16) {
    val json = Json {
        ignoreUnknownKeys = true
        explicitNulls = false
        isLenient = true
    }

    @Suppress("NestedBlockDepth")
    override fun migrate(db: SupportSQLiteDatabase) {
        // Add new credential table that contains the issuerUrl field (not null and without default -> reason why we re-create the table)
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `new_Credential` (" +
                "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                "`format` TEXT NOT NULL, " +
                "`issuerUrl` TEXT NOT NULL, " +
                "`createdAt` INTEGER NOT NULL, " +
                "`selectedConfigurationId` TEXT" +
                ")"
        )

        val credentialsToDelete = mutableListOf<Long>()

        db.query("SELECT * FROM `Credential`").use { credentialCursor ->
            while (credentialCursor.moveToNext()) {
                val credentialId = credentialCursor.getLong(credentialCursor.getColumnIndexOrThrow("id"))
                val format = credentialCursor.getString(credentialCursor.getColumnIndexOrThrow("format"))
                val selectedConfigurationId = credentialCursor.getString(credentialCursor.getColumnIndexOrThrow("selectedConfigurationId"))
                val createdAt = credentialCursor.getLong(credentialCursor.getColumnIndexOrThrow("createdAt"))

                db.query("SELECT `rawOIDMetadata` FROM `RawCredentialData` WHERE `credentialId` = $credentialId LIMIT 1").use { cursor ->
                    if (cursor.moveToFirst()) { // skip migration of credential without metadata
                        val compressedRawOIDMetadata = cursor.getBlob(cursor.getColumnIndexOrThrow("rawOIDMetadata"))
                        runCatching {
                            val rawOIDMetadata = compressedRawOIDMetadata.decompress().decodeToString()
                            json.decodeFromString<Migration15to16IssuerCredentialInfo>(rawOIDMetadata)
                        }.onOk {
                            val issuerUrl = it.credentialIssuer

                            db.execSQL(
                                "INSERT INTO `new_Credential` (`id`, `format`, `issuerUrl`, `selectedConfigurationId`, `createdAt`) " +
                                    "VALUES (?, ?, ?, ?, ?)",
                                arrayOf(credentialId, format, issuerUrl, selectedConfigurationId, createdAt)
                            )
                        }.onErr { error ->
                            // If migration of the metadata is not possible, we skip the migration of this Credential.
                            // and delete the whole credential (incl. deleting all data from the child tables)
                            Timber.e(t = error, message = "Credential could not be migrated due to invalid metadata -> deleting")
                            credentialsToDelete.add(credentialId)
                        }
                    } else {
                        credentialsToDelete.add(credentialId)
                    }
                }
            }
        }

        db.onCascadeDelete("Credential", ids = credentialsToDelete)

        // manually cleanup images table
        db.execSQL(
            "DELETE FROM `ImageEntity` WHERE `hash` NOT IN (" +
                "SELECT `ImageHash` from `ActivityActorDisplayEntity` INTERSECT SELECT `hash` FROM `ImageEntity`" +
                ")"
        )

        db.execSQL("DROP TABLE `Credential`")
        db.execSQL("ALTER TABLE `new_Credential` RENAME TO `Credential`")
        db.execSQL("PRAGMA foreign_key_check")
    }
}

@Serializable
private data class Migration15to16IssuerCredentialInfo(
    @SerialName("credential_endpoint")
    val credentialEndpoint: String,
    @SerialName("credential_issuer")
    val credentialIssuer: String,
    @SerialName("nonce_endpoint")
    val nonceEndpoint: String,
    @SerialName("credential_request_encryption")
    val credentialRequestEncryption: JsonElement,
    @SerialName("credential_response_encryption")
    val credentialResponseEncryption: JsonElement,
)
