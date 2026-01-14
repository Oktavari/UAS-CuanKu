package com.oktav.cuanku.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import com.oktav.cuanku.data.AppDatabase
import com.oktav.cuanku.data.Transaksi

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val dao = AppDatabase.getDatabase(application).transaksiDao()

    val allTransaksi: LiveData<List<Transaksi>> = dao.getAllTransaksi()
    val totalPemasukan: LiveData<Double> = dao.getTotalPemasukan()
    val totalPengeluaran: LiveData<Double> = dao.getTotalPengeluaran()
}
