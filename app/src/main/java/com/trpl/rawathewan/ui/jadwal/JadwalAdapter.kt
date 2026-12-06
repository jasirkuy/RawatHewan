package com.trpl.rawathewan.ui.jadwal

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.trpl.rawathewan.R
import com.trpl.rawathewan.data.model.JadwalLengkap
import com.trpl.rawathewan.data.model.JadwalPakan
import com.trpl.rawathewan.databinding.ItemJadwalBinding

class JadwalAdapter(
    private val saatDiklik: (JadwalLengkap) -> Unit,
    private val saatAktifBerubah: (JadwalPakan, Boolean) -> Unit
) : ListAdapter<JadwalLengkap, JadwalAdapter.Holder>(PEMBANDING) {

    inner class Holder(val b: ItemJadwalBinding) : RecyclerView.ViewHolder(b.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder =
        Holder(ItemJadwalBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val item = getItem(position)
        val j = item.jadwal
        with(holder.b) {
            tvJam.text = j.jam
            tvNamaHewan.text = item.namaHewan
            tvPakan.text = root.context.getString(
                R.string.format_pakan, j.namaPakan, teksGram(j.porsiGram)
            )

            switchAktif.setOnCheckedChangeListener(null)
            switchAktif.isChecked = j.aktif
            switchAktif.setOnCheckedChangeListener { _, cek -> saatAktifBerubah(j, cek) }

            root.alpha = if (j.aktif) 1f else 0.5f
            root.setOnClickListener { saatDiklik(item) }
        }
    }

    companion object {
        fun teksGram(g: Double): String = if (g % 1.0 == 0.0) g.toInt().toString() else g.toString()

        private val PEMBANDING = object : DiffUtil.ItemCallback<JadwalLengkap>() {
            override fun areItemsTheSame(lama: JadwalLengkap, baru: JadwalLengkap) =
                lama.jadwal.id == baru.jadwal.id

            override fun areContentsTheSame(lama: JadwalLengkap, baru: JadwalLengkap) =
                lama == baru
        }
    }
}