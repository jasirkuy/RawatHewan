package com.trpl.rawathewan.ui.pakan

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import com.trpl.rawathewan.databinding.FragmentCariPakanBinding
import androidx.core.os.bundleOf
import androidx.navigation.fragment.findNavController
import com.trpl.rawathewan.R
import com.trpl.rawathewan.data.remote.ProdukPakan
import com.trpl.rawathewan.ui.jadwal.FormJadwalFragment

class CariPakanFragment : Fragment() {

    private var _binding: FragmentCariPakanBinding? = null
    private val binding get() = _binding!!

    private val vm: PakanViewModel by activityViewModels()

    private val adapter by lazy {
        PakanAdapter { if (modePilih()) kirimHasil(it) else tampilkanDetail(it) }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCariPakanBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.rvPakan.layoutManager = LinearLayoutManager(requireContext())
        binding.rvPakan.adapter = adapter

        val kata = vm.kataPencarian()
        if (kata.isNotEmpty()) binding.etCari.setText(kata)

        binding.tilCari.setEndIconOnClickListener { jalankanPencarian() }
        binding.etCari.setOnEditorActionListener { _, aksi, _ ->
            if (aksi == EditorInfo.IME_ACTION_SEARCH) {
                jalankanPencarian()
                true
            } else false
        }

        amatiData()
    }

    private fun jalankanPencarian() {
        val imm = requireContext().getSystemService(InputMethodManager::class.java)
        imm?.hideSoftInputFromWindow(binding.etCari.windowToken, 0)
        vm.cari(binding.etCari.text.toString())
    }

    private fun amatiData() {
        vm.hasil.observe(viewLifecycleOwner) { data ->
            adapter.submitList(data)
            perbaruiKeadaanKosong()
        }
        vm.sudahCari.observe(viewLifecycleOwner) { perbaruiKeadaanKosong() }

        vm.sedangMuat.observe(viewLifecycleOwner) { muat ->
            binding.progresMuat.visibility = if (muat) View.VISIBLE else View.GONE
            binding.tilCari.isEnabled = !muat
            perbaruiKeadaanKosong()
        }

        vm.pesanKesalahan.observe(viewLifecycleOwner) { pesan ->
            if (pesan == null) return@observe
            Snackbar.make(binding.root, pesan, Snackbar.LENGTH_LONG)
                .setAction(R.string.tombol_coba_lagi) { jalankanPencarian() }
                .show()
            vm.pesanSudahDitampilkan()
        }
    }

    private fun perbaruiKeadaanKosong() {
        val kosong = vm.hasil.value.isNullOrEmpty()
        val memuat = vm.sedangMuat.value == true
        val sudahCari = vm.sudahCari.value == true

        binding.tvPetunjuk.visibility = if (kosong && !memuat) View.VISIBLE else View.GONE
        binding.tvPetunjuk.setText(
            if (sudahCari) R.string.pesan_produk_kosong else R.string.petunjuk_awal
        )
        binding.rvPakan.visibility = if (kosong) View.GONE else View.VISIBLE
    }

    private fun modePilih(): Boolean =
        findNavController().currentDestination?.id == R.id.pilihPakanFragment

    private fun kirimHasil(p: ProdukPakan) {
        parentFragmentManager.setFragmentResult(
            FormJadwalFragment.KUNCI_HASIL_PAKAN,
            bundleOf(FormJadwalFragment.KUNCI_PRODUK to p)
        )
        findNavController().navigateUp()
    }

    private fun tampilkanDetail(p: ProdukPakan) {
        val kalori = p.kkalPer100g?.let { getString(R.string.format_kkal_100g, it) }
            ?: getString(R.string.kkal_tidak_ada)

        MaterialAlertDialogBuilder(requireContext())
            .setTitle(p.nama)
            .setMessage(
                getString(
                    R.string.format_detail_produk,
                    p.merek.ifBlank { getString(R.string.merek_tidak_ada) },
                    p.kode.ifBlank { getString(R.string.barcode_tidak_ada) },
                    kalori
                )
            )
            .setPositiveButton(R.string.tombol_tutup, null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding.rvPakan.adapter = null
        _binding = null
    }
}