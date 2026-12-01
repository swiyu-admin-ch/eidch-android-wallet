package ch.admin.foitt.wallet.platform.database.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import ch.admin.foitt.wallet.platform.database.domain.model.AnnouncementStateEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AnnouncementStateDao {
    @Query("SELECT * FROM AnnouncementStateEntity")
    fun getAllFlow(): Flow<List<AnnouncementStateEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insert(announcementState: AnnouncementStateEntity)
}
