package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "transactions")
data class Transaction(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val amount: Double,
    val type: String, // "EXPENSE" or "INCOME"
    val category: String, // e.g. "Groceries", "Utilities", "Entertainment", "Education", "Shopping", "Housing", "Other"
    val description: String,
    val timestamp: Long = System.currentTimeMillis(),
    val memberId: Int // 1, 2, 3, or 4
)

@Entity(tableName = "monthly_budgets")
data class MonthlyBudget(
    @PrimaryKey val category: String,
    val limitAmount: Double
)

@Entity(tableName = "savings_goals")
data class SavingsGoal(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val targetAmount: Double,
    val currentAmount: Double = 0.0,
    val targetDate: Long = System.currentTimeMillis() + (30L * 24 * 60 * 60 * 1000) // 30 days default
)

@Entity(tableName = "bill_reminders")
data class BillReminder(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val amount: Double,
    val dueDate: Long,
    val isPaid: Boolean = false,
    val category: String,
    val memberId: Int // 1, 2, 3, or 4
)

@Entity(tableName = "family_notifications")
data class FamilyNotification(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val content: String,
    val timestamp: Long = System.currentTimeMillis(),
    val type: String = "INFO", // "INFO", "WARNING", "SUCCESS", "BILL"
    val isRead: Boolean = false
)

data class FamilyMember(
    val id: Int,
    val name: String,
    val role: String, // "Parent" (Supervising) or "Child" (Monitored)
    val avatarEmoji: String, // "👨", "👩", "👧", "👦"
    val colorHex: String, // Color hex
    val spendingLimit: Double // children card limit
) {
    companion object {
        val members = listOf(
            FamilyMember(1, "John", "Parent", "👨", "#2196F3", -1.0),
            FamilyMember(2, "Sarah", "Parent", "👩", "#E91E63", -1.0),
            FamilyMember(3, "Emily", "Child", "👧", "#9C27B0", 150.0), // $150 cap
            FamilyMember(4, "Tommy", "Child", "👦", "#4CAF50", 80.0) // $80 cap
        )

        fun getById(id: Int): FamilyMember {
            return members.find { it.id == id } ?: members[0]
        }
    }
}
