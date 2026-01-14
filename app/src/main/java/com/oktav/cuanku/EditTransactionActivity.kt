package com.oktav.cuanku

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.oktav.cuanku.data.AppDatabase
import com.oktav.cuanku.data.Transaksi
import kotlinx.coroutines.launch

class EditTransactionActivity : AppCompatActivity() {

    private lateinit var etJudul: TextInputEditText
    private lateinit var etNominal: TextInputEditText
    private lateinit var etKategori: TextInputEditText
    private lateinit var btnSimpan: MaterialButton
    private lateinit var btnHapus: MaterialButton

    private var transaksi: Transaksi? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_edit_transaction)

        transaksi = intent.getSerializableExtra("transaksi") as? Transaksi

        if (transaksi == null) {
            Toast.makeText(this, "Data tidak ditemukan", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        etJudul = findViewById(R.id.etJudul)
        etNominal = findViewById(R.id.etNominal)
        etKategori = findViewById(R.id.etKategori)
        btnSimpan = findViewById(R.id.btnSimpan)
        btnHapus = findViewById(R.id.btnHapus)

        etJudul.setText(transaksi!!.judul)
        etNominal.setText(transaksi!!.nominal.toString())
        etKategori.setText(transaksi!!.kategori)

        val rgTipe = findViewById<android.widget.RadioGroup>(R.id.rgTipe)
        if (transaksi!!.tipe == "Pemasukan") {
            rgTipe.check(R.id.rbPemasukan)
        } else {
            rgTipe.check(R.id.rbPengeluaran)
        }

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

            val updated = transaksi!!.copy(
                judul = judul,
                nominal = nominal,
                kategori = kategori,
                tipe = tipe
            )

            lifecycleScope.launch {
                AppDatabase.getDatabase(this@EditTransactionActivity).transaksiDao().update(updated)
                Toast.makeText(this@EditTransactionActivity, "Transaksi diperbarui", Toast.LENGTH_SHORT).show()
                finish()
            }
        }

        btnHapus.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Hapus transaksi")
                .setMessage("Yakin ingin menghapus transaksi ini?")
                .setPositiveButton("Hapus") { _, _ ->
                    lifecycleScope.launch {
                        AppDatabase.getDatabase(this@EditTransactionActivity).transaksiDao().delete(transaksi!!)
                        Toast.makeText(this@EditTransactionActivity, "Transaksi dihapus", Toast.LENGTH_SHORT).show()
                        finish()
                    }
                }
                .setNegativeButton("Batal", null)
                .show()
        }
    }
}
