package ch.admin.foitt.wallet.platform.database.migrations

import ch.admin.foitt.wallet.platform.announcement.domain.model.AnnouncementIds
import ch.admin.foitt.wallet.platform.database.data.migrations.Migration36to37
import ch.admin.foitt.wallet.platform.database.util.getBooleanColumn
import ch.admin.foitt.wallet.platform.database.util.getLongColumn
import ch.admin.foitt.wallet.platform.database.util.getStringColumn
import ch.admin.foitt.wallet.util.seedOneRowPerTable
import org.junit.Test
import org.junit.jupiter.api.Assertions.assertEquals
import java.io.IOException

class Migration36To37 : BaseDBMigrationTest() {

    @Test
    @Throws(IOException::class)
    fun migrate36To37() {
        // create db with schema version 36
        var db = helper.createDatabase(testDbName, 36)

        // all standalone tables that are not related to credential
        val excludedTables = listOf(
            "AnnouncementStateEntity",
            "BatchRefreshDataEntity",
            "BackupMetadataEntity",
            "ClientAttestation",
            "MediaEntity"
        )
        // insert a prod vc
        val mockData = db.seedOneRowPerTable(excludedTables = excludedTables)
        db.execSQL(
            "UPDATE `VerifiableCredentialEntity` SET `issuer` = 'did:webvh:foo=:identifier-reg.trust-infra.swiyu.admin.ch:bar' WHERE `credentialId` = 1"
        )

        db.close()

        // re-open db with version 37 and provide MIGRATION_36_37 as migration path
        db = helper.runMigrationsAndValidate(testDbName, 37, true, Migration36to37)

        // check all tables still contain 1 entry
        mockData.keys.forEach { table ->
            val cursor = db.query("SELECT * FROM `$table`")
            assertEquals(1, cursor.count)
        }

        // manually validate announcement state
        val cursor = db.query("SELECT * FROM `AnnouncementStateEntity`")
        cursor.moveToFirst()
        // One entry with show = false should exist
        assertEquals(AnnouncementIds.REMOVE_NON_PROD_VCS, cursor.getStringColumn("announcementId"))
        assertEquals(false, cursor.getBooleanColumn("show"))

        db.close()
    }

    @Test
    @Throws(IOException::class)
    fun migrationRemovesNonProdCredentials() {
        // create db with schema version 36
        var db = helper.createDatabase(testDbName, 36)

        // all standalone tables that are not related to credential
        val excludedTables = listOf(
            "AnnouncementStateEntity",
            "BatchRefreshDataEntity",
            "BackupMetadataEntity",
            "ClientAttestation",
            "MediaEntity"
        )

        // insert a non prod vc with hardware binding -> to be deleted
        db.seedOneRowPerTable(value = 1, excludedTables = excludedTables)
        db.execSQL(
            "UPDATE `CredentialKeyBindingEntity` SET `bindingType` = 'HARDWARE' WHERE `credentialId` = 1"
        )
        // insert a non prod vc with software binding -> to be deleted
        db.seedOneRowPerTable(value = 2, excludedTables = excludedTables)
        db.execSQL(
            "UPDATE `CredentialKeyBindingEntity` SET `bindingType` = 'SOFTWARE' WHERE `credentialId` = 2"
        )
        // insert a prod vc
        val mockData = db.seedOneRowPerTable(3, excludedTables = excludedTables)
        db.execSQL(
            "UPDATE `VerifiableCredentialEntity` SET `issuer` = 'did:webvh:foo=:identifier-reg.trust-infra.swiyu.admin.ch:bar' WHERE `credentialId` = 3"
        )

        db.close()

        // re-open db with version 37 and provide MIGRATION_36_37 as migration path
        db = helper.runMigrationsAndValidate(testDbName, 37, true, Migration36to37)

        // check all tables only contain 1 entry
        mockData.keys.forEach { table ->
            val cursor = db.query("SELECT * FROM `$table`")
            assertEquals(1, cursor.count) { "$table failed" }
        }

        // manually validate migrated credential
        val cursor = db.query("SELECT * FROM `Credential`")
        cursor.moveToFirst()
        // credential with id = 1 and id = 2 should be deleted
        assertEquals(3, cursor.getLongColumn("id"))

        // manually validate announcement state
        val cursor2 = db.query("SELECT * FROM `AnnouncementStateEntity`")
        cursor2.moveToFirst()
        // One entry with show = true should exist
        assertEquals(AnnouncementIds.REMOVE_NON_PROD_VCS, cursor2.getStringColumn("announcementId"))
        assertEquals(true, cursor2.getBooleanColumn("show"))

        db.close()
    }
}
