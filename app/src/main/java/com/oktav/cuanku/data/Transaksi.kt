package com.oktav.cuanku.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.io.Serializable

@Entity(tableName = "transaksi_table")
data class Transaksi(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val judul: String,
    val nominal: Double,
    val tipe: String,
    val kategori: String,
    val tanggal: String
) : Serializable
