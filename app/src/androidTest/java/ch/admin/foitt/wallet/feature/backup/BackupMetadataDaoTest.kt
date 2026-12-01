package ch.admin.foitt.wallet.feature.backup

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import ch.admin.foitt.wallet.platform.database.data.AppDatabase
import ch.admin.foitt.wallet.platform.database.data.dao.BackupMetadataDao
import ch.admin.foitt.wallet.platform.database.domain.model.BackupMetadataEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull

class BackupMetadataDaoTest {

    private lateinit var database: AppDatabase
    private lateinit var backupMetadataDao: BackupMetadataDao

    @Before
    fun setupDatabase() {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(), AppDatabase::class.java
        ).allowMainThreadQueries().build()

        backupMetadataDao = database.backupMetadataDao()
    }

    @After
    fun closeDatabase() {
        database.close()
    }

    @Test
    fun getFromEmptyTableTest() = runTest {
        assertNull(backupMetadataDao.get())
        assertNull(backupMetadataDao.getLastCreatedAtFlow().first())
    }

    @Test
    fun updateRecoveryKeyTest() = runTest {
        backupMetadataDao.insertIfMissing()
        backupMetadataDao.updateRecoveryKey(RECOVERY_KEY)
        backupMetadataDao.updateRecoveryKey(NEW_RECOVERY_KEY)

        assertEquals(NEW_RECOVERY_KEY, backupMetadataDao.get()?.recoveryKey)
    }

    @Test
    fun updateLastCreatedAtKeepsRecoveryKeyTest() = runTest {
        backupMetadataDao.insertIfMissing()
        backupMetadataDao.updateRecoveryKey(RECOVERY_KEY)
        backupMetadataDao.insertIfMissing()
        backupMetadataDao.updateLastCreatedAt(LAST_CREATED_AT)

        val expected = BackupMetadataEntity(recoveryKey = RECOVERY_KEY, lastCreatedAt = LAST_CREATED_AT)
        assertEquals(expected, backupMetadataDao.get())
        assertEquals(LAST_CREATED_AT, backupMetadataDao.getLastCreatedAtFlow().first())
    }

    private companion object {
        const val RECOVERY_KEY = "recovery key"
        const val NEW_RECOVERY_KEY = "new recovery key"
        const val LAST_CREATED_AT = 1L
    }
}
