package com.mayank.spendtrack

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.mayank.spendtrack.data.AppPrefs
import com.mayank.spendtrack.data.SpendTrackDb
import com.mayank.spendtrack.ui.SpendTrackApp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val db = SpendTrackDb.get(applicationContext)
        val prefs = AppPrefs(applicationContext)
        setContent { SpendTrackApp(dao = db.dao(), prefs = prefs) }
    }
}
