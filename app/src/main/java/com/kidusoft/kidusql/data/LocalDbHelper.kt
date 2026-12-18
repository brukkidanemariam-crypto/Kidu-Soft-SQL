package com.kidusoft.kidusql.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class LocalDbHelper(context: Context) : SQLiteOpenHelper(context, "kidusql_local.db", null, 1) {
    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """CREATE TABLE saved_connections (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                name TEXT,
                host TEXT,
                port TEXT,
                database_name TEXT,
                username TEXT,
                password_encrypted TEXT,
                is_active INTEGER
            )"""
        )
        db.execSQL(
            """CREATE TABLE query_history (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                query_text TEXT,
                status TEXT,
                created_at INTEGER
            )"""
        )
        db.execSQL(
            """CREATE TABLE app_settings (
                key TEXT PRIMARY KEY,
                value TEXT
            )"""
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS saved_connections")
        db.execSQL("DROP TABLE IF EXISTS query_history")
        db.execSQL("DROP TABLE IF EXISTS app_settings")
        onCreate(db)
    }

    fun logQuery(sql: String, status: String) {
        val cv = ContentValues().apply {
            put("query_text", sql)
            put("status", status)
            put("created_at", System.currentTimeMillis())
        }
        writableDatabase.insert("query_history", null, cv)
    }
}
