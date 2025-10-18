package com.example.personaldiaryapp.data.database

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DiaryDatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {
    
    companion object {
        private const val DATABASE_NAME = "diary_legacy.db"
        private const val DATABASE_VERSION = 1
        private const val TABLE_DIARY = "diary_entries"
        private const val COLUMN_ID = "id"
        private const val COLUMN_TITLE = "title"
        private const val COLUMN_CONTENT = "content"
        private const val COLUMN_DATE = "date"
    }
    
    override fun onCreate(db: SQLiteDatabase) {
        val createTable = """
            CREATE TABLE $TABLE_DIARY (
                $COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_TITLE TEXT NOT NULL,
                $COLUMN_CONTENT TEXT NOT NULL,
                $COLUMN_DATE INTEGER NOT NULL
            )
        """.trimIndent()
        
        db.execSQL(createTable)
    }
    
    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_DIARY")
        onCreate(db)
    }
    
    // CRUD Operations
    fun insertEntry(title: String, content: String): Long {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_TITLE, title)
            put(COLUMN_CONTENT, content)
            put(COLUMN_DATE, System.currentTimeMillis())
        }
        return db.insert(TABLE_DIARY, null, values)
    }
    
    fun getAllEntries(): List<DiaryEntry> {
        val entries = mutableListOf<DiaryEntry>()
        val db = readableDatabase
        val cursor = db.query(TABLE_DIARY, null, null, null, null, null, "$COLUMN_DATE DESC")
        
        cursor.use {
            while (it.moveToNext()) {
                val entry = DiaryEntry(
                    id = it.getLong(it.getColumnIndexOrThrow(COLUMN_ID)),
                    title = it.getString(it.getColumnIndexOrThrow(COLUMN_TITLE)),
                    content = it.getString(it.getColumnIndexOrThrow(COLUMN_CONTENT)),
                    date = it.getLong(it.getColumnIndexOrThrow(COLUMN_DATE))
                )
                entries.add(entry)
            }
        }
        return entries
    }
    
    fun updateEntry(entry: DiaryEntry): Int {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_TITLE, entry.title)
            put(COLUMN_CONTENT, entry.content)
        }
        return db.update(TABLE_DIARY, values, "$COLUMN_ID = ?", arrayOf(entry.id.toString()))
    }
    
    fun deleteEntry(id: Long): Int {
        val db = writableDatabase
        return db.delete(TABLE_DIARY, "$COLUMN_ID = ?", arrayOf(id.toString()))
    }
}