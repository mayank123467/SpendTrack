package com.mayank.spendtrack.ui

import android.os.Environment
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.mayank.spendtrack.data.AppPrefs
import com.mayank.spendtrack.data.ExpenseDao
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileWriter

@Composable
fun SettingsScreen(dao: ExpenseDao, prefs: AppPrefs) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var budgetText by remember { mutableStateOf("") }
    var confirmClear by remember { mutableStateOf(false) }
    var msg by remember { mutableStateOf("") }

    androidx.compose.runtime.LaunchedEffect(Unit) { budgetText = prefs.budget().toString() }

    Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Settings", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Monthly budget (Rs)", style = MaterialTheme.typography.titleSmall)
                OutlinedTextField(value = budgetText, onValueChange = { budgetText = it }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth(), label = { Text("e.g. 30000") })
                Button(onClick = {
                    val v = budgetText.toIntOrNull() ?: 30000
                    scope.launch { prefs.setBudget(v); msg = "Budget saved: Rs. " + v; Toast.makeText(ctx, msg, Toast.LENGTH_SHORT).show() }
                }) { Text("Save budget") }
            }
        }
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Export", style = MaterialTheme.typography.titleSmall)
                Text("Saves CSV to Downloads/SpendTrack.csv with all expenses.")
                OutlinedButton(onClick = {
                    scope.launch {
                        val list = dao.allSync()
                        val dir = ctx.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS) ?: ctx.filesDir
                        val out = File(dir, "SpendTrack.csv")
                        FileWriter(out).use { w ->
                            w.write("date,amount,category,note,mode,source\n")
                            list.forEach { e ->
                                val d = com.mayank.spendtrack.util.fmtDate(e.dateMillis)
                                val note = e.note.replace(",", " ")
                                w.write("$d,${e.amount},${e.category},$note,${e.mode},${e.source}\n")
                            }
                        }
                        msg = "CSV saved: " + out.absolutePath
                        Toast.makeText(ctx, msg, Toast.LENGTH_LONG).show()
                    }
                }) { Text("Export CSV") }
            }
        }
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Danger zone", style = MaterialTheme.typography.titleSmall)
                OutlinedButton(onClick = { confirmClear = true }) { Text("Clear all data") }
            }
        }
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(12.dp)) {
                Text("About", style = MaterialTheme.typography.titleSmall)
                Text("SpendTrack v1.0 — offline expense tracker. All data stays on your phone.")
                Text("Contact Us: mayankparekh567@gmail.com")
            }
        }
        if (msg.isNotBlank()) Text(msg, style = MaterialTheme.typography.bodySmall)
    }

    if (confirmClear) {
        AlertDialog(onDismissRequest = { confirmClear = false }, confirmButton = { TextButton(onClick = { scope.launch { dao.clearAll(); confirmClear = false; Toast.makeText(ctx, "All data cleared", Toast.LENGTH_SHORT).show() } }) { Text("Clear") } }, dismissButton = { TextButton(onClick = { confirmClear = false }) { Text("Cancel") } }, title = { Text("Clear all data?") }, text = { Text("This will delete all expenses permanently.") })
    }
}
