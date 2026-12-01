package com.mayank.spendtrack.data
import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.prefs by preferencesDataStore("spendtrack_prefs")
private val BUDGET = intPreferencesKey("monthly_budget")

class AppPrefs(private val ctx: Context) {
    suspend fun budget(): Int = ctx.prefs.data.map { it[BUDGET] ?: 30000 }.first()
    suspend fun setBudget(v: Int) { ctx.prefs.edit { it[BUDGET] = v } }
}
