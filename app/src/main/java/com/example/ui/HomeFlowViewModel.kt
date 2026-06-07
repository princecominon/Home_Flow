package com.example.ui

import android.app.Application
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.Calendar

class HomeFlowViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getDatabase(application)
    private val repository = HomeFlowRepository(db)

    // Current active user (who is using the app right now - can switch profiles)
    private val _activeUser = MutableStateFlow<FamilyMember>(FamilyMember.members[0]) // default Dad John
    val activeUser: StateFlow<FamilyMember> = _activeUser.asStateFlow()

    // Filter transaction list by memberId (0 = ALL, 1 to 4 = specific)
    private val _filterMemberId = MutableStateFlow(0)
    val filterMemberId: StateFlow<Int> = _filterMemberId.asStateFlow()

    // Database states
    val transactions: StateFlow<List<Transaction>> = repository.allTransactions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val budgets: StateFlow<List<MonthlyBudget>> = repository.allBudgets
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val goals: StateFlow<List<SavingsGoal>> = repository.allGoals
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val billReminders: StateFlow<List<BillReminder>> = repository.allBillReminders
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val notifications: StateFlow<List<FamilyNotification>> = repository.allNotifications
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        // Run database seeding if database is empty
        viewModelScope.launch {
            transactions.take(1).collect { list ->
                if (list.isEmpty()) {
                    seedDatabase()
                }
            }
        }
    }

    fun selectActiveUser(member: FamilyMember) {
        _activeUser.value = member
    }

    fun setFilterMemberId(id: Int) {
        _filterMemberId.value = id
    }

    // --- SEED TRANSACTION DATABASE ---
    private suspend fun seedDatabase() {
        val now = System.currentTimeMillis()
        val dayInMs = 24 * 60 * 60 * 1000L

        // Default Budgets
        val defaultBudgets = listOf(
            MonthlyBudget("Groceries", 800.0),
            MonthlyBudget("Utilities", 350.0),
            MonthlyBudget("Entertainment", 250.0),
            MonthlyBudget("Education", 400.0),
            MonthlyBudget("Healthcare", 150.0),
            MonthlyBudget("Rent", 2200.0),
            MonthlyBudget("Shopping", 300.0),
            MonthlyBudget("Other", 200.0)
        )
        for (b in defaultBudgets) {
            repository.insertBudget(b)
        }

        // Default Savings Goals
        val defaultGoals = listOf(
            SavingsGoal(name = "Family Vacation 🌴", targetAmount = 5000.0, currentAmount = 3200.0),
            SavingsGoal(name = "New Electric SUV 🚗", targetAmount = 35000.0, currentAmount = 8000.0),
            SavingsGoal(name = "Emergency Cushions 🛡️", targetAmount = 10000.0, currentAmount = 4500.0),
            SavingsGoal(name = "Kids' College Fund 🎓", targetAmount = 15000.0, currentAmount = 3100.0)
        )
        for (g in defaultGoals) {
            repository.insertGoal(g)
        }

        // Default Bill Reminders
        val defaultBills = listOf(
            BillReminder(title = "Monthly House Rent", amount = 2200.0, dueDate = now + 4 * dayInMs, isPaid = false, category = "Rent", memberId = 1),
            BillReminder(title = "Fiber Internet Broadband", amount = 85.0, dueDate = now - 2 * dayInMs, isPaid = true, category = "Utilities", memberId = 1),
            BillReminder(title = "Power & Gas Utility", amount = 165.0, dueDate = now + 7 * dayInMs, isPaid = false, category = "Utilities", memberId = 2),
            BillReminder(title = "Sarah's Adobe CC Licence", amount = 54.99, dueDate = now + 12 * dayInMs, isPaid = false, category = "Shopping", memberId = 2),
            BillReminder(title = "Kids Swimming Classes", amount = 120.0, dueDate = now - 5 * dayInMs, isPaid = true, category = "Education", memberId = 4)
        )
        for (b in defaultBills) {
            repository.insertBillReminder(b)
        }

        // Default Transactions (representing family activities over prior 15 days)
        val defaultTx = listOf(
            Transaction(amount = 4800.0, type = "INCOME", category = "Other", description = "John's Salary - Tech Corp", timestamp = now - 12 * dayInMs, memberId = 1),
            Transaction(amount = 1800.0, type = "INCOME", category = "Other", description = "Sarah's Freelance Revenue", timestamp = now - 4 * dayInMs, memberId = 2),
            
            Transaction(amount = 145.20, type = "EXPENSE", category = "Groceries", description = "Whole Foods weekly grocery", timestamp = now - 5 * dayInMs, memberId = 2),
            Transaction(amount = 265.50, type = "EXPENSE", category = "Groceries", description = "Costco wholesale stock", timestamp = now - 11 * dayInMs, memberId = 1),
            Transaction(amount = 85.00, type = "EXPENSE", category = "Utilities", description = "Paid Fiber Internet Broadband", timestamp = now - 2 * dayInMs, memberId = 1),
            Transaction(amount = 120.00, type = "EXPENSE", category = "Education", description = "Swimming classes - monthly", timestamp = now - 5 * dayInMs, memberId = 1),
            
            Transaction(amount = 45.00, type = "EXPENSE", category = "Entertainment", description = "Family IMAX Cinema tickets", timestamp = now - 3 * dayInMs, memberId = 2),
            Transaction(amount = 18.50, type = "EXPENSE", category = "Entertainment", description = "Netflix Premium family tier", timestamp = now - 9 * dayInMs, memberId = 3), // Emily
            Transaction(amount = 142.00, type = "EXPENSE", category = "Education", description = "Emily's Chemistry reference textbooks", timestamp = now - 6 * dayInMs, memberId = 3), // Emily
            Transaction(amount = 12.00, type = "EXPENSE", category = "Shopping", description = "Action figure comic store", timestamp = now - 1 * dayInMs, memberId = 4), // Tommy
            Transaction(amount = 8.50, type = "EXPENSE", category = "Groceries", description = "Ice creams after playground", timestamp = now - 2 * dayInMs, memberId = 4), // Tommy
            Transaction(amount = 62.00, type = "EXPENSE", category = "Shopping", description = "New running shoes", timestamp = now - 8 * dayInMs, memberId = 3), // Emily
            Transaction(amount = 35.00, type = "EXPENSE", category = "Healthcare", description = "Pharmacy prescription refills", timestamp = now - 13 * dayInMs, memberId = 2),
            Transaction(amount = 32.50, type = "EXPENSE", category = "Other", description = "Starbucks coffee & donuts", timestamp = now - 15 * dayInMs, memberId = 1)
        )
        for (t in defaultTx) {
            repository.insertTransaction(t)
        }

        // Notification Alerts
        val defaultNotifs = listOf(
            FamilyNotification(title = "Welcome to HomeFlow! 🏡", content = "Your shared family finance ledger has been established for John, Sarah, Emily, and Tommy.", type = "SUCCESS"),
            FamilyNotification(title = "Emily spent on Shopping 🛍️", content = "Emily bought New running shoes for \$62.00. This is subtracted from her Child balance limit.", type = "INFO"),
            FamilyNotification(title = "Tommy's action figures 🧸", content = "Tommy spent \$12.00 at Action figure comic store.", type = "INFO"),
            FamilyNotification(title = "Monthly Rent Due Soon ⏰", content = "Housing rent of \$2200.00 is due in 4 days. Please coordinate with John.", type = "WARNING")
        )
        for (n in defaultNotifs) {
            repository.insertNotification(n)
        }
    }

    // --- THE OPERATIONS ---

    fun addTransaction(amount: Double, type: String, category: String, description: String, memberId: Int) {
        viewModelScope.launch {
            val tx = Transaction(
                amount = amount,
                type = type,
                category = category,
                description = description,
                timestamp = System.currentTimeMillis(),
                memberId = memberId
            )
            repository.insertTransaction(tx)

            // Dynamic logic checks:
            val member = FamilyMember.getById(memberId)

            // 1. If child, alert parents about transaction
            if (member.role == "Child") {
                val alert = FamilyNotification(
                    title = "${member.name} made an expense! 💳",
                    content = "${member.name} spent \$${String.format("%.2f", amount)} on '$description' in categories '$category'.",
                    type = "INFO"
                )
                repository.insertNotification(alert)

                // 2. Check child limit overrun
                checkChildOverrun(member, amount)
            }

            // 3. Check general category budget overrun
            if (type == "EXPENSE") {
                checkBudgetOverrun(category, amount)
            }
        }
    }

    private suspend fun checkChildOverrun(member: FamilyMember, newExpense: Double) {
        // Collect current month transactions for this child
        val childTxList = transactions.value.filter { it.memberId == member.id && it.type == "EXPENSE" }
        val currentSum = childTxList.sumOf { it.amount } + newExpense
        if (currentSum > member.spendingLimit) {
            val alert = FamilyNotification(
                title = "Limit Overrun Alert! ⚠️",
                content = "${member.name} has exceeded their monthly spending allowance cap of \$${member.spendingLimit}! (Total: \$${String.format("%.2f", currentSum)})",
                type = "WARNING"
            )
            repository.insertNotification(alert)
        } else if (currentSum > member.spendingLimit * 0.8) {
            val alert = FamilyNotification(
                title = "Nearing Spend Limit ⏳",
                content = "${member.name} has used over 80% of their \$${member.spendingLimit} allowance cap (Spent: \$${String.format("%.2f", currentSum)})",
                type = "WARNING"
            )
            repository.insertNotification(alert)
        }
    }

    private suspend fun checkBudgetOverrun(category: String, addedAmount: Double) {
        val catBudget = budgets.value.find { it.category == category } ?: return
        val categoryExpenses = transactions.value.filter { it.category == category && it.type == "EXPENSE" }
        val totalSpent = categoryExpenses.sumOf { it.amount } + addedAmount
        if (totalSpent > catBudget.limitAmount) {
            val alert = FamilyNotification(
                title = "Budget Danger: $category 🚨",
                content = "Family has exceeded the monthly budget limit (\$${catBudget.limitAmount}) for $category! Group total spent: \$${String.format("%.2f", totalSpent)}",
                type = "WARNING"
            )
            repository.insertNotification(alert)
        } else if (totalSpent > catBudget.limitAmount * 0.85) {
            val alert = FamilyNotification(
                title = "Budget Warning: $category ⚠️",
                content = "$category is at ${String.format("%.1f", (totalSpent / catBudget.limitAmount) * 100)}% of monthly budget. (\$${String.format("%.2f", totalSpent)} of \$${catBudget.limitAmount})",
                type = "WARNING"
            )
            repository.insertNotification(alert)
        }
    }

    fun deleteTransaction(transaction: Transaction) {
        viewModelScope.launch {
            repository.deleteTransaction(transaction)
        }
    }

    // Budgets
    fun updateCategoryBudget(category: String, limit: Double) {
        viewModelScope.launch {
            repository.insertBudget(MonthlyBudget(category, limit))
        }
    }

    fun removeCategoryBudget(category: String) {
        viewModelScope.launch {
            repository.deleteBudgetByCategory(category)
        }
    }

    // Goals
    fun addSavingsGoal(name: String, targetAmount: Double, currentAmount: Double) {
        viewModelScope.launch {
            repository.insertGoal(SavingsGoal(name = name, targetAmount = targetAmount, currentAmount = currentAmount))
            repository.insertNotification(
                FamilyNotification(
                    title = "New Savings Goal Established 🎯",
                    content = "A target of \$${String.format("%.2f", targetAmount)} has been set for '$name'!",
                    type = "SUCCESS"
                )
            )
        }
    }

    fun depositToSavings(goalId: Int, deposit: Double) {
        viewModelScope.launch {
            val goal = goals.value.find { it.id == goalId } ?: return@launch
            val updated = goal.currentAmount + deposit
            repository.updateGoalProgress(goalId, updated)

            // Trigger notification
            if (updated >= goal.targetAmount) {
                repository.insertNotification(
                    FamilyNotification(
                        title = "Savings Goal Completed! 🎉",
                        content = "Bravo! Family reached the \$${String.format("%.2f", goal.targetAmount)} goal for ${goal.name}!",
                        type = "SUCCESS"
                    )
                )
            } else {
                repository.insertNotification(
                    FamilyNotification(
                        title = "Saved up for ${goal.name}! 🐷",
                        content = "Deposited \$${String.format("%.2f", deposit)} into ${goal.name}. Saved total: \$${String.format("%.2f", updated)} of \$${goal.targetAmount}.",
                        type = "SUCCESS"
                    )
                )
            }

            // Also insert a transaction mapping to this savings contribution so it shows up in history!
            repository.insertTransaction(
                Transaction(
                    amount = deposit,
                    type = "EXPENSE",
                    category = "Savings",
                    description = "Allocated to project ${goal.name}",
                    timestamp = System.currentTimeMillis(),
                    memberId = _activeUser.value.id
                )
            )
        }
    }

    fun deleteSavingsGoal(goal: SavingsGoal) {
        viewModelScope.launch {
            repository.deleteGoal(goal)
        }
    }

    // Bill Reminders
    fun addBillReminder(title: String, amount: Double, dueDate: Long, category: String, memberId: Int) {
        viewModelScope.launch {
            val bill = BillReminder(
                title = title,
                amount = amount,
                dueDate = dueDate,
                category = category,
                memberId = memberId
            )
            repository.insertBillReminder(bill)
            repository.insertNotification(
                FamilyNotification(
                    title = "New Bill Reminder Added 🗒️",
                    content = "Bill for '$title' (\$${String.format("%.2f", amount)}) due on ${formatDate(dueDate)} has been scheduled.",
                    type = "INFO"
                )
            )
        }
    }

    fun payBill(reminderId: Int) {
        viewModelScope.launch {
            val bill = billReminders.value.find { it.id == reminderId } ?: return@launch
            repository.updateBillPaymentStatus(reminderId, true)

            // Log corresponding transaction
            addTransaction(
                amount = bill.amount,
                type = "EXPENSE",
                category = bill.category,
                description = "Settled Bill: ${bill.title}",
                memberId = bill.memberId
            )

            // Create success notification
            val payer = FamilyMember.getById(bill.memberId)
            repository.insertNotification(
                FamilyNotification(
                    title = "Bill Settled! ✅",
                    content = "${payer.name} settled the bill for '${bill.title}' (\$${String.format("%.2f", bill.amount)}).",
                    type = "SUCCESS"
                )
            )
        }
    }

    fun removeBillReminder(bill: BillReminder) {
        viewModelScope.launch {
            repository.deleteBillReminder(bill)
        }
    }

    // Notifications
    fun markNotificationAsRead(id: Int) {
        viewModelScope.launch {
            repository.markNotificationAsRead(id)
        }
    }

    fun clearNotifications() {
        viewModelScope.launch {
            repository.clearAllNotifications()
        }
    }

    // --- UTILITIES FOR SCREEN CALCULATIONS ---

    fun formatDate(timestamp: Long): String {
        val calendar = Calendar.getInstance()
        calendar.timeInMillis = timestamp
        val day = calendar.get(Calendar.DAY_OF_MONTH)
        val monthNames = listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")
        val month = monthNames[calendar.get(Calendar.MONTH)]
        return "$month $day, ${calendar.get(Calendar.YEAR)}"
    }
}
