package com.example.data

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.UUID

class SavingsRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(expectedUserId: String? = null): String {
        val uid = auth.currentUser?.uid
            ?: throw IllegalStateException("লগইন করা নেই। অনুগ্রহ করে Gmail দিয়ে লগইন করুন।")
        if (expectedUserId != null && uid != expectedUserId) {
            throw IllegalStateException("অ্যাকাউন্ট পরিবর্তিত হয়েছে। অনুগ্রহ করে আবার চেষ্টা করুন।")
        }
        return uid
    }

    fun observeEntries(userId: String): Flow<List<SavingsEntry>> = flow {
        val uid = requireUserId(userId)
        val path = "users/$uid/entries"
        emitAll(
            db.collection("users").document(uid).collection("entries")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        SavingsEntry::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeSettings(userId: String): Flow<UserSettings?> = flow {
        val uid = requireUserId(userId)
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(
                            UserSettings::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    } else {
                        null
                    }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    /**
     * Atomically cuts one or more unique numbers (1..365) using a Firestore transaction.
     * Guarantees no number can be cut twice.
     */
    suspend fun cutNumbers(userId: String, numbers: List<Int>): Result<List<Int>> {
        val cleanNumbers = numbers.distinct().sortedDescending()
        val basePath = "users/$userId/entries"
        return try {
            val uid = requireUserId(userId)
            require(cleanNumbers.isNotEmpty()) { "অন্তত একটি নম্বর নির্বাচন করুন।" }
            require(cleanNumbers.all { it in 1..TOTAL_CHALLENGE_NUMBERS }) {
                "নম্বর অবশ্যই 1 থেকে 365-এর মধ্যে হতে হবে।"
            }

            val nowMs = System.currentTimeMillis()
            val cutDate = DhakaTime.currentDateKey(nowMs)
            val cutMonth = DhakaTime.currentMonthKey(nowMs)
            val cutTimeLabel = DhakaTime.formatCutTimestampLabel(nowMs)
            val batchId = if (cleanNumbers.size > 1) {
                "b_${UUID.randomUUID().toString().replace("-", "").take(16)}"
            } else {
                null
            }

            val entriesCollection = db.collection("users").document(uid).collection("entries")

            db.runTransaction { tx ->
                // Check none of the target numbers are already cut
                for (num in cleanNumbers) {
                    val ref = entriesCollection.document(num.toString())
                    val existing = tx.get(ref)
                    if (existing.exists()) {
                        throw IllegalStateException("নম্বর $num ইতিমধ্যেই কাটা হয়েছে।")
                    }
                }
                for (num in cleanNumbers) {
                    val ref = entriesCollection.document(num.toString())
                    val rawPayload = mutableMapOf<String, Any?>(
                        "userId" to uid,
                        "number" to num,
                        "amount" to num,
                        "cutDateDhaka" to cutDate,
                        "cutMonthDhaka" to cutMonth,
                        "cutTimeLabel" to cutTimeLabel,
                        "batchId" to batchId,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                    @Suppress("UNCHECKED_CAST")
                    val payload = rawPayload.filterValues { it != null } as Map<String, Any>
                    tx.set(ref, payload)
                }
            }.await()

            Result.success(cleanNumbers)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, basePath)
            Result.failure(e)
        }
    }

    suspend fun deleteNumbers(userId: String, numbers: List<Int>): Result<Unit> {
        val cleanNumbers = numbers.distinct().filter { it in 1..TOTAL_CHALLENGE_NUMBERS }
        val basePath = "users/$userId/entries"
        return try {
            val uid = requireUserId(userId)
            require(cleanNumbers.isNotEmpty()) { "মুছে ফেলার জন্য সঠিক নম্বর পাওয়া যায়নি।" }
            val entriesCollection = db.collection("users").document(uid).collection("entries")
            val batch = db.batch()
            for (num in cleanNumbers) {
                batch.delete(entriesCollection.document(num.toString()))
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, basePath)
            Result.failure(e)
        }
    }

    suspend fun resetAllEntries(userId: String): Result<Unit> {
        val basePath = "users/$userId/entries"
        return try {
            val uid = requireUserId(userId)
            val snapshot = db.collection("users").document(uid).collection("entries").get().await()
            val docs = snapshot.documents
            for (chunk in docs.chunked(400)) {
                val batch = db.batch()
                for (doc in chunk) {
                    batch.delete(doc.reference)
                }
                batch.commit().await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, basePath)
            Result.failure(e)
        }
    }

    suspend fun upsertSettings(userId: String, prefs: LocalPreferences): Result<Unit> {
        val docPath = "users/$userId"
        return try {
            val uid = requireUserId(userId)
            val docRef = db.collection("users").document(uid)
            val existing = docRef.get().await()
            if (existing.exists()) {
                docRef.update(
                    mapOf(
                        "backupEnabled" to prefs.backupEnabled,
                        "reminderEnabled" to prefs.reminderEnabled,
                        "reminderHour" to prefs.reminderHour.coerceIn(0, 23),
                        "reminderMinute" to prefs.reminderMinute.coerceIn(0, 59),
                        "themeMode" to prefs.themeMode.value,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "backupEnabled" to prefs.backupEnabled,
                        "reminderEnabled" to prefs.reminderEnabled,
                        "reminderHour" to prefs.reminderHour.coerceIn(0, 23),
                        "reminderMinute" to prefs.reminderMinute.coerceIn(0, 59),
                        "themeMode" to prefs.themeMode.value,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }
}
