package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface TransactionDao {
    @Query("SELECT * FROM transactions ORDER BY timestamp DESC")
    fun getAllTransactions(): Flow<List<Transaction>>

    @Query("SELECT * FROM transactions WHERE memberId = :memberId ORDER BY timestamp DESC")
    fun getTransactionsByMember(memberId: Int): Flow<List<Transaction>>

    @Query("SELECT * FROM transactions WHERE category = :category ORDER BY timestamp DESC")
    fun getTransactionsByCategory(category: String): Flow<List<Transaction>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(transaction: Transaction)

    @Delete
    suspend fun deleteTransaction(transaction: Transaction)

    @Query("DELETE FROM transactions WHERE id = :id")
    suspend fun deleteTransactionById(id: Int)
}

@Dao
interface BudgetDao {
    @Query("SELECT * FROM monthly_budgets")
    fun getAllBudgets(): Flow<List<MonthlyBudget>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBudget(budget: MonthlyBudget)

    @Query("DELETE FROM monthly_budgets WHERE category = :category")
    suspend fun deleteBudgetByCategory(category: String)
}

@Dao
interface SavingsGoalDao {
    @Query("SELECT * FROM savings_goals")
    fun getAllGoals(): Flow<List<SavingsGoal>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGoal(goal: SavingsGoal)

    @Query("UPDATE savings_goals SET currentAmount = :currentAmount WHERE id = :id")
    suspend fun updateGoalProgress(id: Int, currentAmount: Double)

    @Delete
    suspend fun deleteGoal(goal: SavingsGoal)
}

@Dao
interface BillReminderDao {
    @Query("SELECT * FROM bill_reminders ORDER BY dueDate ASC")
    fun getAllBillReminders(): Flow<List<BillReminder>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBillReminder(bill: BillReminder)

    @Query("UPDATE bill_reminders SET isPaid = :isPaid WHERE id = :id")
    suspend fun updateBillPaymentStatus(id: Int, isPaid: Boolean)

    @Delete
    suspend fun deleteBillReminder(bill: BillReminder)
}

@Dao
interface NotificationDao {
    @Query("SELECT * FROM family_notifications ORDER BY timestamp DESC")
    fun getAllNotifications(): Flow<List<FamilyNotification>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotification(notification: FamilyNotification)

    @Query("UPDATE family_notifications SET isRead = 1 WHERE id = :id")
    suspend fun markAsRead(id: Int)

    @Query("DELETE FROM family_notifications")
    suspend fun clearAllNotifications()
}
