package com.mayank.spendtrack.data
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "expenses")
data class Expense(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val amount: Double,
    val dateMillis: Long,
    val category: String,
    val note: String = "",
    val mode: String = "Cash",
    val source: String = "MANUAL",
    val smsHash: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)

object Categories {
    val ALL = listOf("Food","Travel","Bills","Shopping","Health","Entertainment","Other")
}
object Modes {
    val ALL = listOf("Cash","UPI","Card")
}
