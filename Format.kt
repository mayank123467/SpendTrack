package com.mayank.spendtrack.util
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

fun money(v: Double): String = "Rs. " + String.format(Locale.US, "%,.0f", v)

fun dayStart(millis: Long): Long {
    val c = Calendar.getInstance(); c.timeInMillis = millis
    c.set(Calendar.HOUR_OF_DAY,0); c.set(Calendar.MINUTE,0); c.set(Calendar.SECOND,0); c.set(Calendar.MILLISECOND,0)
    return c.timeInMillis
}
fun dayEnd(millis: Long): Long = dayStart(millis) + 86399999L

fun weekRange(now: Long = System.currentTimeMillis()): Pair<Long,Long> {
    val c = Calendar.getInstance(); c.timeInMillis = now
    c.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY); c.set(Calendar.HOUR_OF_DAY,0); c.set(Calendar.MINUTE,0); c.set(Calendar.SECOND,0); c.set(Calendar.MILLISECOND,0)
    val s = c.timeInMillis; return s to (s + 7*24*3600*1000 - 1)
}
fun monthRange(now: Long = System.currentTimeMillis()): Pair<Long,Long> {
    val c = Calendar.getInstance(); c.timeInMillis = now
    c.set(Calendar.DAY_OF_MONTH,1); c.set(Calendar.HOUR_OF_DAY,0); c.set(Calendar.MINUTE,0); c.set(Calendar.SECOND,0); c.set(Calendar.MILLISECOND,0)
    val s = c.timeInMillis
    val c2 = Calendar.getInstance(); c2.timeInMillis = s; c2.add(Calendar.MONTH,1); c2.add(Calendar.DAY_OF_MONTH,-1)
    c2.set(Calendar.HOUR_OF_DAY,23); c2.set(Calendar.MINUTE,59); c2.set(Calendar.SECOND,59)
    return s to c2.timeInMillis
}
fun last7Days(now: Long = System.currentTimeMillis()): List<Pair<Long,Long>> {
    val out = mutableListOf<Pair<Long,Long>>()
    for (i in 6 downTo 0) {
        val d = now - i*24*3600*1000L
        out.add(dayStart(d) to dayEnd(d))
    }
    return out
}
fun fmtDate(millis: Long): String = SimpleDateFormat("dd MMM yyyy", Locale.US).format(Date(millis))
fun fmtDay(millis: Long): String = SimpleDateFormat("EEE, dd MMM", Locale.US).format(Date(millis))
