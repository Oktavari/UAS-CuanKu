package com.oktav.cuanku.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.imageview.ShapeableImageView
import com.oktav.cuanku.R
import com.oktav.cuanku.data.Transaksi

class TransaksiAdapter(
    private val onItemClick: (Transaksi) -> Unit
) : RecyclerView.Adapter<TransaksiAdapter.VH>() {

    private val items = mutableListOf<Transaksi>()

    fun submitList(newItems: List<Transaksi>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }

    fun getItemAt(position: Int): Transaksi {
        return items[position]
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.item_transaction, parent, false)
        return VH(v, onItemClick)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    class VH(
        itemView: View,
        private val onItemClick: (Transaksi) -> Unit
    ) : RecyclerView.ViewHolder(itemView) {

        private val imgType = itemView.findViewById<ShapeableImageView>(R.id.imgType)
        private val tvJudul = itemView.findViewById<TextView>(R.id.tvJudul)
        private val tvKategoriTanggal = itemView.findViewById<TextView>(R.id.tvKategoriTanggal)
        private val tvNominal = itemView.findViewById<TextView>(R.id.tvNominal)

        fun bind(t: Transaksi) {
            tvJudul.text = t.judul
            tvKategoriTanggal.text = "${t.kategori} • ${t.tanggal}"

            if (t.tipe == "Pemasukan") {
                tvNominal.text = "+ Rp ${formatNumber(t.nominal)}"
                tvNominal.setTextColor(itemView.context.getColor(R.color.income_green))
                imgType.setImageResource(R.drawable.ic_income)
                imgType.setColorFilter(itemView.context.getColor(R.color.income_green))
            } else {
                tvNominal.text = "- Rp ${formatNumber(t.nominal)}"
                tvNominal.setTextColor(itemView.context.getColor(R.color.expense_red))
                imgType.setImageResource(R.drawable.ic_expense)
                imgType.setColorFilter(itemView.context.getColor(R.color.expense_red))
            }

            itemView.setOnClickListener {
                onItemClick(t)
            }
        }

        private fun formatNumber(number: Double): String {
            return String.format("%,.0f", number).replace(',', '.')
        }
    }
}
