package com.trpl.rawathewan.ui.pakan

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.trpl.rawathewan.R
import com.trpl.rawathewan.data.remote.ProdukPakan
import com.trpl.rawathewan.databinding.ItemPakanBinding

class PakanAdapter(
    private val saatDiklik: (ProdukPakan) -> Unit
) : ListAdapter<ProdukPakan, PakanAdapter.Holder>(PEMBANDING) {

    inner class Holder(val b: ItemPakanBinding) : RecyclerView.ViewHolder(b.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder =
        Holder(ItemPakanBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val p = getItem(position)
        val ctx = holder.b.root.context
        with(holder.b) {
            tvNamaProduk.text = p.nama
            tvMerek.text = p.merek.ifBlank { ctx.getString(R.string.merek_tidak_ada) }
            tvKkal.text = p.kkalPer100g?.let { ctx.getString(R.string.format_kkal_100g, it) }
                ?: ctx.getString(R.string.kkal_tidak_ada)
            tvKkal.alpha = if (p.kkalPer100g == null) 0.6f else 1f

            if (p.gambar.isBlank()) {
                Glide.with(root).clear(imgProduk)
            } else {
                Glide.with(root).load(p.gambar).centerCrop().into(imgProduk)
            }
            root.setOnClickListener { saatDiklik(p) }
        }
    }

    companion object {
        private val PEMBANDING = object : DiffUtil.ItemCallback<ProdukPakan>() {
            override fun areItemsTheSame(lama: ProdukPakan, baru: ProdukPakan) =
                lama.kode == baru.kode && lama.nama == baru.nama

            override fun areContentsTheSame(lama: ProdukPakan, baru: ProdukPakan) = lama == baru
        }
    }
}