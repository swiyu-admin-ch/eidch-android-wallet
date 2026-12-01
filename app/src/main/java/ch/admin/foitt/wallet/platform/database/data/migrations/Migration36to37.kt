package ch.admin.foitt.wallet.platform.database.data.migrations

import androidx.core.database.getStringOrNull
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import ch.admin.foitt.openid4vc.domain.model.keyBinding.KeyBindingType
import ch.admin.foitt.openid4vc.utils.Constants.ANDROID_KEY_STORE
import ch.admin.foitt.wallet.BuildConfig
import ch.admin.foitt.wallet.platform.announcement.domain.model.AnnouncementIds
import ch.admin.foitt.wallet.platform.database.data.migrations.util.onCascadeDelete
import java.security.KeyStore

internal val Migration36to37 = object : Migration(36, 37) {
    override fun migrate(db: SupportSQLiteDatabase) {
        if (BuildConfig.FLAVOR == "sandbox") return

        val credentialsToDelete = mutableListOf<Long>()

        db.query(
            "SELECT c.id, vc.issuer " +
                "FROM `Credential` AS c " +
                "INNER JOIN `VerifiableCredentialEntity` AS vc ON c.id = vc.credentialId"
        ).use { cursor ->
            while (cursor.moveToNext()) {
                val id = cursor.getLong(cursor.getColumnIndexOrThrow("id"))
                val issuer = cursor.getStringOrNull(cursor.getColumnIndexOrThrow("issuer"))

                if (!isProdIssuer(issuer)) {
                    // add ones to remove in list
                    credentialsToDelete.add(id)
                }
            }
        }

        if (credentialsToDelete.isEmpty()) {
            // set announcement state to not show
            db.execSQL(
                "INSERT INTO `AnnouncementStateEntity` (`announcementId`, `show`) VALUES (?, ?)",
                arrayOf<Any>(AnnouncementIds.REMOVE_NON_PROD_VCS, false)
            )
        } else {
            db.deleteCredentials(credentialsToDelete)
        }
    }

    private fun isProdIssuer(issuer: String?): Boolean = issuer?.let {
        val prodRegex = Regex("^did:(?:tdw|webvh):[^:]+:identifier-reg\\.trust-infra\\.swiyu\\.admin\\.ch:.*")
        prodRegex.containsMatchIn(issuer)
    } ?: true

    private fun SupportSQLiteDatabase.deleteCredentials(credentialsToDelete: List<Long>) {
        // delete hardware key keystore entries
        val inClause = credentialsToDelete.joinToString(separator = ", ", prefix = "(", postfix = ")")
        query("SELECT `id`, `bindingType` FROM `CredentialKeyBindingEntity` WHERE `credentialId` IN $inClause").use { cursor ->
            val keyStore = KeyStore.getInstance(ANDROID_KEY_STORE)
            keyStore.load(null)

            while (cursor.moveToNext()) {
                val bindingType = cursor.getString(cursor.getColumnIndexOrThrow("bindingType"))
                if (bindingType == KeyBindingType.HARDWARE.name) {
                    val identifier = cursor.getString(cursor.getColumnIndexOrThrow("id"))
                    keyStore.deleteEntry(identifier)
                }
            }
        }

        onCascadeDelete(table = "Credential", ids = credentialsToDelete)
        // manually cleanup images table
        execSQL(
            "DELETE FROM `ImageEntity` WHERE `hash` NOT IN (" +
                "SELECT `ImageHash` from `ActivityActorDisplayEntity` INTERSECT SELECT `hash` FROM `ImageEntity`" +
                ")"
        )

        // set announcement state to show
        execSQL(
            "INSERT INTO `AnnouncementStateEntity` (`announcementId`, `show`) VALUES (?, ?)",
            arrayOf<Any>(AnnouncementIds.REMOVE_NON_PROD_VCS, true)
        )
    }
}
