package com.example.pastelpaylife1.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "payment_transactions",
    indices = [Index(value = ["hash"], unique = true)]
)
data class PaymentTransaction(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestamp: Long = System.currentTimeMillis(),
    val sourcePackage: String,
    val sourceLabel: String,
    val sender: String,
    val amount: Double,
    val currency: String,
    val rawTitle: String,
    val rawText: String,
    val hash: String
)
