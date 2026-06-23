package ru.qurati.pipelines.activities

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import ru.qurati.pipelines.R
import ru.qurati.pipelines.database.DatabaseHelper

class RegisterActivity : AppCompatActivity() {

    private lateinit var dbHelper: DatabaseHelper
    private lateinit var etFullName: EditText
    private lateinit var etPosition: EditText
    private lateinit var etPhone: EditText
    private lateinit var etLogin: EditText
    private lateinit var etPassword: EditText
    private lateinit var etConfirmPassword: EditText
    private lateinit var btnRegister: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        dbHelper = DatabaseHelper(this)

        etFullName = findViewById(R.id.etFullName)
        etPosition = findViewById(R.id.etPosition)
        etPhone = findViewById(R.id.etPhone)
        etLogin = findViewById(R.id.etLogin)
        etPassword = findViewById(R.id.etPassword)
        etConfirmPassword = findViewById(R.id.etConfirmPassword)
        btnRegister = findViewById(R.id.btnRegister)

        btnRegister.setOnClickListener {
            val fullName = etFullName.text.toString().trim()
            val position = etPosition.text.toString().trim()
            val phone = etPhone.text.toString().trim()
            val login = etLogin.text.toString().trim()
            val password = etPassword.text.toString().trim()
            val confirmPassword = etConfirmPassword.text.toString().trim()

            if (fullName.isEmpty() || position.isEmpty() || login.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Заполните все обязательные поля!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (password != confirmPassword) {
                Toast.makeText(this, "Пароли не совпадают!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val employeeMap = mapOf(
                "fullName" to fullName,
                "position" to position,
                "phone" to phone,
                "login" to login,
                "password" to password
            )

            val result = dbHelper.insertEmployee(employeeMap)

            if (result != -1L) {
                Toast.makeText(this, "Регистрация успешна!", Toast.LENGTH_SHORT).show()
                finish()
            } else {
                Toast.makeText(this, "Ошибка регистрации. Логин может быть занят.", Toast.LENGTH_SHORT).show()
            }
        }
    }
}