package com.jhaiian.clint.userscripts

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.database.Cursor

class UserScriptDatabase(context: Context) :
    SQLiteOpenHelper(context.applicationContext, DB_NAME, null, DB_VERSION) {

    private val appContext = context.applicationContext

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE $TABLE (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "code TEXT NOT NULL," +
                "requiresCache TEXT NOT NULL DEFAULT ''," +
                "enabled INTEGER NOT NULL DEFAULT 1," +
                "createdAt INTEGER NOT NULL," +
                "sourceUrl TEXT," +
                "etag TEXT," +
                "lastModified TEXT," +
                "updatedAt INTEGER NOT NULL DEFAULT 0," +
                "remoteHash TEXT)"
        )
        db.execSQL(CREATE_VALUES_TABLE)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        if (oldVersion < 3) {
            try {
                db.execSQL("ALTER TABLE $TABLE ADD COLUMN etag TEXT")
                db.execSQL("ALTER TABLE $TABLE ADD COLUMN lastModified TEXT")
                db.execSQL("ALTER TABLE $TABLE ADD COLUMN updatedAt INTEGER NOT NULL DEFAULT 0")
            } catch (_: Exception) {
                db.execSQL("DROP TABLE IF EXISTS $TABLE")
                onCreate(db)
                return
            }
        }
        if (oldVersion < 4) {
            db.execSQL("ALTER TABLE $TABLE ADD COLUMN remoteHash TEXT")
            db.execSQL(CREATE_VALUES_TABLE)
            migrateLegacyValues(db)
        }
    }

    private fun migrateLegacyValues(db: SQLiteDatabase) {
        val legacy = appContext.getSharedPreferences(LEGACY_VALUES_PREFS, Context.MODE_PRIVATE)
        for ((name, value) in legacy.all) {
            if (value !is String || !name.startsWith("us_") || '|' !in name) continue
            val scriptId = name.removePrefix("us_").substringBefore('|').toLongOrNull() ?: continue
            db.insertWithOnConflict(VALUES_TABLE, null, valueRow(scriptId, name.substringAfter('|'), value), SQLiteDatabase.CONFLICT_REPLACE)
        }
        legacy.edit().clear().apply()
    }

    private fun fromCursor(cursor: Cursor): UserScript {
        val id = cursor.getLong(cursor.getColumnIndexOrThrow("id"))
        return UserScript(
            id = id,
            code = readText("code", TABLE, "id = ?", arrayOf(id.toString())).orEmpty(),
            requiresCache = readText("requiresCache", TABLE, "id = ?", arrayOf(id.toString())).orEmpty(),
            enabled = cursor.getInt(cursor.getColumnIndexOrThrow("enabled")) != 0,
            createdAt = cursor.getLong(cursor.getColumnIndexOrThrow("createdAt")),
            sourceUrl = cursor.stringOrNull("sourceUrl"),
            etag = cursor.stringOrNull("etag"),
            lastModified = cursor.stringOrNull("lastModified"),
            updatedAt = cursor.getColumnIndex("updatedAt").takeIf { it >= 0 && !cursor.isNull(it) }?.let(cursor::getLong) ?: 0L,
            remoteHash = cursor.stringOrNull("remoteHash")
        )
    }

    private fun Cursor.stringOrNull(column: String): String? =
        getColumnIndex(column).takeIf { it >= 0 && !isNull(it) }?.let(::getString)

    private fun readText(column: String, table: String, where: String, args: Array<String>): String? {
        val length = readableDatabase.rawQuery("SELECT length($column) FROM $table WHERE $where", args).use {
            if (it.moveToFirst()) it.getInt(0) else return null
        }
        val builder = StringBuilder(length)
        var start = 1
        while (start <= length) {
            readableDatabase.rawQuery("SELECT substr($column, $start, $CHUNK_CHARS) FROM $table WHERE $where", args).use {
                if (it.moveToFirst()) builder.append(it.getString(0))
            }
            start += CHUNK_CHARS
        }
        return builder.toString()
    }

    fun getAll(): List<UserScript> {
        val result = mutableListOf<UserScript>()
        readableDatabase.rawQuery("SELECT $META_COLUMNS FROM $TABLE ORDER BY createdAt DESC", null).use { cursor ->
            while (cursor.moveToNext()) result.add(fromCursor(cursor))
        }
        return result
    }

    fun getById(id: Long): UserScript? {
        readableDatabase.rawQuery("SELECT $META_COLUMNS FROM $TABLE WHERE id = ?", arrayOf(id.toString())).use { cursor ->
            if (cursor.moveToFirst()) return fromCursor(cursor)
        }
        return null
    }

    fun insert(code: String, requiresCache: String, enabled: Boolean, sourceUrl: String?, remoteHash: String?): Long {
        val values = ContentValues().apply {
            put("code", code)
            put("requiresCache", requiresCache)
            put("enabled", if (enabled) 1 else 0)
            put("createdAt", System.currentTimeMillis())
            put("sourceUrl", sourceUrl)
            put("updatedAt", 0L)
            put("remoteHash", remoteHash)
        }
        return writableDatabase.insert(TABLE, null, values)
    }

    fun update(id: Long, code: String, requiresCache: String, remoteHash: String?) {
        val values = ContentValues().apply {
            put("code", code)
            put("requiresCache", requiresCache)
            put("remoteHash", remoteHash)
        }
        writableDatabase.update(TABLE, values, "id = ?", arrayOf(id.toString()))
    }

    fun applyUpdateResult(id: Long, code: String, requiresCache: String, etag: String?, lastModified: String?, remoteHash: String, updatedAt: Long) {
        val values = ContentValues().apply {
            put("code", code)
            put("requiresCache", requiresCache)
            put("etag", etag)
            put("lastModified", lastModified)
            put("remoteHash", remoteHash)
            put("updatedAt", updatedAt)
        }
        writableDatabase.update(TABLE, values, "id = ?", arrayOf(id.toString()))
    }

    fun markChecked(id: Long, remoteHash: String, etag: String?, lastModified: String?) {
        val values = ContentValues().apply {
            put("remoteHash", remoteHash)
            put("etag", etag)
            put("lastModified", lastModified)
        }
        writableDatabase.update(TABLE, values, "id = ?", arrayOf(id.toString()))
    }

    fun replace(id: Long, code: String, requiresCache: String, sourceUrl: String?, remoteHash: String?, updatedAt: Long) {
        val values = ContentValues().apply {
            put("code", code)
            put("requiresCache", requiresCache)
            put("sourceUrl", sourceUrl)
            putNull("etag")
            putNull("lastModified")
            put("remoteHash", remoteHash)
            put("updatedAt", updatedAt)
        }
        writableDatabase.update(TABLE, values, "id = ?", arrayOf(id.toString()))
    }

    fun setEnabled(id: Long, enabled: Boolean) {
        val values = ContentValues().apply { put("enabled", if (enabled) 1 else 0) }
        writableDatabase.update(TABLE, values, "id = ?", arrayOf(id.toString()))
    }

    fun removeAll(ids: Set<Long>) {
        if (ids.isEmpty()) return
        val placeholders = ids.joinToString(",") { "?" }
        val args = ids.map { it.toString() }.toTypedArray()
        val db = writableDatabase
        db.beginTransaction()
        try {
            db.delete(TABLE, "id IN ($placeholders)", args)
            db.delete(VALUES_TABLE, "scriptId IN ($placeholders)", args)
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    fun getValue(scriptId: Long, key: String): String? =
        readText("value", VALUES_TABLE, "scriptId = ? AND key = ?", arrayOf(scriptId.toString(), key))

    fun valueKeys(scriptId: Long): List<String> {
        val keys = mutableListOf<String>()
        readableDatabase.rawQuery("SELECT key FROM $VALUES_TABLE WHERE scriptId = ? ORDER BY rowid", arrayOf(scriptId.toString())).use { cursor ->
            while (cursor.moveToNext()) keys.add(cursor.getString(0))
        }
        return keys
    }

    fun putValue(scriptId: Long, key: String, value: String) {
        writableDatabase.insertWithOnConflict(VALUES_TABLE, null, valueRow(scriptId, key, value), SQLiteDatabase.CONFLICT_REPLACE)
    }

    fun deleteValue(scriptId: Long, key: String) {
        writableDatabase.delete(VALUES_TABLE, "scriptId = ? AND key = ?", arrayOf(scriptId.toString(), key))
    }

    private fun valueRow(scriptId: Long, key: String, value: String) = ContentValues().apply {
        put("scriptId", scriptId)
        put("key", key)
        put("value", value)
    }

    companion object {
        const val DB_NAME = "user_scripts.db"
        const val LEGACY_VALUES_PREFS = "user_script_gm_values"
        private const val DB_VERSION = 4
        private const val TABLE = "user_scripts"
        private const val VALUES_TABLE = "gm_values"
        private const val CHUNK_CHARS = 200_000
        private const val META_COLUMNS = "id, enabled, createdAt, sourceUrl, etag, lastModified, updatedAt, remoteHash"
        private const val CREATE_VALUES_TABLE = "CREATE TABLE IF NOT EXISTS $VALUES_TABLE (" +
            "scriptId INTEGER NOT NULL," +
            "key TEXT NOT NULL," +
            "value TEXT NOT NULL," +
            "PRIMARY KEY (scriptId, key))"
    }
}
