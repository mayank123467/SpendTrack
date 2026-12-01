package com.mayank.spendtrack.data
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ExpenseDao {
    @Query("SELECT * FROM expenses ORDER BY dateMillis DESC, id DESC")
    fun observeAll(): Flow<List<Expense>>

    @Query("SELECT * FROM expenses WHERE dateMillis BETWEEN :start AND :end ORDER BY dateMillis DESC, id DESC")
    fun observeBetween(start: Long, end: Long): Flow<List<Expense>>

    @Query("SELECT COALESCE(SUM(amount),0) FROM expenses WHERE dateMillis BETWEEN :start AND :end")
    fun observeTotalBetween(start: Long, end: Long): Flow<Double>

    @Query("SELECT category, COALESCE(SUM(amount),0) as total FROM expenses WHERE dateMillis BETWEEN :start AND :end GROUP BY category ORDER BY total DESC")
    fun observeCategoryTotals(start: Long, end: Long): Flow<List<CategoryTotal>>

    @Query("SELECT * FROM expenses WHERE :category IS NULL OR category = :category ORDER BY dateMillis DESC, id DESC")
    fun observeFiltered(category: String?): Flow<List<Expense>>

    @Query("SELECT * FROM expenses WHERE smsHash = :hash LIMIT 1")
    suspend fun findBySmsHash(hash: String): Expense?

    @Insert suspend fun insert(e: Expense): Long
    @Update suspend fun update(e: Expense)
    @Delete suspend fun delete(e: Expense)
    @Query("DELETE FROM expenses WHERE id = :id") suspend fun deleteById(id: Long)
    @Query("DELETE FROM expenses") suspend fun clearAll()
    @Query("SELECT * FROM expenses ORDER BY dateMillis ASC") suspend fun allSync(): List<Expense>
}

data class CategoryTotal(val category: String, val total: Double)
