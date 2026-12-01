package com.mayank.spendtrack.ui

import android.app.DatePickerDialog
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.mayank.spendtrack.data.Categories
import com.mayank.spendtrack.data.Expense
import com.mayank.spendtrack.data.ExpenseDao
import com.mayank.spendtrack.data.Modes
import com.mayank.spendtrack.util.fmtDate
import kotlinx.coroutines.launch
import java.util.Calendar

@Composable
fun AddEditScreen(dao: ExpenseDao, editId: Long = 0L, onDone: () -> Unit) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val all by dao.observeAll().collectAsState(initial = emptyList<Expense>())
    val editing = remember(all) { all.firstOrNull { it.id == editId } }

    var amount by remember(editing) { mutableStateOf(editing?.amount?.toString() ?: "") }
    var note by remember(editing) { mutableStateOf(editing?.note ?: "") }
    var category by remember(editing) { mutableStateOf(editing?.category ?: "Food") }
    var mode by remember(editing) { mutableStateOf(editing?.mode ?: "Cash") }
    var dateMillis by remember(editing) { mutableStateOf(editing?.dateMillis ?: System.currentTimeMillis()) }
    var error by remember { mutableStateOf("") }

    fun pickDate() {
        val c = Calendar.getInstance(); c.timeInMillis = dateMillis
        DatePickerDialog(ctx, { _, y, m, d -> val cc = Calendar.getInstance(); cc.set(y, m, d, 12, 0, 0); cc.set(Calendar.MILLISECOND, 0); dateMillis = cc.timeInMillis }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show()
    }

    Column(Modifier.fillMaxWidth().padding(16.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(if (editing != null) "Edit expense" else "Add expense", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        OutlinedTextField(value = amount, onValueChange = { amount = it; error = "" }, label = { Text("Amount (Rs)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        Row {
            Text("Date: " + fmtDate(dateMillis), modifier = Modifier.weight(1f))
            AssistChip(onClick = { pickDate() }, label = { Text("Change") })
        }
        Text("Category", style = MaterialTheme.typography.titleSmall)
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Categories.ALL.forEach { c ->
                AssistChip(onClick = { category = c }, label = { Text(c) }, colors = if (category == c) AssistChipDefaults.assistChipColors(containerColor = MaterialTheme.colorScheme.primaryContainer) else AssistChipDefaults.assistChipColors())
            }
        }
        Text("Mode", style = MaterialTheme.typography.titleSmall)
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Modes.ALL.forEach { m ->
                AssistChip(onClick = { mode = m }, label = { Text(m) }, colors = if (mode == m) AssistChipDefaults.assistChipColors(containerColor = MaterialTheme.colorScheme.primaryContainer) else AssistChipDefaults.assistChipColors())
            }
        }
        OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text("Note (optional)") }, modifier = Modifier.fillMaxWidth())
        if (error.isNotBlank()) Text(error, color = MaterialTheme.colorScheme.error)
        Spacer(Modifier.height(4.dp))
        Button(onClick = {
            val v = amount.replace(",", "").toDoubleOrNull()
            if (v == null || v <= 0) { error = "Enter amount greater than 0"; return@Button }
            scope.launch {
                if (editing != null) {
                    dao.update(editing.copy(amount = v, dateMillis = dateMillis, category = category, note = note.trim(), mode = mode))
                } else {
                    dao.insert(Expense(amount = v, dateMillis = dateMillis, category = category, note = note.trim(), mode = mode, source = "MANUAL"))
                }
                onDone()
            }
        }, modifier = Modifier.fillMaxWidth()) { Text(if (editing != null) "Save changes" else "Save expense") }
    }
}
