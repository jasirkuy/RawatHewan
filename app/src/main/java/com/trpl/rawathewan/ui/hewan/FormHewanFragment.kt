package com.trpl.rawathewan.ui.hewan

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.google.android.material.textfield.TextInputLayout
import com.trpl.rawathewan.R
import com.trpl.rawathewan.data.model.Hewan
import com.trpl.rawathewan.databinding.FragmentFormHewanBinding

class FormHewanFragment : Fragment() {

    companion object {
        private const val NAMA_MIN = 2
        private const val BERAT_MAKS = 100.0
        private const val UMUR_MAKS_BULAN = 360
    }

    private var _binding: FragmentFormHewanBinding? = null
    private val binding get() = _binding!!

    private val args: FormHewanFragmentArgs by navArgs()
    private val vm: HewanViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentFormHewanBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.acJenis.setSimpleItems(resources.getStringArray(R.array.daftar_jenis))

        val lama = args.hewan
        if (lama != null) {
            (requireActivity() as AppCompatActivity).supportActionBar
                ?.setTitle(R.string.judul_ubah_hewan)
            binding.btnSimpan.setText(R.string.tombol_simpan_perubahan)
            if (savedInstanceState == null) isiFormulir(lama)
        }

        pasangPembersihError()
        binding.btnSimpan.setOnClickListener { simpan() }
        binding.btnBatal.setOnClickListener { findNavController().navigateUp() }
    }

    private fun isiFormulir(h: Hewan) {
        binding.etNama.setText(h.nama)
        binding.acJenis.setText(h.jenis, false)
        binding.etBerat.setText(h.beratKg.toString())
        binding.etUmur.setText(h.umurBulan.toString())
        binding.cbSteril.isChecked = h.steril
    }

    private fun pasangPembersihError() {
        bersihkanSaatFokus(binding.etNama, binding.tilNama)
        bersihkanSaatFokus(binding.acJenis, binding.tilJenis)
        bersihkanSaatFokus(binding.etBerat, binding.tilBerat)
        bersihkanSaatFokus(binding.etUmur, binding.tilUmur)
    }

    private fun bersihkanSaatFokus(kolom: View, pembungkus: TextInputLayout) {
        kolom.setOnFocusChangeListener { _, fokus -> if (fokus) pembungkus.error = null }
    }

    private fun validasi(): Boolean {
        var valid = true

        val nama = binding.etNama.text.toString().trim()
        if (nama.length < NAMA_MIN) {
            binding.tilNama.error = getString(R.string.error_nama)
            valid = false
        } else binding.tilNama.error = null

        if (binding.acJenis.text.toString().trim().isEmpty()) {
            binding.tilJenis.error = getString(R.string.error_jenis)
            valid = false
        } else binding.tilJenis.error = null

        val berat = binding.etBerat.text.toString().trim().replace(',', '.').toDoubleOrNull()
        if (berat == null || berat <= 0.0 || berat > BERAT_MAKS) {
            binding.tilBerat.error = getString(R.string.error_berat)
            valid = false
        } else binding.tilBerat.error = null

        val umur = binding.etUmur.text.toString().trim().toIntOrNull()
        if (umur == null || umur < 0 || umur > UMUR_MAKS_BULAN) {
            binding.tilUmur.error = getString(R.string.error_umur)
            valid = false
        } else binding.tilUmur.error = null

        return valid
    }

    private fun simpan() {
        if (!validasi()) return

        val lama = args.hewan
        val hewan = Hewan(
            id = lama?.id ?: 0,
            nama = binding.etNama.text.toString().trim(),
            jenis = binding.acJenis.text.toString().trim(),
            beratKg = binding.etBerat.text.toString().trim().replace(',', '.').toDouble(),
            umurBulan = binding.etUmur.text.toString().trim().toInt(),
            steril = binding.cbSteril.isChecked,
            foto = lama?.foto ?: ""
        )

        if (lama == null) vm.tambah(hewan) else vm.perbarui(hewan)

        Toast.makeText(requireContext(), R.string.pesan_tersimpan, Toast.LENGTH_SHORT).show()
        findNavController().navigateUp()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}