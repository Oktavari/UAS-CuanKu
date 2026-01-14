package com.oktav.cuanku.model

// Ini adalah wadah data untuk setiap transaksi
data class Transaction(
    val id: String,
    val description: String,
    val amount: Double,
    val type: String,
    val category: String,
    val date: String
)
