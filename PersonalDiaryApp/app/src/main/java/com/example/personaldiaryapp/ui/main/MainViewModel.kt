package com.example.personaldiaryapp.ui.main

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.personaldiaryapp.data.database.DiaryDatabase
import com.example.personaldiaryapp.data.database.DiaryEntry
import com.example.personaldiaryapp.data.repository.DiaryRepository
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {
    
    companion object {
        private const val TAG = "MainViewModel"
    }
    
    private val repository: DiaryRepository
    private val _searchQuery = MutableLiveData<String>()
    
    val allEntries: LiveData<List<DiaryEntry>>
    val searchResults: LiveData<List<DiaryEntry>>
    
    init {
        Log.d(TAG, "MainViewModel init() - Initializing ViewModel")
        val database = DiaryDatabase.getDatabase(application)
        val diaryDao = database.diaryDao()
        repository = DiaryRepository(diaryDao)
        allEntries = repository.getAllEntries()
        searchResults = repository.searchEntries("")
        Log.d(TAG, "MainViewModel init() completed")
    }
    
    fun insertEntry(title: String, content: String) = viewModelScope.launch {
        Log.d(TAG, "insertEntry() called from ViewModel")
        val entry = DiaryEntry(title = title, content = content)
        repository.insertEntry(entry)
    }
    
    fun updateEntry(entry: DiaryEntry) = viewModelScope.launch {
        Log.d(TAG, "updateEntry() called from ViewModel")
        repository.updateEntry(entry)
    }
    
    fun deleteEntry(entry: DiaryEntry) = viewModelScope.launch {
        Log.d(TAG, "deleteEntry() called from ViewModel")
        repository.deleteEntry(entry)
    }
    
    fun searchEntries(query: String): LiveData<List<DiaryEntry>> {
        Log.d(TAG, "searchEntries() called with query: $query")
        return repository.searchEntries(query)
    }
    
    fun deleteAllEntries() = viewModelScope.launch {
        Log.d(TAG, "deleteAllEntries() called from ViewModel")
        repository.deleteAllEntries()
    }
    
    override fun onCleared() {
        super.onCleared()
        Log.d(TAG, "MainViewModel onCleared() - ViewModel is being destroyed")
    }
}