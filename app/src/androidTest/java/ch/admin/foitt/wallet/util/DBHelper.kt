package ch.admin.foitt.wallet.util

import androidx.sqlite.db.SupportSQLiteDatabase

/**
 * Inserts one mock row into every user table, respecting foreign keys.
 * Every column gets a value based on its declared type; FK columns copy the
 * referenced parent value instead. Returns the inserted rows.
 */
@Suppress("CyclomaticComplexMethod")
fun SupportSQLiteDatabase.seedOneRowPerTable(value: Int = 1, excludedTables: List<String> = emptyList()): Map<String, Map<String, Any?>> {
    data class Column(val name: String, val type: String)
    data class Fk(val parent: String, val cols: List<Pair<String, String>>)
    data class Table(val name: String, val columns: List<Column>, val fks: List<Fk>)

    // 1. Collect user tables, skipping FTS/virtual tables and their shadow tables
    val all = query(
        """SELECT name, sql FROM sqlite_master
           WHERE type = 'table' AND name NOT LIKE 'sqlite_%'
             AND name NOT IN ('android_metadata', 'room_master_table')"""
    ).use { c -> buildList { while (c.moveToNext()) add(c.getString(0) to (c.getString(1) ?: "")) } }

    val virtual = all.filter { it.second.trimStart().startsWith("CREATE VIRTUAL", ignoreCase = true) }
        .map { it.first }
    val names = all.map { it.first }
        .filter { n -> n !in virtual && virtual.none { n.startsWith("${it}_") } }
        .filter { n -> n !in excludedTables }

    // 2. Read columns and foreign keys per table
    val tables = names.associateWith { name ->
        val columns = query("PRAGMA table_info(`$name`)").use { c ->
            val n = c.getColumnIndexOrThrow("name")
            val t = c.getColumnIndexOrThrow("type")
            buildList { while (c.moveToNext()) add(Column(c.getString(n), c.getString(t) ?: "")) }
        }
        val fks = query("PRAGMA foreign_key_list(`$name`)").use { c ->
            val id = c.getColumnIndexOrThrow("id")
            val table = c.getColumnIndexOrThrow("table")
            val from = c.getColumnIndexOrThrow("from")
            val to = c.getColumnIndexOrThrow("to")
            val grouped = linkedMapOf<Int, Pair<String, MutableList<Pair<String, String>>>>()
            while (c.moveToNext()) {
                grouped.getOrPut(c.getInt(id)) { c.getString(table) to mutableListOf() }
                    .second += c.getString(from) to c.getString(to)
            }
            grouped.values.map { (parent, cols) -> Fk(parent, cols) }
        }
        Table(name, columns, fks)
    }

    // 3. Topological order: parents before children (cycles are broken arbitrarily)
    val ordered = mutableListOf<String>()
    val visited = mutableSetOf<String>()
    fun visit(name: String) {
        if (!visited.add(name)) return
        tables[name]?.fks?.forEach { if (it.parent != name) visit(it.parent) }
        ordered += name
    }
    tables.keys.forEach(::visit)

    // 4. Value generation by SQLite type affinity
    fun mockValue(table: String, col: Column): Any {
        val t = col.type.uppercase()
        return when {
            "INT" in t -> value
            listOf("CHAR", "CLOB", "TEXT").any { it in t } -> "${table}_${col.name}_$value"
            "BLOB" in t || t.isEmpty() -> byteArrayOf(value.toByte())
            listOf("REAL", "FLOA", "DOUB").any { it in t } -> value.toDouble()
            else -> value
        }
    }

    fun baseRow(table: Table): Map<String, Any?> = table.columns.associate { it.name to mockValue(table.name, it) }

    // 5. Build and insert each row
    val rows = mutableMapOf<String, Map<String, Any?>>()
    for (name in ordered) {
        val table = tables.getValue(name)
        val row = baseRow(table).toMutableMap()

        table.fks.forEach { fk ->
            val parentRow: Map<String, Any?>? = rows[fk.parent]
                ?: if (fk.parent == name) row else tables[fk.parent]?.let(::baseRow)
            fk.cols.forEach { (from, to) -> row[from] = parentRow?.get(to) }
        }

        val cols = row.keys.joinToString { "`$it`" }
        val placeholders = row.keys.joinToString { "?" }
        execSQL("INSERT INTO `$name` ($cols) VALUES ($placeholders)", row.values.toTypedArray())
        rows[name] = row
    }
    return rows
}
