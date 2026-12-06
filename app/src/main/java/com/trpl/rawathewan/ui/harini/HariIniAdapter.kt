package com.trpl.rawathewan.ui.harini

import android.graphics.Paint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.trpl.rawathewan.data.model.JadwalLengkap
import com.trpl.rawathewan.databinding.ItemHariIniBinding
import com.trpl.rawathewan.ui.jadwal.JadwalAdapter

data class BarisHariIni(val data: JadwalLengkap, val sudah: Boolean)

class HariIniAdapter(
    private val saatCentang: (JadwalLengkap, Boolean) -> Unit
) : androidx.recyclerview.widget.ListAdapter<BarisHariIni, HariIniAdapter.VH>(Selisih) {

    inner class VH(val b: ItemHariIniBinding) : RecyclerView.ViewHolder(b.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH =
        VH(ItemHariIniBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: VH, position: Int) {
        val baris = getItem(position)
        val j = baris.data.jadwal

        with(holder.b) {
            tvJam.text = j.jam
            tvNamaHewan.text = baris.data.namaHewan
            tvPakan.text = root.context.getString(
                _root_ide_package_.com.trpl.rawathewan.R.string.format_pakan_porsi, JadwalAdapter.teksGram(j.porsiGram), j.namaPakan
            )

            tvNamaHewan.paintFlags =
                if (baris.sudah) tvNamaHewan.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
                else tvNamaHewan.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
            root.alpha = if (baris.sudah) 0.6f else 1f

            cbSudah.setOnCheckedChangeListener(null)
            cbSudah.isChecked = baris.sudah
            cbSudah.setOnCheckedChangeListener { _, centang -> saatCentang(baris.data, centang) }

            root.setOnClickListener { cbSudah.toggle() }
        }
    }

    object Selisih : DiffUtil.ItemCallback<BarisHariIni>() {
        override fun areItemsTheSame(a: BarisHariIni, b: BarisHariIni) =
            a.data.jadwal.id == b.data.jadwal.id

        override fun areContentsTheSame(a: BarisHariIni, b: BarisHariIni) = a == b
    }
}