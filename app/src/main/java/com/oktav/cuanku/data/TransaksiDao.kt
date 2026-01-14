package com.oktav.cuanku.data

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update

@Dao
interface TransaksiDao {

    @Insert
    suspend fun insert(transaksi: Transaksi)

    @Update
    suspend fun update(transaksi: Transaksi)

    @Delete
    suspend fun delete(transaksi: Transaksi)

    @Query("SELECT * FROM transaksi_table ORDER BY id DESC")
    fun getAllTransaksi(): LiveData<List<Transaksi>>

    @Query("SELECT SUM(nominal) FROM transaksi_table WHERE tipe = 'Pemasukan'")
    fun getTotalPemasukan(): LiveData<Double>

    @Query("SELECT SUM(nominal) FROM transaksi_table WHERE tipe = 'Pengeluaran'")
    fun getTotalPengeluaran(): LiveData<Double>
}
