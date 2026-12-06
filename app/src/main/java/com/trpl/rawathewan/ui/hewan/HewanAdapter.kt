package com.trpl.rawathewan.ui.hewan

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.trpl.rawathewan.R
import com.trpl.rawathewan.data.model.Hewan
import com.trpl.rawathewan.databinding.ItemHewanBinding

class HewanAdapter(
    private val saatDiklik: (Hewan) -> Unit
) : ListAdapter<Hewan, HewanAdapter.Holder>(PEMBANDING) {

    inner class Holder(val b: ItemHewanBinding) : RecyclerView.ViewHolder(b.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder =
        Holder(ItemHewanBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val h = getItem(position)
        with(holder.b) {
            tvInisial.text = h.inisial()
            tvNama.text = h.nama
            tvJenis.text = h.jenis
            tvDetail.text = root.context.getString(
                R.string.format_detail_hewan,
                h.beratKg, h.umurTeks(),
                root.context.getString(if (h.steril) R.string.steril else R.string.belum_steril)
            )
            root.setOnClickListener { saatDiklik(h) }
        }
    }

    companion object {
        private val PEMBANDING = object : DiffUtil.ItemCallback<Hewan>() {
            override fun areItemsTheSame(lama: Hewan, baru: Hewan) = lama.id == baru.id
            override fun areContentsTheSame(lama: Hewan, baru: Hewan) = lama == baru
        }
    }
}