package com.kivi.kivigalaxyapp.data.repository

import android.util.Log
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.Source
import com.kivi.kivigalaxyapp.data.model.Signal
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SignalRepository @Inject constructor(
    private val firestore: FirebaseFirestore
) {
    private val TAG = "SignalRepository"

    fun observeSignals(userId: String): Flow<List<Signal>> {
        if (userId.isBlank()) return flowOf(emptyList())
        
        return callbackFlow {
            val listener = firestore
                .collection("users").document(userId)
                .collection("signals")
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .limit(20)
                .addSnapshotListener { snap, err ->
                    if (err != null) { 
                        Log.e(TAG, "Error observing signals", err)
                        // If it's just an offline error, don't close the flow, 
                        // as we might still get cached results from snap later.
                        if (err.code != FirebaseFirestoreException.Code.UNAVAILABLE) {
                            return@addSnapshotListener 
                        }
                    }
                    val signals = snap?.toObjects(Signal::class.java) ?: emptyList()
                    trySend(signals)
                }
            awaitClose { listener.remove() }
        }
    }

    fun observeUnreadCount(userId: String): Flow<Int> {
        if (userId.isBlank()) return flowOf(0)
        
        return callbackFlow {
            val listener = firestore
                .collection("users").document(userId)
                .collection("signals")
                .whereEqualTo("isRead", false)
                .addSnapshotListener { snap, err ->
                    if (err != null) {
                        Log.e(TAG, "Error observing unread count", err)
                        return@addSnapshotListener
                    }
                    trySend(snap?.size() ?: 0)
                }
            awaitClose { listener.remove() }
        }
    }

    suspend fun markAllRead(userId: String) {
        if (userId.isBlank()) return
        
        try {
            val batch = firestore.batch()
            // Using Source.DEFAULT to handle offline scenario gracefully
            val unread = try {
                firestore
                    .collection("users").document(userId)
                    .collection("signals")
                    .whereEqualTo("isRead", false)
                    .get(Source.DEFAULT).await()
            } catch (e: Exception) {
                Log.w(TAG, "Offline: Could not fetch unread signals for marking read")
                null
            }

            unread?.documents?.forEach { doc ->
                batch.update(doc.reference, "isRead", true)
            }
            batch.commit().await()
        } catch (e: Exception) {
            Log.e(TAG, "Failed to mark all read", e)
        }
    }

    suspend fun createSignal(toUserId: String, signal: Signal) {
        if (toUserId.isBlank()) return
        
        try {
            firestore
                .collection("users").document(toUserId)
                .collection("signals")
                .document(signal.id)
                .set(signal).await()
        } catch (e: Exception) {
            Log.e(TAG, "Failed to create signal (queued locally if offline)", e)
        }
    }

    suspend fun loadMoreSignals(
        userId: String,
        lastDoc: DocumentSnapshot
    ): PaginatedSignals {
        if (userId.isBlank()) return PaginatedSignals(emptyList(), null)
        
        return try {
            val snap = firestore
                .collection("users").document(userId)
                .collection("signals")
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .startAfter(lastDoc)
                .limit(20)
                .get(Source.DEFAULT).await()

            PaginatedSignals(
                signals = snap.toObjects(Signal::class.java),
                lastDocument = snap.documents.lastOrNull()
            )
        } catch (e: Exception) {
            Log.e(TAG, "Error loading more signals", e)
            PaginatedSignals(emptyList(), null)
        }
    }
}

data class PaginatedSignals(
    val signals: List<Signal>,
    val lastDocument: DocumentSnapshot?
)
