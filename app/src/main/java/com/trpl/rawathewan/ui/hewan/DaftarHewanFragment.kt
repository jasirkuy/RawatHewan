package com.trpl.rawathewan.ui.hewan

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.widget.addTextChangedListener
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.snackbar.Snackbar
import com.trpl.rawathewan.R
import com.trpl.rawathewan.data.model.Hewan
import com.trpl.rawathewan.databinding.FragmentDaftarHewanBinding

class DaftarHewanFragment : Fragment() {

    private var _binding: FragmentDaftarHewanBinding? = null
    private val binding get() = _binding!!

    private val vm: HewanViewModel by activityViewModels()

    private val adapter by lazy { HewanAdapter { bukaDetail(it) } }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDaftarHewanBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.rvHewan.layoutManager = LinearLayoutManager(requireContext())
        binding.rvHewan.adapter = adapter

        val kunci = vm.kunciPencarian()
        if (kunci.isNotEmpty()) binding.etCari.setText(kunci)
        binding.etCari.addTextChangedListener(
            onTextChanged = { teks, _, _, _ -> vm.cari(teks.toString()) }
        )

        binding.fabTambah.setOnClickListener {
            findNavController().navigate(DaftarHewanFragmentDirections.actionDaftarKeForm())
        }

        pasangGeserHapus()
        amatiData()
    }

    private fun amatiData() {
        vm.daftar.observe(viewLifecycleOwner) { data ->
            adapter.submitList(data)
            val kosong = data.isEmpty()
            binding.tvKosong.visibility = if (kosong) View.VISIBLE else View.GONE
            binding.rvHewan.visibility = if (kosong) View.GONE else View.VISIBLE
            binding.tvKosong.text = getString(
                if (vm.kunciPencarian().isBlank()) R.string.pesan_belum_ada_hewan
                else R.string.pesan_cari_kosong
            )
        }
        vm.jumlahSeluruh.observe(viewLifecycleOwner) {
            binding.tvJumlah.text = getString(R.string.format_jumlah_hewan, it)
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

                val dihapus = adapter.currentList[posisi]
                vm.hapus(dihapus)

                Snackbar.make(binding.root, R.string.pesan_hewan_dihapus, Snackbar.LENGTH_LONG)
                    .setAnchorView(binding.fabTambah)
                    .setAction(R.string.tombol_batal) { vm.kembalikan(dihapus) }
                    .show()
            }
        })
        bantuan.attachToRecyclerView(binding.rvHewan)
    }

    private fun bukaDetail(h: Hewan) {
        findNavController().navigate(DaftarHewanFragmentDirections.actionDaftarKeDetail(h))
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding.rvHewan.adapter = null
        _binding = null
    }
}