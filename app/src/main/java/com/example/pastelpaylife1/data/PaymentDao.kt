package com.example.pastelpaylife1.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface PaymentDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(transaction: PaymentTransaction): Long

    @Query("SELECT * FROM payment_transactions ORDER BY timestamp DESC")
    fun observeAll(): Flow<List<PaymentTransaction>>

    @Query("SELECT * FROM payment_transactions ORDER BY timestamp DESC LIMIT :limit")
    fun observeRecent(limit: Int = 100): Flow<List<PaymentTransaction>>

    @Query("SELECT * FROM payment_transactions WHERE timestamp >= :from AND timestamp <= :to ORDER BY timestamp DESC")
    fun observeRange(from: Long, to: Long): Flow<List<PaymentTransaction>>

    @Query("SELECT * FROM payment_transactions WHERE timestamp >= :from AND timestamp <= :to ORDER BY timestamp DESC")
    suspend fun getRangeOnce(from: Long, to: Long): List<PaymentTransaction>

    @Query("SELECT * FROM payment_transactions ORDER BY timestamp DESC")
    suspend fun getAllOnce(): List<PaymentTransaction>

    @Query("SELECT COALESCE(SUM(amount), 0.0) FROM payment_transactions WHERE timestamp >= :fromEpoch")
    fun observeTotalSince(fromEpoch: Long): Flow<Double>

    @Query("SELECT COUNT(*) FROM payment_transactions WHERE timestamp >= :fromEpoch")
    fun observeCountSince(fromEpoch: Long): Flow<Int>

    @Query("DELETE FROM payment_transactions")
    suspend fun clearAll()
}
