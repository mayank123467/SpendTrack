package com.mayank.spendtrack.data
import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [Expense::class], version = 1, exportSchema = false)
abstract class SpendTrackDb : RoomDatabase() {
    abstract fun dao(): ExpenseDao
    companion object {
        @Volatile private var INSTANCE: SpendTrackDb? = null
        fun get(c: Context): SpendTrackDb = INSTANCE ?: synchronized(this) {
            INSTANCE ?: Room.databaseBuilder(c.applicationContext, SpendTrackDb::class.java, "spendtrack.db").build().also { INSTANCE = it }
        }
    }
}
