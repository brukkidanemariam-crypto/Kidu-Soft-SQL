package com.kidusoft.kidusql.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.sql.Connection
import java.sql.DriverManager

class SqlServerClient {
    private var connection: Connection? = null

    suspend fun connect(host: String, port: String, dbName: String, user: String, pass: String): Result<String> =
        withContext(Dispatchers.IO) {
            try {
                Class.forName("net.sourceforge.jtds.jdbc.Driver")
                val url = "jdbc:jtds:sqlserver://$host:$port/$dbName"
                connection = DriverManager.getConnection(url, user, pass)
                Result.success("Connected to $host:$port/$dbName")
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    fun disconnect() {
        try {
            connection?.close()
        } catch (_: Exception) {}
        connection = null
    }

    suspend fun executeQuery(sql: String): String = withContext(Dispatchers.IO) {
        val conn = connection ?: return@withContext "Offline Simulation Mode: Command parsed successfully.
$sql"
        try {
            val stmt = conn.createStatement()
            val hasResultSet = stmt.execute(sql)
            if (hasResultSet) {
                val rs = stmt.resultSet
                val meta = rs.metaData
                val cols = meta.columnCount
                val sb = StringBuilder()
                for (i in 1..cols) {
                    sb.append(meta.getColumnName(i)).append(" | ")
                }
                sb.append("
").append("-".repeat(40)).append("
")
                var count = 0
                while (rs.next()) {
                    count++
                    for (i in 1..cols) {
                        sb.append(rs.getString(i) ?: "NULL").append(" | ")
                    }
                    sb.append("
")
                }
                sb.append("
($count row(s) affected)")
                sb.toString()
            } else {
                "Command(s) completed successfully. Rows affected: ${stmt.updateCount}"
            }
        } catch (e: Exception) {
            "SQL Error: ${e.message}"
        }
    }
}
