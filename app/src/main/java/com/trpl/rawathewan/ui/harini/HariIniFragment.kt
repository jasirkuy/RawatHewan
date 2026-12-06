package com.trpl.rawathewan.ui.harini

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.trpl.rawathewan.R
import com.trpl.rawathewan.databinding.FragmentHariIniBinding
import com.trpl.rawathewan.notifikasi.Pengingat
import com.trpl.rawathewan.ui.jadwal.JadwalViewModel
import com.trpl.rawathewan.util.Waktu

class HariIniFragment : Fragment() {

    private var _binding: FragmentHariIniBinding? = null
    private val binding get() = _binding!!

    private val vmJadwal: JadwalViewModel by activityViewModels()
    private val vmRiwayat: RiwayatViewModel by activityViewModels()

    private val adapter = HariIniAdapter { data, centang ->
        vmRiwayat.tandai(data.jadwal.id, centang)
        if (centang) Pengingat.hapusNotifikasi(requireContext(), data.jadwal.id)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHariIniBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.rvHariIni.layoutManager = LinearLayoutManager(requireContext())
        binding.rvHariIni.adapter = adapter
        binding.tvTanggal.text = Waktu.tanggalPanjang()

        binding.btnRiwayat.setOnClickListener {
            findNavController().navigate(R.id.action_hari_ini_ke_riwayat)
        }

        vmJadwal.daftar.observe(viewLifecycleOwner) { gabungkan() }
        vmRiwayat.hariIni.observe(viewLifecycleOwner) { gabungkan() }
    }

    override fun onResume() {
        super.onResume()
        vmRiwayat.segarkanTanggal()
        _binding?.tvTanggal?.text = Waktu.tanggalPanjang()
    }

    private fun gabungkan() {
        val b = _binding ?: return

        val aktif = vmJadwal.daftar.value.orEmpty().filter { it.jadwal.aktif }
        val sudah = vmRiwayat.hariIni.value.orEmpty().map { it.jadwalId }.toSet()

        val baris = aktif.map { BarisHariIni(it, it.jadwal.id in sudah) }
        adapter.submitList(baris)

        val total = baris.size
        val selesai = baris.count { it.sudah }

        b.tvKosong.visibility = if (total == 0) View.VISIBLE else View.GONE
        b.progresHariIni.setProgressCompat(if (total == 0) 0 else selesai * 100 / total, true)
        b.tvRingkas.text = when {
            total == 0 -> getString(R.string.ringkas_kosong)
            selesai == total -> getString(R.string.ringkas_selesai)
            else -> getString(R.string.format_ringkas, selesai, total)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}