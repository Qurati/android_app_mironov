package ru.qurati.pipelines.database

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DatabaseHelper(context: Context) : SQLiteOpenHelper(
    context, DATABASE_NAME, null, DATABASE_VERSION
) {

    companion object {
        private const val DATABASE_NAME = "gas_pipelines.db"
        private const val DATABASE_VERSION = 1

        const val TABLE_PIPELINES = "pipelines"
        const val TABLE_SECTIONS = "sections"
        const val TABLE_EMPLOYEES = "employees"

        const val COLUMN_ID = "id"
        const val COLUMN_NAME = "name"
        const val COLUMN_LENGTH = "length"
        const val COLUMN_DIAMETER = "diameter"
        const val COLUMN_PRESSURE = "pressure"
        const val COLUMN_STATUS = "status"
        const val COLUMN_PIPELINE_ID = "pipeline_id"
        const val COLUMN_START_POINT = "start_point"
        const val COLUMN_END_POINT = "end_point"
        const val COLUMN_COATING_TYPE = "coating_type"
        const val COLUMN_LAST_INSPECTION = "last_inspection_date"
        const val COLUMN_FULL_NAME = "full_name"
        const val COLUMN_POSITION = "position"
        const val COLUMN_PHONE = "phone"
        const val COLUMN_LOGIN = "login"
        const val COLUMN_PASSWORD = "password"
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("""
            CREATE TABLE $TABLE_PIPELINES (
                $COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_NAME TEXT NOT NULL,
                $COLUMN_LENGTH REAL NOT NULL,
                $COLUMN_DIAMETER INTEGER NOT NULL,
                $COLUMN_PRESSURE REAL,
                $COLUMN_STATUS TEXT DEFAULT 'Active'
            )
        """.trimIndent())

        db.execSQL("""
            CREATE TABLE $TABLE_SECTIONS (
                $COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_PIPELINE_ID INTEGER NOT NULL,
                $COLUMN_START_POINT TEXT NOT NULL,
                $COLUMN_END_POINT TEXT NOT NULL,
                $COLUMN_COATING_TYPE TEXT,
                $COLUMN_LAST_INSPECTION TEXT,
                FOREIGN KEY ($COLUMN_PIPELINE_ID) REFERENCES $TABLE_PIPELINES($COLUMN_ID) ON DELETE CASCADE
            )
        """.trimIndent())

        db.execSQL("""
            CREATE TABLE $TABLE_EMPLOYEES (
                $COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_FULL_NAME TEXT NOT NULL,
                $COLUMN_POSITION TEXT NOT NULL,
                $COLUMN_PHONE TEXT,
                $COLUMN_LOGIN TEXT UNIQUE NOT NULL,
                $COLUMN_PASSWORD TEXT NOT NULL
            )
        """.trimIndent())

        val values = ContentValues().apply {
            put(COLUMN_FULL_NAME, "Admin")
            put(COLUMN_POSITION, "Admin")
            put(COLUMN_PHONE, "000")
            put(COLUMN_LOGIN, "admin")
            put(COLUMN_PASSWORD, "admin123")
        }
        db.insert(TABLE_EMPLOYEES, null, values)

        val pipelineValues = ContentValues().apply {
            put(COLUMN_NAME, "Тестовая магистраль")
            put(COLUMN_LENGTH, 100.0)
            put(COLUMN_DIAMETER, 1000)
            put(COLUMN_PRESSURE, 5.0)
            put(COLUMN_STATUS, "Active")
        }
        val pipelineId = db.insert(TABLE_PIPELINES, null, pipelineValues)

        val sectionValues = ContentValues().apply {
            put(COLUMN_PIPELINE_ID, pipelineId)
            put(COLUMN_START_POINT, "Точка А")
            put(COLUMN_END_POINT, "Точка Б")
            put(COLUMN_COATING_TYPE, "Полиэтилен")
            put(COLUMN_LAST_INSPECTION, "2026-06-24")
        }
        db.insert(TABLE_SECTIONS, null, sectionValues)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_PIPELINES")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_SECTIONS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_EMPLOYEES")
        onCreate(db)
    }

    fun checkLogin(login: String, password: String): Boolean {
        val db = readableDatabase
        val cursor = db.query(
            TABLE_EMPLOYEES,
            arrayOf(COLUMN_ID),
            "$COLUMN_LOGIN = ? AND $COLUMN_PASSWORD = ?",
            arrayOf(login, password),
            null, null, null
        )
        val result = cursor.count > 0
        cursor.close()
        return result
    }

    fun getAllPipelines(): List<Map<String, Any>> {
        val list = mutableListOf<Map<String, Any>>()
        val db = readableDatabase
        val cursor = db.query(TABLE_PIPELINES, null, null, null, null, null, null)
        while (cursor.moveToNext()) {
            val map = mutableMapOf<String, Any>()
            map["id"] = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID))
            map["name"] = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NAME))
            map["length"] = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_LENGTH))
            map["diameter"] = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_DIAMETER))
            map["pressure"] = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_PRESSURE))
            map["status"] = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_STATUS))
            list.add(map)
        }
        cursor.close()
        return list
    }

    fun insertPipeline(map: Map<String, Any>): Long {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_NAME, map["name"] as String)
            put(COLUMN_LENGTH, map["length"] as Double)
            put(COLUMN_DIAMETER, map["diameter"] as Int)
            put(COLUMN_PRESSURE, map["pressure"] as Double)
            put(COLUMN_STATUS, map["status"] as String)
        }
        return db.insert(TABLE_PIPELINES, null, values)
    }

    fun updatePipeline(id: Int, map: Map<String, Any>): Int {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_NAME, map["name"] as String)
            put(COLUMN_LENGTH, map["length"] as Double)
            put(COLUMN_DIAMETER, map["diameter"] as Int)
            put(COLUMN_PRESSURE, map["pressure"] as Double)
            put(COLUMN_STATUS, map["status"] as String)
        }
        return db.update(TABLE_PIPELINES, values, "$COLUMN_ID = ?", arrayOf(id.toString()))
    }

    fun deletePipeline(id: Int): Int {
        val db = writableDatabase
        return db.delete(TABLE_PIPELINES, "$COLUMN_ID = ?", arrayOf(id.toString()))
    }

    fun getAllSections(): List<Map<String, Any>> {
        val list = mutableListOf<Map<String, Any>>()
        val db = readableDatabase
        val cursor = db.query(TABLE_SECTIONS, null, null, null, null, null, null)
        while (cursor.moveToNext()) {
            val map = mutableMapOf<String, Any>()
            map["id"] = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID))
            map["pipelineId"] = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_PIPELINE_ID))
            map["startPoint"] = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_START_POINT))
            map["endPoint"] = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_END_POINT))
            map["coatingType"] = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_COATING_TYPE))
            map["lastInspectionDate"] = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_LAST_INSPECTION))
            list.add(map)
        }
        cursor.close()
        return list
    }

    fun insertSection(map: Map<String, Any>): Long {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_PIPELINE_ID, map["pipelineId"] as Int)
            put(COLUMN_START_POINT, map["startPoint"] as String)
            put(COLUMN_END_POINT, map["endPoint"] as String)
            put(COLUMN_COATING_TYPE, map["coatingType"] as String)
            put(COLUMN_LAST_INSPECTION, map["lastInspectionDate"] as String)
        }
        return db.insert(TABLE_SECTIONS, null, values)
    }

    fun updateSection(id: Int, map: Map<String, Any>): Int {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_PIPELINE_ID, map["pipelineId"] as Int)
            put(COLUMN_START_POINT, map["startPoint"] as String)
            put(COLUMN_END_POINT, map["endPoint"] as String)
            put(COLUMN_COATING_TYPE, map["coatingType"] as String)
            put(COLUMN_LAST_INSPECTION, map["lastInspectionDate"] as String)
        }
        return db.update(TABLE_SECTIONS, values, "$COLUMN_ID = ?", arrayOf(id.toString()))
    }

    fun deleteSection(id: Int): Int {
        val db = writableDatabase
        return db.delete(TABLE_SECTIONS, "$COLUMN_ID = ?", arrayOf(id.toString()))
    }

    fun getAllEmployees(): List<Map<String, Any>> {
        val list = mutableListOf<Map<String, Any>>()
        val db = readableDatabase
        val cursor = db.query(TABLE_EMPLOYEES, null, null, null, null, null, null)
        while (cursor.moveToNext()) {
            val map = mutableMapOf<String, Any>()
            map["id"] = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID))
            map["fullName"] = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_FULL_NAME))
            map["position"] = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_POSITION))
            map["phone"] = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PHONE))
            map["login"] = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_LOGIN))
            map["password"] = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PASSWORD))
            list.add(map)
        }
        cursor.close()
        return list
    }

    fun insertEmployee(map: Map<String, Any>): Long {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_FULL_NAME, map["fullName"] as String)
            put(COLUMN_POSITION, map["position"] as String)
            put(COLUMN_PHONE, map["phone"] as String)
            put(COLUMN_LOGIN, map["login"] as String)
            put(COLUMN_PASSWORD, map["password"] as String)
        }
        return db.insert(TABLE_EMPLOYEES, null, values)
    }

    fun updateEmployee(id: Int, map: Map<String, Any>): Int {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_FULL_NAME, map["fullName"] as String)
            put(COLUMN_POSITION, map["position"] as String)
            put(COLUMN_PHONE, map["phone"] as String)
            put(COLUMN_LOGIN, map["login"] as String)
            put(COLUMN_PASSWORD, map["password"] as String)
        }
        return db.update(TABLE_EMPLOYEES, values, "$COLUMN_ID = ?", arrayOf(id.toString()))
    }

    fun deleteEmployee(id: Int): Int {
        val db = writableDatabase
        return db.delete(TABLE_EMPLOYEES, "$COLUMN_ID = ?", arrayOf(id.toString()))
    }
}