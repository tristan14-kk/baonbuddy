package com.mobdev.baonbuddy.data.firebase

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestore
import com.mobdev.baonbuddy.data.database.entity.GoalEntity
import com.mobdev.baonbuddy.data.database.entity.TransactionEntity
import com.mobdev.baonbuddy.data.database.entity.UserEntity
import kotlinx.coroutines.tasks.await

class FirebaseManager {

    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()

    // Current user
    val currentUser: FirebaseUser?
        get() = auth.currentUser

    val isLoggedIn: Boolean
        get() = currentUser != null

    // Sign out
    fun signOut() {
        auth.signOut()
    }

    // ==================== USER ====================

    suspend fun saveUserToFirestore(user: UserEntity) {
        currentUser?.let { firebaseUser ->
            val userData = hashMapOf(
                "name" to user.name,
                "avatarResId" to user.avatarResId,
                "balance" to user.balance,
                "joinDate" to user.joinDate,
                "isPinEnabled" to user.isPinEnabled
            )
            firestore.collection("users")
                .document(firebaseUser.uid)
                .set(userData)
                .await()
        }
    }

    suspend fun getUserFromFirestore(): Map<String, Any>? {
        return currentUser?.let { firebaseUser ->
            val doc = firestore.collection("users")
                .document(firebaseUser.uid)
                .get()
                .await()
            doc.data
        }
    }

    // ==================== TRANSACTIONS ====================

    suspend fun saveTransactionToFirestore(transaction: TransactionEntity) {
        currentUser?.let { firebaseUser ->
            val transactionData = hashMapOf(
                "id" to transaction.id,
                "title" to transaction.title,
                "amount" to transaction.amount,
                "isIncome" to transaction.isIncome,
                "category" to transaction.category,
                "timestamp" to transaction.timestamp
            )
            firestore.collection("users")
                .document(firebaseUser.uid)
                .collection("transactions")
                .document(transaction.id.toString())
                .set(transactionData)
                .await()
        }
    }

    suspend fun getTransactionsFromFirestore(): List<Map<String, Any>> {
        val transactions = mutableListOf<Map<String, Any>>()
        currentUser?.let { firebaseUser ->
            val snapshot = firestore.collection("users")
                .document(firebaseUser.uid)
                .collection("transactions")
                .get()
                .await()
            for (doc in snapshot.documents) {
                doc.data?.let { transactions.add(it) }
            }
        }
        return transactions
    }

    suspend fun deleteTransactionFromFirestore(transactionId: Int) {
        currentUser?.let { firebaseUser ->
            firestore.collection("users")
                .document(firebaseUser.uid)
                .collection("transactions")
                .document(transactionId.toString())
                .delete()
                .await()
        }
    }

    // ==================== GOALS ====================

    suspend fun saveGoalToFirestore(goal: GoalEntity) {
        currentUser?.let { firebaseUser ->
            val goalData = hashMapOf(
                "id" to goal.id,
                "name" to goal.name,
                "targetAmount" to goal.targetAmount,
                "savedAmount" to goal.savedAmount,
                "targetDate" to goal.targetDate,
                "createdAt" to goal.createdAt
            )
            firestore.collection("users")
                .document(firebaseUser.uid)
                .collection("goals")
                .document(goal.id.toString())
                .set(goalData)
                .await()
        }
    }

    suspend fun getGoalsFromFirestore(): List<Map<String, Any>> {
        val goals = mutableListOf<Map<String, Any>>()
        currentUser?.let { firebaseUser ->
            val snapshot = firestore.collection("users")
                .document(firebaseUser.uid)
                .collection("goals")
                .get()
                .await()
            for (doc in snapshot.documents) {
                doc.data?.let { goals.add(it) }
            }
        }
        return goals
    }

    suspend fun deleteGoalFromFirestore(goalId: Int) {
        currentUser?.let { firebaseUser ->
            firestore.collection("users")
                .document(firebaseUser.uid)
                .collection("goals")
                .document(goalId.toString())
                .delete()
                .await()
        }
    }

    // ==================== SYNC ALL DATA ====================

    suspend fun syncUserBalance(balance: Double) {
        currentUser?.let { firebaseUser ->
            firestore.collection("users")
                .document(firebaseUser.uid)
                .update("balance", balance)
                .await()
        }
    }
}