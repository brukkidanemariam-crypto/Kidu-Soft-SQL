package com.kidusoft.kidusql

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Bundle
import android.os.Environment
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.view.GravityCompat
import com.kidusoft.kidusql.data.LocalDbHelper
import com.kidusoft.kidusql.data.SampleQueries
import com.kidusoft.kidusql.data.SqlServerClient
import com.kidusoft.kidusql.databinding.ActivityMainBinding
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.io.File

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var dbHelper: LocalDbHelper
    private val sqlClient = SqlServerClient()
    private var isDarkMode = true
    private val databases = listOf("ICT", "COLLEGE", "CUST", "HOSPITAL")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        dbHelper = LocalDbHelper(this)

        binding.lvDatabases.adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, databases)
        binding.lvDatabases.setOnItemClickListener { _, _, position, _ ->
            val selectedDb = databases[position]
            binding.etSqlEditor.setText("USE $selectedDb;
SELECT * FROM LECTURE;")
            binding.drawerLayout.closeDrawer(GravityCompat.START)
            toast("Selected DB: $selectedDb")
        }

        binding.etSqlEditor.setText(SampleQueries.all[1].sql)

        binding.btnMenu.setOnClickListener {
            binding.drawerLayout.openDrawer(GravityCompat.START)
        }

        binding.btnThemeToggle.setOnClickListener {
            isDarkMode = !isDarkMode
            AppCompatDelegate.setDefaultNightMode(
                if (isDarkMode) AppCompatDelegate.MODE_NIGHT_YES else AppCompatDelegate.MODE_NIGHT_NO
            )
            binding.btnThemeToggle.text = if (isDarkMode) "☀" else "🌙"
        }

        binding.btnConnectStatus.setOnClickListener { showConnectDialog() }
        binding.btnDisconnectDrawer.setOnClickListener {
            sqlClient.disconnect()
            binding.btnConnectStatus.text = "Connect"
            binding.tvOutput.text = "Disconnected from SQL Server."
            binding.drawerLayout.closeDrawer(GravityCompat.START)
        }

        binding.btnNewQuery.setOnClickListener {
            binding.etSqlEditor.setText("")
            binding.tvOutput.text = "New query workspace ready."
        }

        binding.btnSampleQueries.setOnClickListener { showSampleQueriesDialog() }
        binding.btnRelations.setOnClickListener { showRelationDialog() }

        binding.btnRunQuery.setOnClickListener { runQuery() }
        binding.btnCopy.setOnClickListener { copyEditorText() }
        binding.btnPaste.setOnClickListener { pasteToEditor() }
        binding.btnClear.setOnClickListener { binding.etSqlEditor.setText("") }

        binding.btnSaveSql.setOnClickListener { saveToFile("KiduSQL_Query.sql", binding.etSqlEditor.text.toString()) }
        binding.btnExportCsv.setOnClickListener { saveToFile("KiduSQL_Output.csv", binding.tvOutput.text.toString()) }
        binding.btnExportWord.setOnClickListener {
            val docContent = "KiduSQL Mobile Export (Kidu Soft)

QUERY:
${binding.etSqlEditor.text}

OUTPUT:
${binding.tvOutput.text}"
            saveToFile("KiduSQL_Export.doc", docContent)
        }
    }

    private fun runQuery() {
        val sql = binding.etSqlEditor.text.toString().trim()
        if (sql.isEmpty()) {
            toast("Write a SQL query first.")
            return
        }
        CoroutineScope(Dispatchers.Main).launch {
            val result = sqlClient.executeQuery(sql)
            binding.tvOutput.text = result
            dbHelper.logQuery(sql, "OK")
        }
    }

    private fun showConnectDialog() {
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(40, 20, 40, 10)
        }
        val etHost = EditText(this).apply { hint = "Host / IP"; setText("192.168.1.5") }
        val etPort = EditText(this).apply { hint = "Port"; setText("1433") }
        val etDb = EditText(this).apply { hint = "Database"; setText("ICT") }
        val etUser = EditText(this).apply { hint = "Username"; setText("sa") }
        val etPass = EditText(this).apply { hint = "Password"; setText("123") }
        listOf(etHost, etPort, etDb, etUser, etPass).forEach { layout.addView(it) }

        AlertDialog.Builder(this)
            .setTitle("Connect to SQL Server")
            .setView(layout)
            .setPositiveButton("Connect") { _, _ ->
                CoroutineScope(Dispatchers.Main).launch {
                    val res = sqlClient.connect(
                        etHost.text.toString(),
                        etPort.text.toString(),
                        etDb.text.toString(),
                        etUser.text.toString(),
                        etPass.text.toString()
                    )
                    res.onSuccess {
                        binding.btnConnectStatus.text = "Connected"
                        binding.tvDrawerServer.text = it
                        binding.tvOutput.text = it
                    }.onFailure {
                        binding.tvOutput.text = "Connection failed (Offline Simulation active): ${it.message}"
                    }
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showSampleQueriesDialog() {
        val titles = SampleQueries.all.map { it.title }.toTypedArray()
        AlertDialog.Builder(this)
            .setTitle("Sample Queries Library")
            .setItems(titles) { _, which ->
                binding.etSqlEditor.setText(SampleQueries.all[which].sql)
            }
            .show()
    }

    private fun showRelationDialog() {
        val sql = """ALTER TABLE Students
ADD CONSTRAINT FK_Students_Departments
FOREIGN KEY (DeptID) REFERENCES Departments(ID);""".trimIndent()
        binding.etSqlEditor.setText(sql)
        toast("Foreign Key constraint SQL inserted.")
    }

    private fun copyEditorText() {
        val cm = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        cm.setPrimaryClip(ClipData.newPlainText("SQL", binding.etSqlEditor.text.toString()))
        toast("Copied!")
    }

    private fun pasteToEditor() {
        val cm = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val txt = cm.primaryClip?.getItemAt(0)?.text?.toString() ?: ""
        binding.etSqlEditor.append(txt)
    }

    private fun saveToFile(fileName: String, content: String) {
        try {
            val dir = getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS) ?: filesDir
            val file = File(dir, fileName)
            file.writeText(content)
            binding.tvOutput.text = "Saved successfully:
${file.absolutePath}"
            toast("Saved $fileName")
        } catch (e: Exception) {
            toast("Save error: ${e.message}")
        }
    }

    private fun toast(msg: String) = Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
}
