package com.example.data

import kotlinx.coroutines.flow.Flow

class HomeFlowRepository(private val db: AppDatabase) {

    val allTransactions: Flow<List<Transaction>> = db.transactionDao.getAllTransactions()
    
    fun getTransactionsByMember(memberId: Int): Flow<List<Transaction>> =
        db.transactionDao.getTransactionsByMember(memberId)

    fun getTransactionsByCategory(category: String): Flow<List<Transaction>> =
        db.transactionDao.getTransactionsByCategory(category)

    suspend fun insertTransaction(transaction: Transaction) {
        db.transactionDao.insertTransaction(transaction)
    }

    suspend fun deleteTransaction(transaction: Transaction) {
        db.transactionDao.deleteTransaction(transaction)
    }

    suspend fun deleteTransactionById(id: Int) {
        db.transactionDao.deleteTransactionById(id)
    }

    // Budgets
    val allBudgets: Flow<List<MonthlyBudget>> = db.budgetDao.getAllBudgets()

    suspend fun insertBudget(budget: MonthlyBudget) {
        db.budgetDao.insertBudget(budget)
    }

    suspend fun deleteBudgetByCategory(category: String) {
        db.budgetDao.deleteBudgetByCategory(category)
    }

    // Savings Goals
    val allGoals: Flow<List<SavingsGoal>> = db.savingsGoalDao.getAllGoals()

    suspend fun insertGoal(goal: SavingsGoal) {
        db.savingsGoalDao.insertGoal(goal)
    }

    suspend fun updateGoalProgress(id: Int, currentAmount: Double) {
        db.savingsGoalDao.updateGoalProgress(id, currentAmount)
    }

    suspend fun deleteGoal(goal: SavingsGoal) {
        db.savingsGoalDao.deleteGoal(goal)
    }

    // Bill Reminders
    val allBillReminders: Flow<List<BillReminder>> = db.billReminderDao.getAllBillReminders()

    suspend fun insertBillReminder(bill: BillReminder) {
        db.billReminderDao.insertBillReminder(bill)
    }

    suspend fun updateBillPaymentStatus(id: Int, isPaid: Boolean) {
        db.billReminderDao.updateBillPaymentStatus(id, isPaid)
    }

    suspend fun deleteBillReminder(bill: BillReminder) {
        db.billReminderDao.deleteBillReminder(bill)
    }

    // Notifications
    val allNotifications: Flow<List<FamilyNotification>> = db.notificationDao.getAllNotifications()

    suspend fun insertNotification(notification: FamilyNotification) {
        db.notificationDao.insertNotification(notification)
    }

    suspend fun markNotificationAsRead(id: Int) {
        db.notificationDao.markAsRead(id)
    }

    suspend fun clearAllNotifications() {
        db.notificationDao.clearAllNotifications()
    }
}
