package ru.qurati.pipelines.activities

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import ru.qurati.pipelines.R
import ru.qurati.pipelines.adapters.*
import ru.qurati.pipelines.database.DatabaseHelper

class MainActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var dbHelper: DatabaseHelper

    private var currentTable = DatabaseHelper.TABLE_PIPELINES
    private var selectedPosition = -1
    private var selectedId = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        dbHelper = DatabaseHelper(this)
        recyclerView = findViewById(R.id.recyclerView)
        recyclerView.layoutManager = LinearLayoutManager(this)

        findViewById<Button>(R.id.btn_pipelines).setOnClickListener {
            currentTable = DatabaseHelper.TABLE_PIPELINES
            loadData()
        }

        findViewById<Button>(R.id.btn_sections).setOnClickListener {
            currentTable = DatabaseHelper.TABLE_SECTIONS
            loadData()
        }

        findViewById<Button>(R.id.btn_employees).setOnClickListener {
            currentTable = DatabaseHelper.TABLE_EMPLOYEES
            loadData()
        }

        findViewById<Button>(R.id.btn_add).setOnClickListener {
            val intent = Intent(this, AddEditActivity::class.java)
            intent.putExtra("ACTION", "ADD")
            intent.putExtra("TABLE", currentTable)
            startActivityForResult(intent, 1)
        }

        findViewById<Button>(R.id.btn_edit).setOnClickListener {
            if (selectedId == -1) {
                Toast.makeText(this, "Выберите запись", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val intent = Intent(this, AddEditActivity::class.java)
            intent.putExtra("ACTION", "EDIT")
            intent.putExtra("TABLE", currentTable)
            intent.putExtra("ITEM_ID", selectedId)  // Передаем реальный ID
            startActivityForResult(intent, 1)
        }

        findViewById<Button>(R.id.btn_delete).setOnClickListener {
            if (selectedId == -1) {
                Toast.makeText(this, "Выберите запись", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            when (currentTable) {
                DatabaseHelper.TABLE_PIPELINES -> dbHelper.deletePipeline(selectedId)
                DatabaseHelper.TABLE_SECTIONS -> dbHelper.deleteSection(selectedId)
                DatabaseHelper.TABLE_EMPLOYEES -> dbHelper.deleteEmployee(selectedId)
            }
            Toast.makeText(this, "Удалено!", Toast.LENGTH_SHORT).show()
            selectedId = -1
            selectedPosition = -1
            loadData()
        }

        loadData()
    }

    private fun loadData() {
        when (currentTable) {
            DatabaseHelper.TABLE_PIPELINES -> {
                val data = dbHelper.getAllPipelines()
                val adapter = PipelineAdapter(data) { position ->
                    selectedPosition = position
                    selectedId = data[position]["id"] as? Int ?: -1
                    Toast.makeText(this, "Выбрана магистраль", Toast.LENGTH_SHORT).show()
                }
                recyclerView.adapter = adapter
            }
            DatabaseHelper.TABLE_SECTIONS -> {
                val data = dbHelper.getAllSections()
                val adapter = SectionAdapter(data) { position ->
                    selectedPosition = position
                    selectedId = data[position]["id"] as? Int ?: -1
                    Toast.makeText(this, "Выбран участок", Toast.LENGTH_SHORT).show()
                }
                recyclerView.adapter = adapter
            }
            DatabaseHelper.TABLE_EMPLOYEES -> {
                val data = dbHelper.getAllEmployees()
                val adapter = EmployeeAdapter(data) { position ->
                    selectedPosition = position
                    selectedId = data[position]["id"] as? Int ?: -1
                    Toast.makeText(this, "Выбран сотрудник", Toast.LENGTH_SHORT).show()
                }
                recyclerView.adapter = adapter
            }
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 1 && resultCode == RESULT_OK) {
            selectedId = -1
            selectedPosition = -1
            loadData()
        }
    }
}