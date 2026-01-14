package com.oktav.cuanku

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.oktav.cuanku.data.AppDatabase
import com.oktav.cuanku.data.Transaksi
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class AddTransactionActivity : AppCompatActivity() {

    private lateinit var etJudul: TextInputEditText
    private lateinit var etNominal: TextInputEditText
    private lateinit var etKategori: TextInputEditText
    private lateinit var btnSimpan: MaterialButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_transaction)

        etJudul = findViewById(R.id.etJudul)
        etNominal = findViewById(R.id.etNominal)
        etKategori = findViewById(R.id.etKategori)
        btnSimpan = findViewById(R.id.btnSimpan)

        val rgTipe = findViewById<android.widget.RadioGroup>(R.id.rgTipe)

        btnSimpan.setOnClickListener {
            val judul = etJudul.text.toString().trim()
            val nominalStr = etNominal.text.toString().trim()
            val kategori = etKategori.text.toString().trim().ifEmpty { "Umum" }

            if (judul.isEmpty() || nominalStr.isEmpty()) {
                Toast.makeText(this, "Judul dan nominal harus diisi", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val nominal = nominalStr.toDoubleOrNull() ?: 0.0
            val tipe = if (rgTipe.checkedRadioButtonId == R.id.rbPemasukan) "Pemasukan" else "Pengeluaran"
            val tanggal = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())

            val transaksi = Transaksi(
                judul = judul,
                nominal = nominal,
                kategori = kategori,
                tipe = tipe,
                tanggal = tanggal
            )

            lifecycleScope.launch {
                AppDatabase.getDatabase(this@AddTransactionActivity).transaksiDao().insert(transaksi)
                Toast.makeText(this@AddTransactionActivity, "Transaksi disimpan", Toast.LENGTH_SHORT).show()
                finish()
            }
        }
    }
}
