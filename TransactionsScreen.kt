package com.mayank.spendtrack.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.mayank.spendtrack.data.Categories
import com.mayank.spendtrack.data.Expense
import com.mayank.spendtrack.data.ExpenseDao
import com.mayank.spendtrack.util.fmtDate
import com.mayank.spendtrack.util.money
import kotlinx.coroutines.launch

@Composable
fun TransactionsScreen(dao: ExpenseDao) {
    val all by dao.observeAll().collectAsState(initial = emptyList<Expense>())
    var search by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf<String?>(null) }
    var toDelete by remember { mutableStateOf<Expense?>(null) }
    // TODO: navigation to edit not wired here; tap card shows details dialog with delete
    val scope = rememberCoroutineScope()

    val filtered = remember(all, search, filter) {
        all.filter { e ->
            val okCat = filter == null || e.category == filter
            val q = search.trim().lowercase()
            val okQ = q.isEmpty() || e.note.lowercase().contains(q) || e.category.lowercase().contains(q) || money(e.amount).lowercase().contains(q)
            okCat && okQ
        }
    }

    LazyColumn(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            Text("Transactions", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            OutlinedTextField(value = search, onValueChange = { search = it }, label = { Text("Search note, category or amount") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                AssistChip(onClick = { filter = null }, label = { Text("All") }, leadingIcon = { if (filter == null) Text("✓") else null })
                Categories.ALL.forEach { c ->
                    AssistChip(onClick = { filter = if (filter == c) null else c }, label = { Text(c) }, colors = AssistChipDefaults.assistChipColors(containerColor = if (filter == c) MaterialTheme.colorScheme.primaryContainer else AssistChipDefaults.assistChipColors().containerColor))
                }
            }
        }
        items(filtered) { e ->
            Card(Modifier.fillMaxWidth().clickable { toDelete = null; /* tap does nothing; use Delete button */ }) {
                Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    androidx.compose.foundation.layout.Column(Modifier.weight(1f)) {
                        Text(money(e.amount), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        Text(e.category + " • " + e.mode + if (e.source == "AUTO") " • Auto" else "", style = MaterialTheme.typography.bodySmall)
                        if (e.note.isNotBlank()) Text(e.note, style = MaterialTheme.typography.bodySmall)
                        Text(fmtDate(e.dateMillis), style = MaterialTheme.typography.labelSmall)
                    }
                    Button(onClick = { toDelete = e }) { Text("Delete") }
                }
            }
        }
        item {
            if (filtered.isEmpty()) {
                Card(Modifier.fillMaxWidth()) { Text("No expenses found.", Modifier.padding(16.dp)) }
            }
        }
    }

    val del = toDelete
    if (del != null) {
        AlertDialog(onDismissRequest = { toDelete = null }, confirmButton = {
            TextButton(onClick = { scope.launch { dao.delete(del); toDelete = null } }) { Text("Delete") }
        }, dismissButton = { TextButton(onClick = { toDelete = null }) { Text("Cancel") } }, title = { Text("Delete expense?") }, text = { Text(money(del.amount) + " (" + del.category + ") will be removed.") })
    }
}
