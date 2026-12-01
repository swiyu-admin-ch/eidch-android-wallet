package ch.admin.foitt.wallet.platform.database.data.migrations.util

import androidx.sqlite.db.SupportSQLiteDatabase
import com.github.michaelbull.result.onErr
import com.github.michaelbull.result.runCatching
import timber.log.Timber
import java.util.TreeMap
import java.util.TreeSet

/**
 * Emulates ON DELETE CASCADE inside a migration, where PRAGMA foreign_keys can't be enabled. Triggers are generated from the schema as it
 * exists when this is called.
 */
@Suppress("NestedBlockDepth")
fun SupportSQLiteDatabase.onCascadeDelete(table: String, ids: List<Long>) {
    if (ids.isEmpty()) return

    // check all cascade relations for all tables
    val allCascadesByParent = TreeMap<String, MutableList<ForeignKey>>(String.CASE_INSENSITIVE_ORDER)
    swiyuTables().forEach { table ->
        getForeignKeys(table)
            .filter { it.onDelete.equals("CASCADE", ignoreCase = true) }
            .forEach { foreignKey ->
                val cascades = allCascadesByParent.getOrPut(foreignKey.parent) { mutableListOf() }
                cascades.add(foreignKey)
            }
    }

    val triggers = mutableListOf<String>()
    try {
        createTriggers(
            parent = table,
            visited = TreeSet(String.CASE_INSENSITIVE_ORDER),
            cascades = allCascadesByParent,
            triggers = triggers
        )
        // start the cascade delete
        execSQL("DELETE FROM `$table` WHERE id IN (${ids.joinToString()})")
    } finally {
        // drop the created triggers
        triggers.forEach {
            runCatching { execSQL("DROP TRIGGER IF EXISTS `$it`") }
                .onErr { throwable -> Timber.e(t = throwable, message = "Failed to delete trigger in db migration") }
        }
    }
}

/**
 * Checks the sqlite_master tables for all existing tables
 *
 * @return list of all tables that are used in the app
 */
private fun SupportSQLiteDatabase.swiyuTables(): List<String> = query(
    """SELECT name FROM sqlite_master
       WHERE type = 'table' AND name NOT LIKE 'sqlite_%'
         AND name NOT IN ('android_metadata', 'room_master_table')"""
).use { cursor ->
    buildList {
        while (cursor.moveToNext()) {
            add(cursor.getString(0))
        }
    }
}

/**
 * @param child The table declaring the foreign key
 * @param id The foreign key id within [child] (composite keys share an id)
 * @param parent The referenced table
 * @param onDelete The ON DELETE action, f. ex. "CASCADE"
 * @param columns The column pairs (childColumn, parentColumn)
 */
private data class ForeignKey(
    val child: String,
    val id: Int,
    val parent: String,
    val onDelete: String,
    val columns: MutableList<Pair<String, String>> = mutableListOf(),
)

/**
 * Get all foreign key for a specified table
 *
 * @param table Table to get foreign keys for
 */
private fun SupportSQLiteDatabase.getForeignKeys(table: String): Collection<ForeignKey> {
    val foreignKeys = linkedMapOf<Int, ForeignKey>()
    query("PRAGMA foreign_key_list(`$table`)").use { cursor ->
        val id = cursor.getColumnIndexOrThrow("id")
        val parent = cursor.getColumnIndexOrThrow("table")
        val from = cursor.getColumnIndexOrThrow("from")
        val to = cursor.getColumnIndexOrThrow("to")
        val onDelete = cursor.getColumnIndexOrThrow("on_delete")
        while (cursor.moveToNext()) {
            val fkId = cursor.getInt(id)
            foreignKeys.getOrPut(fkId) {
                ForeignKey(
                    child = table,
                    id = fkId,
                    parent = cursor.getString(parent),
                    onDelete = cursor.getString(onDelete)
                )
            }.columns += cursor.getString(from) to cursor.getString(to) // composite keys share an id
        }
    }
    return foreignKeys.values
}

/**
 * Creates the triggers for all tables starting with the parent table. Starts at parent and recursively builds all triggers
 *
 * @param parent Parent table where the delete statement is executed on
 * @param visited Set of already visited tables
 * @param cascades Cascade foreign keys from all tables
 * @param triggers Created triggers
 */
private fun SupportSQLiteDatabase.createTriggers(
    parent: String,
    visited: TreeSet<String>,
    cascades: Map<String, List<ForeignKey>>,
    triggers: MutableList<String>,
) {
    if (!visited.add(parent)) return

    cascades[parent]?.forEach { foreignKey ->
        val where = foreignKey.columns.joinToString(" AND ") { (from, to) -> "`$from` = OLD.`$to`" }
        val name = "migration_foreignKey_${foreignKey.child}_${foreignKey.id}"
        execSQL(
            "CREATE TEMP TRIGGER `$name` AFTER DELETE ON `${foreignKey.parent}` " +
                "BEGIN DELETE FROM `${foreignKey.child}` WHERE $where; END"
        )
        triggers += name
        createTriggers(parent = foreignKey.child, visited = visited, cascades = cascades, triggers = triggers)
    }
}
