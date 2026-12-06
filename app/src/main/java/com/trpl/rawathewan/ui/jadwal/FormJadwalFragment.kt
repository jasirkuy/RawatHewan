package com.trpl.rawathewan.ui.jadwal

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.os.BundleCompat
import androidx.core.widget.addTextChangedListener
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.timepicker.MaterialTimePicker
import com.google.android.material.timepicker.TimeFormat
import com.trpl.rawathewan.R
import com.trpl.rawathewan.data.model.Hewan
import com.trpl.rawathewan.data.model.JadwalPakan
import com.trpl.rawathewan.data.remote.ProdukPakan
import com.trpl.rawathewan.databinding.FragmentFormJadwalBinding
import com.trpl.rawathewan.ui.hewan.HewanViewModel
import com.trpl.rawathewan.util.KalkulatorKalori
import java.util.Locale
import kotlin.math.round

class FormJadwalFragment : Fragment() {

    companion object {
        const val KUNCI_HASIL_PAKAN = "pilih_pakan"
        const val KUNCI_PRODUK = "produk"

        private const val NAMA_MIN = 2
        private const val PORSI_MAKS = 2000.0
        private const val KKAL_MAKS = 900.0
    }

    private var _binding: FragmentFormJadwalBinding? = null
    private val binding get() = _binding!!

    private val args: FormJadwalFragmentArgs by navArgs()
    private val vmHewan: HewanViewModel by activityViewModels()
    private val vmJadwal: JadwalViewModel by activityViewModels()

    private var daftarHewan: List<Hewan> = emptyList()
    private var hewanTerpilihId: Long? = null
    private var saranPorsi: Double? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentFormJadwalBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val lama = args.jadwal
        if (lama != null) {
            (requireActivity() as AppCompatActivity).supportActionBar
                ?.setTitle(R.string.judul_ubah_jadwal)
            binding.btnSimpan.setText(R.string.tombol_simpan_perubahan)
            if (savedInstanceState == null) {
                hewanTerpilihId = lama.hewanId
                binding.etJam.setText(lama.jam)
                binding.etNamaPakan.setText(lama.namaPakan)
                binding.etPorsi.setText(JadwalAdapter.teksGram(lama.porsiGram))
                if (lama.kkalPer100g > 0.0) {
                    binding.etKkal.setText(JadwalAdapter.teksGram(lama.kkalPer100g))
                }
            }
        }

        amatiHewan()
        vmJadwal.daftar.observe(viewLifecycleOwner) { perbaruiSaran() }

        binding.acHewan.setOnItemClickListener { _, _, posisi, _ ->
            hewanTerpilihId = daftarHewan.getOrNull(posisi)?.id
            binding.tilHewan.error = null
            perbaruiSaran()
        }
        binding.etJam.setOnClickListener { tampilkanPemilihJam() }
        binding.etKkal.addTextChangedListener { perbaruiSaran() }

        binding.btnCariPakan.setOnClickListener {
            findNavController().navigate(FormJadwalFragmentDirections.actionFormKePilihPakan())
        }
        binding.btnPakaiSaran.setOnClickListener {
            saranPorsi?.let { binding.etPorsi.setText(teksBulat(it)) }
        }

        parentFragmentManager.setFragmentResultListener(
            KUNCI_HASIL_PAKAN, viewLifecycleOwner
        ) { _, hasil -> terimaProduk(hasil) }

        binding.btnSimpan.setOnClickListener { simpan() }
        binding.btnBatal.setOnClickListener { findNavController().navigateUp() }
    }

    private fun terimaProduk(hasil: Bundle) {
        val produk = BundleCompat.getParcelable(hasil, KUNCI_PRODUK, ProdukPakan::class.java)
            ?: return

        binding.etNamaPakan.setText(produk.nama)
        binding.tilNamaPakan.error = null

        val kkal = produk.kkalPer100g
        if (kkal != null) {
            binding.etKkal.setText(teksBulat(kkal))
            binding.tilKkal.error = null
        } else {
            binding.etKkal.setText("")
            Snackbar.make(binding.root, R.string.pesan_kkal_manual, Snackbar.LENGTH_LONG).show()
        }
    }

    private fun amatiHewan() {
        vmHewan.semuaHewan.observe(viewLifecycleOwner) { data ->
            daftarHewan = data
            binding.acHewan.setAdapter(
                ArrayAdapter(
                    requireContext(),
                    android.R.layout.simple_dropdown_item_1line,
                    data.map { it.nama }
                )
            )
            if (binding.acHewan.text.isNullOrBlank()) {
                val id = hewanTerpilihId
                data.firstOrNull { it.id == id }?.let { binding.acHewan.setText(it.nama, false) }
            }
            perbaruiSaran()
        }
    }

    private fun perbaruiSaran() {
        val b = _binding ?: return

        val hewan = daftarHewan.firstOrNull { it.id == idHewanTerpilih() }
        val kkal = b.etKkal.text.toString().trim().replace(',', '.').toDoubleOrNull()

        if (hewan == null || kkal == null || kkal <= 0.0 || kkal > KKAL_MAKS) {
            saranPorsi = null
            b.tvSaran.setText(R.string.saran_belum_ada)
            b.btnPakaiSaran.isEnabled = false
            return
        }

        val der = KalkulatorKalori.hitung(hewan).der
        val gramHari = KalkulatorKalori.gramPerHari(der, kkal)

        val idDiubah = args.jadwal?.id
        val lain = vmJadwal.daftar.value.orEmpty().count {
            it.jadwal.hewanId == hewan.id && it.jadwal.aktif && it.jadwal.id != idDiubah
        }
        val jumlah = lain + 1
        val porsi = KalkulatorKalori.porsiPerKali(gramHari, jumlah)

        saranPorsi = porsi
        b.tvSaran.text = getString(
            R.string.format_saran,
            hewan.nama, der, teksBulat(gramHari), jumlah, teksBulat(porsi)
        )
        b.btnPakaiSaran.isEnabled = true
    }

    private fun teksBulat(x: Double): String = JadwalAdapter.teksGram(round(x * 10) / 10)

    private fun tampilkanPemilihJam() {
        val awal = parseJam(binding.etJam.text.toString()) ?: (7 to 0)
        val pemilih = MaterialTimePicker.Builder()
            .setTimeFormat(TimeFormat.CLOCK_24H)
            .setHour(awal.first)
            .setMinute(awal.second)
            .setTitleText(R.string.judul_pilih_jam)
            .build()

        pemilih.addOnPositiveButtonClickListener {
            binding.etJam.setText(
                String.format(Locale.US, "%02d:%02d", pemilih.hour, pemilih.minute)
            )
            binding.tilJam.error = null
        }
        pemilih.show(childFragmentManager, "pilih_jam")
    }

    private fun parseJam(teks: String): Pair<Int, Int>? {
        val bagian = teks.trim().split(":")
        if (bagian.size != 2) return null
        val jam = bagian[0].toIntOrNull() ?: return null
        val menit = bagian[1].toIntOrNull() ?: return null
        return jam to menit
    }

    private fun idHewanTerpilih(): Long? {
        val nama = binding.acHewan.text.toString().trim()
        val id = hewanTerpilihId
        if (id != null && daftarHewan.any { it.id == id && it.nama == nama }) return id
        return daftarHewan.firstOrNull { it.nama == nama }?.id
    }

    private fun simpan() {
        var valid = true

        val hewanId = idHewanTerpilih()
        if (hewanId == null) {
            binding.tilHewan.error = getString(R.string.error_hewan)
            valid = false
        } else binding.tilHewan.error = null

        val jam = binding.etJam.text.toString().trim()
        if (parseJam(jam) == null) {
            binding.tilJam.error = getString(R.string.error_jam)
            valid = false
        } else binding.tilJam.error = null

        val namaPakan = binding.etNamaPakan.text.toString().trim()
        if (namaPakan.length < NAMA_MIN) {
            binding.tilNamaPakan.error = getString(R.string.error_nama_pakan)
            valid = false
        } else binding.tilNamaPakan.error = null

        val teksKkal = binding.etKkal.text.toString().trim().replace(',', '.')
        val kkal = if (teksKkal.isEmpty()) 0.0 else teksKkal.toDoubleOrNull()
        if (kkal == null || kkal < 0.0 || kkal > KKAL_MAKS) {
            binding.tilKkal.error = getString(R.string.error_kkal)
            valid = false
        } else binding.tilKkal.error = null

        val porsi = binding.etPorsi.text.toString().trim().replace(',', '.').toDoubleOrNull()
        if (porsi == null || porsi <= 0.0 || porsi > PORSI_MAKS) {
            binding.tilPorsi.error = getString(R.string.error_porsi)
            valid = false
        } else binding.tilPorsi.error = null

        if (!valid || hewanId == null || porsi == null || kkal == null) return

        val lama = args.jadwal
        val jadwal = JadwalPakan(
            id = lama?.id ?: 0,
            hewanId = hewanId,
            jam = jam,
            namaPakan = namaPakan,
            porsiGram = porsi,
            kkalPer100g = kkal,
            aktif = lama?.aktif ?: true
        )

        if (lama == null) vmJadwal.tambah(jadwal) else vmJadwal.perbarui(jadwal)

        Toast.makeText(requireContext(), R.string.pesan_tersimpan, Toast.LENGTH_SHORT).show()
        findNavController().navigateUp()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}