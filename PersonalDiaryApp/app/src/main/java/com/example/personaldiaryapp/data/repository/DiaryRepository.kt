package com.example.personaldiaryapp.data.repository

import android.util.Log
import androidx.lifecycle.LiveData
import com.example.personaldiaryapp.data.database.DiaryDao
import com.example.personaldiaryapp.data.database.DiaryEntry

class DiaryRepository(private val diaryDao: DiaryDao) {
    
    companion object {
        private const val TAG = "DiaryRepository"
    }
    
    fun getAllEntries(): LiveData<List<DiaryEntry>> {
        Log.d(TAG, "getAllEntries() called")
        return diaryDao.getAllEntries()
    }
    
    fun searchEntries(query: String): LiveData<List<DiaryEntry>> = diaryDao.searchEntries(query)
    
    suspend fun getEntryById(id: Long): DiaryEntry? = diaryDao.getEntryById(id)
    
    suspend fun insertEntry(entry: DiaryEntry): Long {
        Log.d(TAG, "insertEntry() called - Title: ${entry.title}")
        val result = diaryDao.insertEntry(entry)
        Log.d(TAG, "insertEntry() completed - ID: $result")
        return result
    }
    
    suspend fun updateEntry(entry: DiaryEntry) {
        Log.d(TAG, "updateEntry() called - ID: ${entry.id}, Title: ${entry.title}")
        diaryDao.updateEntry(entry)
        Log.d(TAG, "updateEntry() completed")
    }
    
    suspend fun deleteEntry(entry: DiaryEntry) {
        Log.d(TAG, "deleteEntry() called - ID: ${entry.id}, Title: ${entry.title}")
        diaryDao.deleteEntry(entry)
        Log.d(TAG, "deleteEntry() completed")
    }
    
    suspend fun deleteAllEntries() {
        Log.d(TAG, "deleteAllEntries() called")
        diaryDao.deleteAllEntries()
        Log.d(TAG, "deleteAllEntries() completed")
    }
}