package com.example.personaldiaryapp.ui.settings

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModelProvider
import com.example.personaldiaryapp.databinding.ActivitySettingsBinding
import com.example.personaldiaryapp.ui.main.MainViewModel
import com.example.personaldiaryapp.utils.PreferencesManager
import com.example.personaldiaryapp.utils.StorageUtils

class SettingsActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivitySettingsBinding
    private lateinit var preferencesManager: PreferencesManager
    private lateinit var viewModel: MainViewModel
    
    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            exportToExternalStorage()
        } else {
            Toast.makeText(this, "Cần quyền truy cập để xuất file", Toast.LENGTH_SHORT).show()
        }
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        preferencesManager = PreferencesManager(this)
        viewModel = ViewModelProvider(this)[MainViewModel::class.java]
        
        // Observe data once
        viewModel.allEntries.observe(this) { /* Data is cached in LiveData */ }
        
        setupUI()
        setupClickListeners()
    }
    
    private fun setupUI() {
        // Theme settings
        when (preferencesManager.themeMode) {
            PreferencesManager.THEME_LIGHT -> binding.radioLight.isChecked = true
            PreferencesManager.THEME_DARK -> binding.radioDark.isChecked = true
        }
        
        // Font size settings
        when (preferencesManager.fontSize) {
            PreferencesManager.FONT_SIZE_SMALL -> binding.radioSmall.isChecked = true
            PreferencesManager.FONT_SIZE_MEDIUM -> binding.radioMedium.isChecked = true
            PreferencesManager.FONT_SIZE_LARGE -> binding.radioLarge.isChecked = true
        }
    }
    
    private fun setupClickListeners() {
        binding.radioGroupTheme.setOnCheckedChangeListener { _, checkedId ->
            when (checkedId) {
                binding.radioLight.id -> {
                    preferencesManager.themeMode = PreferencesManager.THEME_LIGHT
                    AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
                }
                binding.radioDark.id -> {
                    preferencesManager.themeMode = PreferencesManager.THEME_DARK
                    AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
                }
            }
        }
        
        binding.radioGroupFontSize.setOnCheckedChangeListener { _, checkedId ->
            when (checkedId) {
                binding.radioSmall.id -> preferencesManager.fontSize = PreferencesManager.FONT_SIZE_SMALL
                binding.radioMedium.id -> preferencesManager.fontSize = PreferencesManager.FONT_SIZE_MEDIUM
                binding.radioLarge.id -> preferencesManager.fontSize = PreferencesManager.FONT_SIZE_LARGE
            }
        }
        
        binding.buttonExportInternal.setOnClickListener {
            exportToInternalStorage()
        }
        
        binding.buttonExportExternal.setOnClickListener {
            checkPermissionAndExport()
        }
        
        binding.buttonViewInternal.setOnClickListener {
            viewInternalFile()
        }
    }
    
    private fun exportToInternalStorage() {
        viewModel.allEntries.value?.let { entries ->
            if (entries.isNotEmpty()) {
                val firstEntry = entries.first()
                val success = StorageUtils.saveEntryToInternalStorage(this, firstEntry)
                val message = if (success) "Đã lưu vào bộ nhớ trong" else "Lỗi khi lưu file"
                Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "Không có ghi chú để xuất", Toast.LENGTH_SHORT).show()
            }
        } ?: Toast.makeText(this, "Không có ghi chú để xuất", Toast.LENGTH_SHORT).show()
    }
    
    private fun checkPermissionAndExport() {
        when {
            ContextCompat.checkSelfPermission(
                this, Manifest.permission.WRITE_EXTERNAL_STORAGE
            ) == PackageManager.PERMISSION_GRANTED -> {
                exportToExternalStorage()
            }
            else -> {
                requestPermissionLauncher.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE)
            }
        }
    }
    
    private fun exportToExternalStorage() {
        viewModel.allEntries.value?.let { entries ->
            val success = StorageUtils.exportAllEntriesToExternalStorage(this, entries)
            val message = if (success) "Đã xuất vào thư mục Downloads" else "Lỗi khi xuất file"
            Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
        } ?: Toast.makeText(this, "Không có ghi chú để xuất", Toast.LENGTH_SHORT).show()
    }
    
    private fun viewInternalFile() {
        viewModel.allEntries.value?.let { entries ->
            if (entries.isNotEmpty()) {
                val firstEntry = entries.first()
                val content = StorageUtils.readEntryFromInternalStorage(this, firstEntry.id)
                if (content != null) {
                    Toast.makeText(this, "File đã được đọc thành công", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this, "Không tìm thấy file", Toast.LENGTH_SHORT).show()
                }
            } else {
                Toast.makeText(this, "Không có ghi chú để xem", Toast.LENGTH_SHORT).show()
            }
        } ?: Toast.makeText(this, "Không có ghi chú để xem", Toast.LENGTH_SHORT).show()
    }
}