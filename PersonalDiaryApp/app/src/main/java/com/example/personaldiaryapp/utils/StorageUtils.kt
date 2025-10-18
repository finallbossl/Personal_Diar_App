package com.example.personaldiaryapp.utils

import android.content.Context
import android.os.Environment
import com.example.personaldiaryapp.data.database.DiaryEntry
import java.io.File
import java.io.FileWriter
import java.text.SimpleDateFormat
import java.util.*

object StorageUtils {
    
    // Internal Storage - Lưu một entry
    fun saveEntryToInternalStorage(context: Context, entry: DiaryEntry): Boolean {
        return try {
            val file = File(context.filesDir, "diary_entry_${entry.id}.txt")
            val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
            val content = """
                Tiêu đề: ${entry.title}
                Ngày: ${dateFormat.format(Date(entry.date))}
                
                Nội dung:
                ${entry.content}
            """.trimIndent()
            
            FileWriter(file).use { writer ->
                writer.write(content)
            }
            true
        } catch (e: Exception) {
            false
        }
    }
    
    // Internal Storage - Đọc file
    fun readEntryFromInternalStorage(context: Context, entryId: Long): String? {
        return try {
            val file = File(context.filesDir, "diary_entry_${entryId}.txt")
            if (file.exists()) {
                file.readText()
            } else null
        } catch (e: Exception) {
            null
        }
    }
    
    // External Storage - Xuất tất cả entries
    fun exportAllEntriesToExternalStorage(context: Context, entries: List<DiaryEntry>): Boolean {
        return try {
            val downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
            val file = File(downloadsDir, "diary_backup_${System.currentTimeMillis()}.txt")
            
            val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
            val content = StringBuilder("=== NHẬT KÝ CÁ NHÂN ===\n\n")
            
            entries.forEach { entry ->
                content.append("Tiêu đề: ${entry.title}\n")
                content.append("Ngày: ${dateFormat.format(Date(entry.date))}\n")
                content.append("Nội dung:\n${entry.content}\n")
                content.append("${"=".repeat(50)}\n\n")
            }
            
            FileWriter(file).use { writer ->
                writer.write(content.toString())
            }
            true
        } catch (e: Exception) {
            false
        }
    }
}