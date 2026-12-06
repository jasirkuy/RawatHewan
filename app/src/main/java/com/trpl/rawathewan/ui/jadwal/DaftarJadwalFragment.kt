package com.trpl.rawathewan.ui.jadwal

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.snackbar.Snackbar
import com.trpl.rawathewan.R
import com.trpl.rawathewan.data.model.JadwalPakan
import com.trpl.rawathewan.databinding.FragmentDaftarJadwalBinding

class DaftarJadwalFragment : Fragment() {

    private var _binding: FragmentDaftarJadwalBinding? = null
    private val binding get() = _binding!!

    private val vm: JadwalViewModel by activityViewModels()

    private val adapter by lazy {
        JadwalAdapter(
            saatDiklik = { bukaForm(it.jadwal) },
            saatAktifBerubah = { jadwal, aktif -> vm.ubahAktif(jadwal, aktif) }
        )
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDaftarJadwalBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.rvJadwal.layoutManager = LinearLayoutManager(requireContext())
        binding.rvJadwal.adapter = adapter

        binding.fabTambahJadwal.setOnClickListener {
            findNavController().navigate(DaftarJadwalFragmentDirections.actionJadwalKeForm())
        }

        pasangGeserHapus()

        vm.daftar.observe(viewLifecycleOwner) { data ->
            adapter.submitList(data)
            val kosong = data.isEmpty()
            binding.tvKosong.visibility = if (kosong) View.VISIBLE else View.GONE
            binding.rvJadwal.visibility = if (kosong) View.GONE else View.VISIBLE
        }
    }

    private fun pasangGeserHapus() {
        val bantuan = ItemTouchHelper(object : ItemTouchHelper.SimpleCallback(
            0, ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT
        ) {
            override fun onMove(
                rv: RecyclerView, vh: RecyclerView.ViewHolder, target: RecyclerView.ViewHolder
            ): Boolean = false

            override fun onSwiped(vh: RecyclerView.ViewHolder, arah: Int) {
                val posisi = vh.bindingAdapterPosition
                if (posisi == RecyclerView.NO_POSITION) return

                val dihapus = adapter.currentList[posisi].jadwal
                vm.hapus(dihapus)

                Snackbar.make(binding.root, R.string.pesan_jadwal_dihapus, Snackbar.LENGTH_LONG)
                    .setAnchorView(binding.fabTambahJadwal)
                    .setAction(R.string.tombol_batal) { vm.kembalikan(dihapus) }
                    .show()
            }
        })
        bantuan.attachToRecyclerView(binding.rvJadwal)
    }

    private fun bukaForm(j: JadwalPakan) {
        findNavController().navigate(DaftarJadwalFragmentDirections.actionJadwalKeForm(j))
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding.rvJadwal.adapter = null
        _binding = null
    }
}