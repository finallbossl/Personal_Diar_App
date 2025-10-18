package com.example.personaldiaryapp.data.database

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.room.*

@Dao
interface DiaryDao {
    companion object {
        private const val TAG = "DiaryDao"
    }
    @Query("SELECT * FROM diary_entries ORDER BY date DESC")
    fun getAllEntries(): LiveData<List<DiaryEntry>>

    @Query("SELECT * FROM diary_entries WHERE title LIKE '%' || :query || '%' ORDER BY date DESC")
    fun searchEntries(query: String): LiveData<List<DiaryEntry>>

    @Query("SELECT * FROM diary_entries WHERE id = :id")
    suspend fun getEntryById(id: Long): DiaryEntry?

    @Insert
    suspend fun insertEntry(entry: DiaryEntry): Long

    @Update
    suspend fun updateEntry(entry: DiaryEntry)

    @Delete
    suspend fun deleteEntry(entry: DiaryEntry)

    @Query("DELETE FROM diary_entries")
    suspend fun deleteAllEntries()
}