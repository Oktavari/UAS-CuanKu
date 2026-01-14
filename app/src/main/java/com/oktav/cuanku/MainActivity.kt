package com.oktav.cuanku

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.addTextChangedListener
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.chip.ChipGroup
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.textfield.TextInputEditText
import com.oktav.cuanku.adapter.TransaksiAdapter
import com.oktav.cuanku.data.AppDatabase
import com.oktav.cuanku.data.Transaksi
import com.oktav.cuanku.utils.SessionManager
import com.oktav.cuanku.viewmodel.MainViewModel
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var tvTotalBalance: TextView
    private lateinit var tvIncome: TextView
    private lateinit var tvExpense: TextView
    private lateinit var imgLogout: ImageView
    private lateinit var fabAdd: ExtendedFloatingActionButton
    private lateinit var rvTransactions: RecyclerView
    private lateinit var emptyState: View
    private lateinit var etSearch: TextInputEditText
    private lateinit var chipGroupFilter: ChipGroup

    private lateinit var transaksiAdapter: TransaksiAdapter
    private lateinit var sessionManager: SessionManager
    private val mainViewModel: MainViewModel by viewModels()

    private var allTransactions = listOf<Transaksi>()
    private var currentFilter = "Semua"
    private var searchQuery = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        sessionManager = SessionManager(this)
        if (!sessionManager.isLoggedIn()) {
            moveToLogin()
            return
        }

        tvTotalBalance = findViewById(R.id.tvTotalBalance)
        tvIncome = findViewById(R.id.tvIncome)
        tvExpense = findViewById(R.id.tvExpense)
        imgLogout = findViewById(R.id.imgLogout)
        fabAdd = findViewById(R.id.fabAdd)
        rvTransactions = findViewById(R.id.rvTransactions)
        emptyState = findViewById(R.id.emptyState)
        etSearch = findViewById(R.id.etSearch)
        chipGroupFilter = findViewById(R.id.chipGroupFilter)

        transaksiAdapter = TransaksiAdapter { transaksi ->
            val intent = Intent(this, EditTransactionActivity::class.java)
            intent.putExtra("transaksi", transaksi)
            startActivity(intent)
        }
        rvTransactions.layoutManager = LinearLayoutManager(this)
        rvTransactions.adapter = transaksiAdapter

        imgLogout.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Logout")
                .setMessage("Yakin ingin keluar dari aplikasi?")
                .setPositiveButton("Ya") { _, _ ->
                    sessionManager.logout()
                    moveToLogin()
                }
                .setNegativeButton("Batal", null)
                .show()
        }

        fabAdd.setOnClickListener {
            startActivity(Intent(this, AddTransactionActivity::class.java))
        }

        mainViewModel.allTransaksi.observe(this) { list ->
            allTransactions = list
            applyFilter()
        }

        mainViewModel.totalPemasukan.observe(this) { pemasukan ->
            val masuk = pemasukan ?: 0.0
            tvIncome.text = "Rp ${formatRupiah(masuk)}"

            mainViewModel.totalPengeluaran.observe(this) { pengeluaran ->
                val keluar = pengeluaran ?: 0.0
                tvExpense.text = "Rp ${formatRupiah(keluar)}"

                val saldo = masuk - keluar
                tvTotalBalance.text = "Rp ${formatRupiah(saldo)}"
            }
        }

        chipGroupFilter.setOnCheckedStateChangeListener { _, checkedIds ->
            currentFilter = when (checkedIds.firstOrNull()) {
                R.id.chipIncome -> "Pemasukan"
                R.id.chipExpense -> "Pengeluaran"
                else -> "Semua"
            }
            applyFilter()
        }

        etSearch.addTextChangedListener { text ->
            searchQuery = text.toString()
            applyFilter()
        }

        val itemTouchHelper = ItemTouchHelper(object : ItemTouchHelper.SimpleCallback(
            0, ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT
        ) {
            override fun onMove(
                rv: RecyclerView,
                vh: RecyclerView.ViewHolder,
                target: RecyclerView.ViewHolder
            ): Boolean = false

            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                val position = viewHolder.adapterPosition
                val transaksi = transaksiAdapter.getItemAt(position)

                lifecycleScope.launch {
                    AppDatabase.getDatabase(this@MainActivity).transaksiDao().delete(transaksi)

                    Snackbar.make(
                        findViewById(android.R.id.content),
                        "Transaksi dihapus",
                        Snackbar.LENGTH_LONG
                    ).setAction("UNDO") {
                        lifecycleScope.launch {
                            AppDatabase.getDatabase(this@MainActivity).transaksiDao().insert(transaksi)
                        }
                    }.show()
                }
            }
        })
        itemTouchHelper.attachToRecyclerView(rvTransactions)
    }

    private fun applyFilter() {
        var filtered = allTransactions

        filtered = when (currentFilter) {
            "Pemasukan" -> filtered.filter { it.tipe == "Pemasukan" }
            "Pengeluaran" -> filtered.filter { it.tipe == "Pengeluaran" }
            else -> filtered
        }

        if (searchQuery.isNotEmpty()) {
            filtered = filtered.filter {
                it.judul.contains(searchQuery, ignoreCase = true) ||
                        it.kategori.contains(searchQuery, ignoreCase = true)
            }
        }

        if (filtered.isEmpty()) {
            rvTransactions.visibility = View.GONE
            emptyState.visibility = View.VISIBLE
        } else {
            rvTransactions.visibility = View.VISIBLE
            emptyState.visibility = View.GONE
            transaksiAdapter.submitList(filtered)
        }
    }

    private fun formatRupiah(number: Double): String {
        return String.format("%,.0f", number).replace(',', '.')
    }

    private fun moveToLogin() {
        startActivity(Intent(this, LoginActivity::class.java))
        finish()
    }
}
