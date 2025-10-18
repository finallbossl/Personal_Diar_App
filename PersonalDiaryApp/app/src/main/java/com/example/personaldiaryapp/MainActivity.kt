package com.example.personaldiaryapp

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.personaldiaryapp.data.database.DiaryEntry
import com.example.personaldiaryapp.databinding.ActivityMainBinding
import com.example.personaldiaryapp.databinding.DialogAddEntryBinding
import com.example.personaldiaryapp.ui.main.DiaryAdapter
import com.example.personaldiaryapp.ui.main.MainViewModel
import com.example.personaldiaryapp.ui.settings.SettingsActivity
import com.example.personaldiaryapp.utils.PreferencesManager

class MainActivity : AppCompatActivity() {
    
    companion object {
        private const val TAG = "MainActivity"
    }
    
    private lateinit var binding: ActivityMainBinding
    private lateinit var viewModel: MainViewModel
    private lateinit var adapter: DiaryAdapter
    private lateinit var preferencesManager: PreferencesManager
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d(TAG, "MainActivity onCreate() - Activity created")
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        preferencesManager = PreferencesManager(this)
        applyTheme()
        
        Log.d(TAG, "Creating ViewModel - This will trigger Room Database initialization")
        viewModel = ViewModelProvider(this)[MainViewModel::class.java]
        
        setupRecyclerView()
        setupClickListeners()
        setupSearch()
        observeData()
        Log.d(TAG, "MainActivity onCreate() completed")
    }
    
    private fun applyTheme() {
        when (preferencesManager.themeMode) {
            PreferencesManager.THEME_DARK -> {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
            }
            else -> {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
            }
        }
    }
    
    private fun setupRecyclerView() {
        adapter = DiaryAdapter(
            onItemClick = { entry -> showEditDialog(entry) },
            onDeleteClick = { entry -> showDeleteConfirmation(entry) }
        )
        
        binding.recyclerView.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = this@MainActivity.adapter
        }
    }
    
    private fun setupClickListeners() {
        binding.fabAdd.setOnClickListener {
            showAddDialog()
        }
        
        binding.buttonAdd.setOnClickListener {
            showAddDialog()
        }
        
        binding.buttonSettings.setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }
    }
    
    private fun setupSearch() {
        binding.editSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                val query = s.toString().trim()
                if (query.isEmpty()) {
                    observeAllEntries()
                } else {
                    observeSearchResults(query)
                }
            }
        })
    }
    
    private fun observeData() {
        observeAllEntries()
    }
    
    private fun observeAllEntries() {
        Log.d(TAG, "Setting up observer for all entries")
        viewModel.allEntries.observe(this) { entries ->
            Log.d(TAG, "Received ${entries.size} entries from database")
            adapter.submitList(entries)
        }
    }
    
    private fun observeSearchResults(query: String) {
        Log.d(TAG, "Setting up observer for search results with query: $query")
        viewModel.searchEntries(query).observe(this) { entries ->
            Log.d(TAG, "Received ${entries.size} search results from database")
            adapter.submitList(entries)
        }
    }
    
    private fun showAddDialog() {
        val dialogBinding = DialogAddEntryBinding.inflate(layoutInflater)
        
        AlertDialog.Builder(this)
            .setTitle("Thêm ghi chú mới")
            .setView(dialogBinding.root)
            .setPositiveButton("Lưu") { _, _ ->
                val title = dialogBinding.editTitle.text.toString().trim()
                val content = dialogBinding.editContent.text.toString().trim()
                
                if (title.isNotEmpty() && content.isNotEmpty()) {
                    Log.d(TAG, "Adding new entry: $title")
                    viewModel.insertEntry(title, content)
                    Toast.makeText(this, "Đã thêm ghi chú", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this, "Vui lòng nhập đầy đủ thông tin", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Hủy", null)
            .show()
    }
    
    private fun showEditDialog(entry: DiaryEntry) {
        val dialogBinding = DialogAddEntryBinding.inflate(layoutInflater)
        dialogBinding.editTitle.setText(entry.title)
        dialogBinding.editContent.setText(entry.content)
        
        AlertDialog.Builder(this)
            .setTitle("Chỉnh sửa ghi chú")
            .setView(dialogBinding.root)
            .setPositiveButton("Cập nhật") { _, _ ->
                val title = dialogBinding.editTitle.text.toString().trim()
                val content = dialogBinding.editContent.text.toString().trim()
                
                if (title.isNotEmpty() && content.isNotEmpty()) {
                    Log.d(TAG, "Updating entry ID: ${entry.id}")
                    val updatedEntry = entry.copy(title = title, content = content)
                    viewModel.updateEntry(updatedEntry)
                    Toast.makeText(this, "Đã cập nhật ghi chú", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this, "Vui lòng nhập đầy đủ thông tin", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Hủy", null)
            .show()
    }
    
    private fun showDeleteConfirmation(entry: DiaryEntry) {
        AlertDialog.Builder(this)
            .setTitle("Xác nhận xóa")
            .setMessage("Bạn có chắc chắn muốn xóa ghi chú này?")
            .setPositiveButton("Xóa") { _, _ ->
                Log.d(TAG, "Deleting entry ID: ${entry.id}")
                viewModel.deleteEntry(entry)
                Toast.makeText(this, "Đã xóa ghi chú", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Hủy", null)
            .show()
    }
}