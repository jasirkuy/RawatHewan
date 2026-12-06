package com.trpl.rawathewan.ui.harini

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.trpl.rawathewan.R
import com.trpl.rawathewan.data.model.RiwayatLengkap
import com.trpl.rawathewan.databinding.ItemRiwayatBinding
import com.trpl.rawathewan.ui.jadwal.JadwalAdapter
import com.trpl.rawathewan.util.Waktu

class RiwayatAdapter : ListAdapter<RiwayatLengkap, RiwayatAdapter.VH>(Selisih) {

    inner class VH(val b: ItemRiwayatBinding) : RecyclerView.ViewHolder(b.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH =
        VH(ItemRiwayatBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: VH, position: Int) {
        val r = getItem(position)
        with(holder.b) {
            tvTanggalRiwayat.text = Waktu.tanggalPendek(r.riwayat.tanggal)
            tvJamRiwayat.text = r.jam
            tvHewanRiwayat.text = r.namaHewan
            tvPakanRiwayat.text = root.context.getString(
                R.string.format_pakan_porsi, JadwalAdapter.teksGram(r.porsiGram), r.namaPakan
            )
        }
    }

    object Selisih : DiffUtil.ItemCallback<RiwayatLengkap>() {
        override fun areItemsTheSame(a: RiwayatLengkap, b: RiwayatLengkap) = a.riwayat.id == b.riwayat.id
        override fun areContentsTheSame(a: RiwayatLengkap, b: RiwayatLengkap) = a == b
    }
}