package com.mayank.spendtrack.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.mayank.spendtrack.data.AppPrefs
import com.mayank.spendtrack.data.CategoryTotal
import com.mayank.spendtrack.data.ExpenseDao
import com.mayank.spendtrack.util.fmtDay
import com.mayank.spendtrack.util.last7Days
import com.mayank.spendtrack.util.money
import com.mayank.spendtrack.util.monthRange
import com.mayank.spendtrack.util.weekRange
import kotlinx.coroutines.flow.combine

@Composable
fun DashboardScreen(dao: ExpenseDao, prefs: AppPrefs) {
    val now = System.currentTimeMillis()
    val (ws, we) = weekRange(now)
    val (ms, me) = monthRange(now)

    val todayTotal by dao.observeTotalBetween(now - 24*3600*1000, now).collectAsState(initial = 0.0)
    val weekTotal by dao.observeTotalBetween(ws, we).collectAsState(initial = 0.0)
    val monthTotal by dao.observeTotalBetween(ms, me).collectAsState(initial = 0.0)
    val catTotals by dao.observeCategoryTotals(ms, me).collectAsState(initial = emptyList<CategoryTotal>())

    var budget by remember { mutableStateOf(30000) }
    LaunchedEffect(Unit) { budget = prefs.budget() }

    val days = remember { last7Days(now) }
    var dayTotals by remember { mutableStateOf(List(7) { 0.0 }) }
    LaunchedEffect(days) {
        val flows = days.map { (s, e) -> dao.observeTotalBetween(s, e) }
        // collect first value for each day once
        // simple: observe via combine of first emissions
        val values = mutableListOf<Double>()
        // use sequential collection (flows are hot but first() works)
        // we do a lightweight combine
        // To keep simple, just observe sums via separate collectors in a loop is overkill; use combine
        val combined = combine(flows[0], flows[1], flows[2], flows[3], flows[4], flows[5], flows[6]) { a,b,c,d,e,f,g -> listOf(a,b,c,d,e,f,g) }
        combined.collect { dayTotals = it }
    }
    val maxDay = (dayTotals.maxOrNull() ?: 0.0).takeIf { it > 0 } ?: 1.0
    val budgetProgress = if (budget > 0) (monthTotal / budget).toFloat().coerceAtMost(1f) else 0f

    LazyColumn(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Text("Dashboard", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(4.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TotalCard("Today", money(todayTotal), Modifier.weight(1f))
                TotalCard("This Week", money(weekTotal), Modifier.weight(1f))
            }
            Spacer(Modifier.height(8.dp))
            TotalCard("This Month", money(monthTotal), Modifier.fillMaxWidth())
            Spacer(Modifier.height(4.dp))
            Text("Monthly budget: " + money(budget.toDouble()) + " (" + String.format("%.0f", budgetProgress*100) + "%)", style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(4.dp))
            LinearProgressIndicator(progress = { budgetProgress }, modifier = Modifier.fillMaxWidth().height(8.dp))
        }
        item {
            Text("Last 7 days", style = MaterialTheme.typography.titleMedium)
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(12.dp)) {
                    Canvas(Modifier.fillMaxWidth().height(120.dp)) {
                        val n = dayTotals.size
                        val slot = size.width / n
                        val barW = slot * 0.6f
                        dayTotals.forEachIndexed { i, v ->
                            val h = (v / maxDay * (size.height - 16f)).toFloat()
                            val x = i * slot + (slot - barW)/2
                            val y = size.height - h
                            drawRect(color = Color(0xFF2F6BFF), topLeft = Offset(x, y), size = androidx.compose.ui.geometry.Size(barW, h), cornerRadius = androidx.compose.ui.geometry.CornerRadius(4f,4f))
                        }
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        days.forEach { (s, _) -> Text(fmtDay(s).take(3), style = MaterialTheme.typography.labelSmall) }
                    }
                    Spacer(Modifier.height(4.dp))
                    dayTotals.forEachIndexed { i, v ->
                        Text(fmtDay(days[i].first).substring(0,3) + ": " + money(v), style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
        item { Text("By category (this month)", style = MaterialTheme.typography.titleMedium) }
        items(catTotals) { ct ->
            val pct = if (monthTotal > 0) (ct.total / monthTotal) else 0.0
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(12.dp)) {
                    Row(Modifier.fillMaxWidth()) {
                        Text(ct.category, Modifier.weight(1f), style = MaterialTheme.typography.titleSmall)
                        Text(money(ct.total), fontWeight = FontWeight.SemiBold)
                    }
                    Text(String.format("%.0f%%", pct*100), style = MaterialTheme.typography.bodySmall)
                    LinearProgressIndicator(progress = { pct.toFloat().coerceAtMost(1f) }, modifier = Modifier.fillMaxWidth().height(6.dp))
                }
            }
        }
        item {
            if (catTotals.isEmpty()) {
                Card(Modifier.fillMaxWidth()) { Text("No expenses yet. Tap Add to record your first spend.", modifier = Modifier.padding(16.dp)) }
            }
        }
    }
}

@Composable
fun TotalCard(title: String, value: String, mod: Modifier) {
    Card(mod, colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
        Column(Modifier.padding(12.dp)) {
            Text(title, style = MaterialTheme.typography.labelMedium)
            Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        }
    }
}
