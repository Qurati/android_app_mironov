package ru.qurati.pipelines.activities

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import ru.qurati.pipelines.R
import ru.qurati.pipelines.database.DatabaseHelper

class AddEditActivity : AppCompatActivity() {

    private lateinit var dbHelper: DatabaseHelper
    private lateinit var tvTitle: TextView

    private lateinit var etName: EditText
    private lateinit var etLength: EditText
    private lateinit var etDiameter: EditText
    private lateinit var etPressure: EditText
    private lateinit var etStatus: EditText

    private lateinit var etPipelineId: EditText
    private lateinit var etStartPoint: EditText
    private lateinit var etEndPoint: EditText
    private lateinit var etCoatingType: EditText
    private lateinit var etInspectionDate: EditText

    private lateinit var etFullName: EditText
    private lateinit var etPosition: EditText
    private lateinit var etPhone: EditText
    private lateinit var etLogin: EditText
    private lateinit var etPassword: EditText

    private var action = ""
    private var table = ""
    private var itemId = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_edit)

        dbHelper = DatabaseHelper(this)

        tvTitle = findViewById(R.id.tvTitle)

        etName = findViewById(R.id.et_name)
        etLength = findViewById(R.id.et_length)
        etDiameter = findViewById(R.id.et_diameter)
        etPressure = findViewById(R.id.et_pressure)
        etStatus = findViewById(R.id.et_status)

        etPipelineId = findViewById(R.id.et_pipeline_id)
        etStartPoint = findViewById(R.id.et_start_point)
        etEndPoint = findViewById(R.id.et_end_point)
        etCoatingType = findViewById(R.id.et_coating_type)
        etInspectionDate = findViewById(R.id.et_inspection_date)

        etFullName = findViewById(R.id.et_full_name)
        etPosition = findViewById(R.id.et_position)
        etPhone = findViewById(R.id.et_phone)
        etLogin = findViewById(R.id.et_login)
        etPassword = findViewById(R.id.et_password)

        action = intent.getStringExtra("ACTION") ?: "ADD"
        table = intent.getStringExtra("TABLE") ?: DatabaseHelper.TABLE_PIPELINES
        itemId = intent.getIntExtra("ITEM_ID", 0)

        hideAllFields()

        when (table) {
            DatabaseHelper.TABLE_PIPELINES -> {
                tvTitle.text = if (action == "EDIT") "Редактирование магистрали" else "Добавление магистрали"
                showPipelineFields()
                if (action == "EDIT") loadPipelineData()
            }
            DatabaseHelper.TABLE_SECTIONS -> {
                tvTitle.text = if (action == "EDIT") "Редактирование участка" else "Добавление участка"
                showSectionFields()
                if (action == "EDIT") loadSectionData()
            }
            DatabaseHelper.TABLE_EMPLOYEES -> {
                tvTitle.text = if (action == "EDIT") "Редактирование сотрудника" else "Добавление сотрудника"
                showEmployeeFields()
                if (action == "EDIT") loadEmployeeData()
            }
        }

        findViewById<Button>(R.id.btn_save).setOnClickListener { save() }
        findViewById<Button>(R.id.btn_cancel).setOnClickListener { finish() }
    }

    private fun hideAllFields() {
        val views = listOf(
            etName, etLength, etDiameter, etPressure, etStatus,
            etPipelineId, etStartPoint, etEndPoint, etCoatingType, etInspectionDate,
            etFullName, etPosition, etPhone, etLogin, etPassword
        )
        views.forEach { it.visibility = android.view.View.GONE }
    }

    private fun showPipelineFields() {
        listOf(etName, etLength, etDiameter, etPressure, etStatus).forEach {
            it.visibility = android.view.View.VISIBLE
        }
    }

    private fun showSectionFields() {
        etPipelineId.visibility = android.view.View.GONE

        listOf(etStartPoint, etEndPoint, etCoatingType, etInspectionDate).forEach {
            it.visibility = android.view.View.VISIBLE
        }
    }

    private fun showEmployeeFields() {
        listOf(etFullName, etPosition, etPhone, etLogin, etPassword).forEach {
            it.visibility = android.view.View.VISIBLE
        }
    }

    private fun loadPipelineData() {
        val data = dbHelper.getAllPipelines()
        val item = data.find { it["id"] == itemId }

        if (item != null) {
            etName.setText(item["name"] as? String ?: "")
            etLength.setText((item["length"] as? Double)?.toString() ?: "")
            etDiameter.setText((item["diameter"] as? Int)?.toString() ?: "")
            etPressure.setText((item["pressure"] as? Double)?.toString() ?: "")
            etStatus.setText(item["status"] as? String ?: "")
        } else {
            Toast.makeText(this, "Данные не найдены", Toast.LENGTH_SHORT).show()
        }
    }

    private fun loadSectionData() {
        val data = dbHelper.getAllSections()
        val item = data.find { it["id"] == itemId }

        if (item != null) {
            etStartPoint.setText(item["startPoint"] as? String ?: "")
            etEndPoint.setText(item["endPoint"] as? String ?: "")
            etCoatingType.setText(item["coatingType"] as? String ?: "")
            etInspectionDate.setText(item["lastInspectionDate"] as? String ?: "")
        } else {
            Toast.makeText(this, "Данные не найдены", Toast.LENGTH_SHORT).show()
        }
    }

    private fun loadEmployeeData() {
        val data = dbHelper.getAllEmployees()
        val item = data.find { it["id"] == itemId }

        if (item != null) {
            etFullName.setText(item["fullName"] as? String ?: "")
            etPosition.setText(item["position"] as? String ?: "")
            etPhone.setText(item["phone"] as? String ?: "")
            etLogin.setText(item["login"] as? String ?: "")
            etPassword.setText(item["password"] as? String ?: "")
        } else {
            Toast.makeText(this, "Данные не найдены", Toast.LENGTH_SHORT).show()
        }
    }

    private fun save() {
        when (table) {
            DatabaseHelper.TABLE_PIPELINES -> savePipeline()
            DatabaseHelper.TABLE_SECTIONS -> saveSection()
            DatabaseHelper.TABLE_EMPLOYEES -> saveEmployee()
        }
    }

    private fun savePipeline() {
        val name = etName.text.toString().trim()
        val length = etLength.text.toString().trim().toDoubleOrNull()
        val diameter = etDiameter.text.toString().trim().toIntOrNull()
        val pressure = etPressure.text.toString().trim().toDoubleOrNull()
        val status = etStatus.text.toString().trim()

        if (name.isEmpty() || length == null || diameter == null || pressure == null) {
            Toast.makeText(this, "Заполните все поля!", Toast.LENGTH_SHORT).show()
            return
        }

        val map = mapOf(
            "name" to name,
            "length" to length,
            "diameter" to diameter,
            "pressure" to pressure,
            "status" to if (status.isEmpty()) "Active" else status
        )

        val result = if (action == "EDIT") {
            dbHelper.updatePipeline(itemId, map)
        } else {
            dbHelper.insertPipeline(map).toInt()
        }

        if (result > 0) {
            Toast.makeText(this, "Сохранено!", Toast.LENGTH_SHORT).show()
            setResult(RESULT_OK)
            finish()
        } else {
            Toast.makeText(this, "Ошибка сохранения!", Toast.LENGTH_SHORT).show()
        }
    }

    private fun saveSection() {
        val startPoint = etStartPoint.text.toString().trim()
        val endPoint = etEndPoint.text.toString().trim()
        val coatingType = etCoatingType.text.toString().trim()
        val inspectionDate = etInspectionDate.text.toString().trim()

        if (startPoint.isEmpty() || endPoint.isEmpty()) {
            Toast.makeText(this, "Заполните начальную и конечную точки!", Toast.LENGTH_SHORT).show()
            return
        }

        val map = mapOf(
            "pipelineId" to 1,
            "startPoint" to startPoint,
            "endPoint" to endPoint,
            "coatingType" to coatingType,
            "lastInspectionDate" to inspectionDate
        )

        val result = if (action == "EDIT") {
            dbHelper.updateSection(itemId, map)
        } else {
            dbHelper.insertSection(map).toInt()
        }

        if (result > 0) {
            Toast.makeText(this, "Сохранено!", Toast.LENGTH_SHORT).show()
            setResult(RESULT_OK)
            finish()
        } else {
            Toast.makeText(this, "Ошибка сохранения!", Toast.LENGTH_SHORT).show()
        }
    }

    private fun saveEmployee() {
        val fullName = etFullName.text.toString().trim()
        val position = etPosition.text.toString().trim()
        val phone = etPhone.text.toString().trim()
        val login = etLogin.text.toString().trim()
        val password = etPassword.text.toString().trim()

        if (fullName.isEmpty() || position.isEmpty() || login.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Заполните все поля!", Toast.LENGTH_SHORT).show()
            return
        }

        val map = mapOf(
            "fullName" to fullName,
            "position" to position,
            "phone" to phone,
            "login" to login,
            "password" to password
        )

        val result = if (action == "EDIT") {
            dbHelper.updateEmployee(itemId, map)
        } else {
            dbHelper.insertEmployee(map).toInt()
        }

        if (result > 0) {
            Toast.makeText(this, "Сохранено!", Toast.LENGTH_SHORT).show()
            setResult(RESULT_OK)
            finish()
        } else {
            Toast.makeText(this, "Ошибка сохранения! Логин может быть занят.", Toast.LENGTH_SHORT).show()
        }
    }
}