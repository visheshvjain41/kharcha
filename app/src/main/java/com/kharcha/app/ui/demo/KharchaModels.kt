package com.kharcha.app.ui.demo

enum class ExpenseCategory(val label: String) {
    FOOD("Food"),
    GROCERIES("Groceries"),
    TRAVEL("Travel"),
    SHOPPING("Shopping"),
    OTHER("Other")
}

enum class PaymentMethod(val label: String) {
    UPI("UPI"),
    CARD("Card"),
    CASH("Cash"),
    UNKNOWN("Unknown")
}

enum class CaptureSource(val label: String) {
    SCREEN("Screen"),
    BOTH("Both"),
    ALERT("Alert"),
    MANUAL("Manual")
}

enum class BottomTab(val label: String) {
    HOME("Home"),
    LEDGER("Ledger"),
    SPLITS("Splits"),
    COACH("Coach")
}

data class Expense(
    val id: String,
    val merchant: String,
    val amount: Long,
    val category: ExpenseCategory?,
    val dayLabel: String,
    val dayOrder: Int,
    val time: String,
    val paymentMethod: PaymentMethod,
    val source: CaptureSource,
    val appName: String,
    val notSpending: Boolean = false,
    val fixedCost: Boolean = false
)

data class FixedCostItem(
    val id: String,
    val name: String,
    val amount: Long
)

data class BudgetConfig(
    val studentName: String,
    val monthlyBudget: Long,
    val dailyLimit: Long,
    val cycleStartDay: Int,
    val fixedCosts: List<FixedCostItem>
)

data class PermissionPlaceholderState(
    val consentAccepted: Boolean,
    val accessibilityEnabled: Boolean,
    val notificationAccessEnabled: Boolean
)

data class CategoryTotal(
    val category: ExpenseCategory,
    val amount: Long
)

data class AppTotal(
    val appName: String,
    val amount: Long,
    val transactionCount: Int
)

data class MerchantTotal(
    val merchant: String,
    val amount: Long,
    val transactionCount: Int
)

data class LedgerDayGroup(
    val dayLabel: String,
    val dayOrder: Int,
    val totalAmount: Long,
    val expenses: List<Expense>
)

fun formatRupees(amount: Long): String {
    val negative = amount < 0
    val absolute = amount.toString().removePrefix("-").padStart(3, '0')
    val fraction = absolute.takeLast(2)
    val digits = absolute.dropLast(2)
    val formatted = if (digits.length <= 3) {
        digits
    } else {
        val lastThree = digits.takeLast(3)
        val rest = digits.dropLast(3)
        val groupedRest = rest.reversed().chunked(2).joinToString(",").reversed()
        "$groupedRest,$lastThree"
    }
    return (if (negative) "-₹" else "₹") + formatted + if (fraction == "00") "" else ".$fraction"
}

internal fun wholeRupeesToPaise(input: String): Long? =
    input.toLongOrNull()?.takeIf { it in 0..Long.MAX_VALUE / 100 }?.times(100)
