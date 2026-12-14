package com.kharcha.app

import android.content.Context
import androidx.room.Room
import com.kharcha.app.ui.demo.*
import java.time.*
import java.time.format.DateTimeFormatter
import java.util.concurrent.Executors
import kotlinx.coroutines.flow.MutableStateFlow

internal class OrderStore private constructor(context: Context) {
    private val dao = Room.databaseBuilder(context, OrderDatabase::class.java, "orders.db").build().orders()
    private val worker = Executors.newSingleThreadExecutor()
    val rows = MutableStateFlow<List<OrderDatabase.Row>>(emptyList())

    init { worker.execute { refresh() } }
    private fun refresh() { rows.value = dao.all() }
    fun insert(id: String, paise: Long, upi: Boolean) {
        val row = OrderDatabase.Row().apply {
            orderId = id
            amountPaise = paise
            observedAt = System.currentTimeMillis()
            if (upi) method = "UPI"
        }
        worker.execute { if (dao.insert(row) != -1L) refresh() }
    }
    fun edit(expense: Expense) = worker.execute {
        val row = dao.all().firstOrNull { "zomato:" + it.orderId == expense.id } ?: return@execute
        row.amountPaise = expense.amount
        row.merchant = expense.merchant
        row.category = expense.category?.name
        row.method = expense.paymentMethod.name
        row.fixedCost = expense.fixedCost
        row.notSpending = expense.notSpending
        dao.update(row)
        refresh()
    }
    fun clear() = worker.execute { dao.clear(); refresh() }
    companion object {
        private var instance: OrderStore? = null
        @Synchronized fun get(context: Context): OrderStore =
            instance ?: OrderStore(context.applicationContext).also { instance = it }
    }
}

internal fun OrderDatabase.Row.toExpense(): Expense {
    val date = Instant.ofEpochMilli(observedAt).atZone(ZoneId.systemDefault())
    val age = (LocalDate.now().toEpochDay() - date.toLocalDate().toEpochDay()).toInt()
    val day = when (age) { 0 -> "Today"; 1 -> "Yesterday"; else -> date.toLocalDate().toString() }
    return Expense("zomato:$orderId", merchant, amountPaise, category?.let(ExpenseCategory::valueOf),
        day, age, date.format(DateTimeFormatter.ofPattern("h:mm a")), PaymentMethod.valueOf(method),
        CaptureSource.SCREEN, "Zomato", notSpending, fixedCost)
}
