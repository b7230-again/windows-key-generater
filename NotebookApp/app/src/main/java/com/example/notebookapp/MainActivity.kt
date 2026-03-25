package com.example.notebookapp

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import java.io.File

class MainActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var fabAddFile: FloatingActionButton
    private lateinit var fileAdapter: FileAdapter
    private val filesList = mutableListOf<File>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        recyclerView = findViewById(R.id.filesRecyclerView)
        fabAddFile = findViewById(R.id.fabAddFile)

        setupRecyclerView()
        loadFiles()

        fabAddFile.setOnClickListener {
            createNewFile()
        }
    }

    private fun setupRecyclerView() {
        fileAdapter = FileAdapter(this, filesList) { file ->
            openFile(file)
        }
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = fileAdapter
    }

    private fun loadFiles() {
        filesList.clear()
        val filesDir = filesDir
        if (filesDir.exists()) {
            val files = filesDir.listFiles()?.filter { it.isFile } ?: emptyList()
            filesList.addAll(files.sortedByDescending { it.lastModified() })
        }
        fileAdapter.notifyDataSetChanged()

        if (filesList.isEmpty()) {
            Toast.makeText(this, "Нет файлов. Создайте новый!", Toast.LENGTH_SHORT).show()
        }
    }

    private fun createNewFile() {
        val input = android.widget.EditText(this)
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
                        openEditor(null)
                    }
                } else {
                    Toast.makeText(this, "Имя файла не может быть пустым", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Отмена", null)
            .show()
    }

    private fun openFile(file: File) {
        openEditor(file.absolutePath)
    }

    private fun openEditor(filePath: String?) {
        val intent = Intent(this, EditorActivity::class.java)
        if (filePath != null) {
            intent.putExtra("FILE_PATH", filePath)
        }
        startActivity(intent)
    }

    override fun onResume() {
        super.onResume()
        loadFiles()
    }
}
