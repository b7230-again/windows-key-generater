package com.example.notebookapp

import android.os.Bundle
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import java.io.File

class EditorActivity : AppCompatActivity() {

    private lateinit var editText: EditText
    private var currentFile: File? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_editor)

        editText = findViewById(R.id.editText)

        val filePath = intent.getStringExtra("FILE_PATH")
        
        if (filePath != null) {
            currentFile = File(filePath)
            loadFile(currentFile!!)
        }

        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = currentFile?.name ?: "Новый файл"
    }

    private fun loadFile(file: File) {
        if (file.exists()) {
            editText.setText(file.readText())
        }
    }

    private fun saveFile(file: File, content: String) {
        try {
            file.writeText(content)
            Toast.makeText(this, "Файл сохранен", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            Toast.makeText(this, "Ошибка сохранения: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onBackPressed() {
        val content = editText.text.toString()
        
        if (currentFile != null && currentFile!!.exists()) {
            if (content != currentFile!!.readText()) {
                showSaveDialog()
            } else {
                super.onBackPressed()
            }
        } else if (content.isNotEmpty()) {
            showSaveDialog()
        } else {
            super.onBackPressed()
        }
    }

    private fun showSaveDialog() {
        AlertDialog.Builder(this)
            .setTitle("Сохранить изменения")
            .setMessage("Хотите сохранить изменения перед выходом?")
            .setPositiveButton("Сохранить") { _, _ ->
                saveCurrentFile()
                finish()
            }
            .setNegativeButton("Отмена") { _, _ ->
                finish()
            }
            .setNeutralButton("Не сохранять") { _, _ ->
                finish()
            }
            .show()
    }

    private fun saveCurrentFile() {
        val content = editText.text.toString()
        if (currentFile != null) {
            saveFile(currentFile!!, content)
        } else {
            // Если файл новый, создаем диалог для имени файла
            showNewFileDialog(content)
        }
    }

    private fun showNewFileDialog(content: String) {
        val input = EditText(this)
        input.hint = "Введите имя файла"
        
        AlertDialog.Builder(this)
            .setTitle("Новый файл")
            .setMessage("Введите имя для нового файла:")
            .setView(input)
            .setPositiveButton("Создать") { _, _ ->
                val fileName = input.text.toString().trim()
                if (fileName.isNotEmpty()) {
                    val newFile = File(filesDir, fileName)
                    if (newFile.exists()) {
                        Toast.makeText(this, "Файл с таким именем уже существует", Toast.LENGTH_SHORT).show()
                    } else {
                        saveFile(newFile, content)
                        currentFile = newFile
                        supportActionBar?.title = fileName
                    }
                } else {
                    Toast.makeText(this, "Имя файла не может быть пустым", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Отмена", null)
            .show()
    }
}
