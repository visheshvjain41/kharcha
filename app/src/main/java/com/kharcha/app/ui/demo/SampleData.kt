package com.kharcha.app.ui.demo

import com.kharcha.app.ui.demo.BudgetConfig
import com.kharcha.app.ui.demo.CaptureSource
import com.kharcha.app.ui.demo.Expense
import com.kharcha.app.ui.demo.ExpenseCategory
import com.kharcha.app.ui.demo.FixedCostItem
import com.kharcha.app.ui.demo.PaymentMethod
import com.kharcha.app.ui.demo.PermissionPlaceholderState

object SampleData {

    const val CONSENT_COPY =
        "Kharcha reads order and payment screens in selected apps, and payment notifications. " +
            "It saves amounts, merchant, time and reference numbers on this phone. " +
            "Nothing is uploaded. You can turn this off or delete your data at any time."

    val initialBudgetConfig = BudgetConfig(
        studentName = "Aarav",
        monthlyBudget = 800000L,
        dailyLimit = 36000L,
        cycleStartDay = 1,
        fixedCosts = listOf(
            FixedCostItem(id = "fc1", name = "Hostel Wi-Fi share", amount = 45000L),
            FixedCostItem(id = "fc2", name = "Mess dining pass", amount = 320000L),
            FixedCostItem(id = "fc3", name = "Mobile recharge", amount = 29900L)
        )
    )

    val initialPermissions = PermissionPlaceholderState(
        consentAccepted = true,
        accessibilityEnabled = true,
        notificationAccessEnabled = true
    )

    val initialExpenses: List<Expense> = listOf(
        Expense(
            id = "e1",
            merchant = "Zomato",
            amount = 9000L,
            category = ExpenseCategory.FOOD,
            dayLabel = "Today",
            dayOrder = 0,
            time = "1:15 PM",
            paymentMethod = PaymentMethod.UPI,
            source = CaptureSource.SCREEN,
            appName = "Zomato"
        ),
        Expense(
            id = "e2",
            merchant = "Rapido",
            amount = 5800L,
            category = ExpenseCategory.TRAVEL,
            dayLabel = "Today",
            dayOrder = 0,
            time = "9:40 AM",
            paymentMethod = PaymentMethod.UPI,
            source = CaptureSource.BOTH,
            appName = "Rapido"
        ),
        Expense(
            id = "e3",
            merchant = "Unknown merchant",
            amount = 12000L,
            category = null,
            dayLabel = "Yesterday",
            dayOrder = 1,
            time = "8:20 PM",
            paymentMethod = PaymentMethod.UNKNOWN,
            source = CaptureSource.ALERT,
            appName = "UPI Alert"
        ),
        Expense(
            id = "e4",
            merchant = "Zepto",
            amount = 34000L,
            category = ExpenseCategory.GROCERIES,
            dayLabel = "18 Dec",
            dayOrder = 2,
            time = "6:45 PM",
            paymentMethod = PaymentMethod.UPI,
            source = CaptureSource.SCREEN,
            appName = "Zepto"
        ),
        Expense(
            id = "e5",
            merchant = "College Canteen",
            amount = 18000L,
            category = ExpenseCategory.FOOD,
            dayLabel = "18 Dec",
            dayOrder = 2,
            time = "1:05 PM",
            paymentMethod = PaymentMethod.UPI,
            source = CaptureSource.BOTH,
            appName = "GPay"
        ),
        Expense(
            id = "e6",
            merchant = "D-Mart Ready",
            amount = 52000L,
            category = ExpenseCategory.GROCERIES,
            dayLabel = "16 Dec",
            dayOrder = 3,
            time = "5:30 PM",
            paymentMethod = PaymentMethod.CARD,
            source = CaptureSource.SCREEN,
            appName = "D-Mart"
        ),
        Expense(
            id = "e7",
            merchant = "Uber",
            amount = 21000L,
            category = ExpenseCategory.TRAVEL,
            dayLabel = "14 Dec",
            dayOrder = 4,
            time = "10:15 PM",
            paymentMethod = PaymentMethod.UPI,
            source = CaptureSource.BOTH,
            appName = "Uber"
        ),
        Expense(
            id = "e8",
            merchant = "Myntra",
            amount = 45000L,
            category = ExpenseCategory.SHOPPING,
            dayLabel = "12 Dec",
            dayOrder = 5,
            time = "3:20 PM",
            paymentMethod = PaymentMethod.UPI,
            source = CaptureSource.SCREEN,
            appName = "Myntra"
        ),
        Expense(
            id = "e9",
            merchant = "Metro Card",
            amount = 15000L,
            category = ExpenseCategory.TRAVEL,
            dayLabel = "10 Dec",
            dayOrder = 6,
            time = "8:50 AM",
            paymentMethod = PaymentMethod.CASH,
            source = CaptureSource.MANUAL,
            appName = "Manual"
        ),
        Expense(
            id = "e10",
            merchant = "Print & Stationery",
            amount = 13200L,
            category = ExpenseCategory.OTHER,
            dayLabel = "08 Dec",
            dayOrder = 7,
            time = "11:10 AM",
            paymentMethod = PaymentMethod.CASH,
            source = CaptureSource.MANUAL,
            appName = "Manual"
        ),
        Expense(
            id = "e11",
            merchant = "Blinkit",
            amount = 15000L,
            category = ExpenseCategory.FOOD,
            dayLabel = "06 Dec",
            dayOrder = 8,
            time = "9:05 PM",
            paymentMethod = PaymentMethod.UPI,
            source = CaptureSource.SCREEN,
            appName = "Blinkit"
        )
    )
}
