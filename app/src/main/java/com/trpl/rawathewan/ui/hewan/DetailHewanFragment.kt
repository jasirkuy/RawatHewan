package com.trpl.rawathewan.ui.hewan

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.trpl.rawathewan.R
import com.trpl.rawathewan.data.model.Hewan
import com.trpl.rawathewan.databinding.FragmentDetailHewanBinding
import com.trpl.rawathewan.ui.jadwal.JadwalViewModel
import com.trpl.rawathewan.util.KalkulatorKalori
import com.trpl.rawathewan.util.KalkulatorKalori.StatusAsupan
import kotlin.math.roundToInt

class DetailHewanFragment : Fragment() {

    private var _binding: FragmentDetailHewanBinding? = null
    private val binding get() = _binding!!

    private val args: DetailHewanFragmentArgs by navArgs()
    private val vm: HewanViewModel by activityViewModels()
    private val vmJadwal: JadwalViewModel by activityViewModels()

    private var terkini: Hewan? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDetailHewanBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        tampilkan(args.hewan)

        vm.ambil(args.hewan.id).observe(viewLifecycleOwner) { h ->
            if (h == null) {
                findNavController().navigateUp()
            } else {
                tampilkan(h)
            }
        }

        // jadwal berubah -> ringkasan pakan ikut diperbarui
        vmJadwal.daftar.observe(viewLifecycleOwner) { perbaruiAsupan() }

        binding.btnUbah.setOnClickListener {
            val h = terkini ?: return@setOnClickListener
            findNavController().navigate(DetailHewanFragmentDirections.actionDetailKeForm(h))
        }
    }

    private fun tampilkan(h: Hewan) {
        terkini = h

        binding.tvInisialBesar.text = h.inisial()
        binding.tvNamaDetail.text = h.nama
        binding.tvJenisDetail.text = h.jenis
        binding.tvUmurDetail.text = h.umurTeks()
        binding.tvBeratDetail.text = getString(R.string.format_berat, h.beratKg)
        binding.tvStatusSteril.text = getString(if (h.steril) R.string.steril else R.string.belum_steril)

        val hasil = KalkulatorKalori.hitung(h)
        binding.tvKeterangan.text = hasil.keterangan
        binding.tvRer.text = getString(R.string.format_kkal, hasil.rer)
        binding.tvFaktor.text = getString(R.string.format_faktor, hasil.faktor)
        binding.tvDer.text = getString(R.string.format_kkal, hasil.der)

        perbaruiAsupan()
    }

    /** Bandingkan kalori dari jadwal aktif dengan kebutuhan harian hewan. */
    private fun perbaruiAsupan() {
        val b = _binding ?: return
        val h = terkini ?: return

        val der = KalkulatorKalori.hitung(h).der
        val aktif = vmJadwal.daftar.value.orEmpty()
            .map { it.jadwal }
            .filter { it.hewanId == h.id && it.aktif }

        if (aktif.isEmpty()) {
            b.tvTerjadwal.text = getString(R.string.format_asupan, 0.0, der)
            b.progresAsupan.setProgressCompat(0, false)
            b.tvStatusAsupan.text = getString(R.string.asupan_belum_ada)
            b.tvStatusAsupan.setTextColor(ContextCompat.getColor(requireContext(), R.color.abu_teks))
            b.tvCatatanAsupan.visibility = View.GONE
            return
        }

        val total = KalkulatorKalori.kkalTerjadwal(aktif)
        val tanpaKkal = aktif.count { it.kkalPer100g <= 0.0 }
        val persen = if (der > 0.0) (total / der * 100).roundToInt().coerceIn(0, 100) else 0

        val (teksStatus, warna) = when (KalkulatorKalori.statusAsupan(total, der)) {
            StatusAsupan.KURANG -> R.string.status_kurang to R.color.merah_error
            StatusAsupan.PAS -> R.string.status_pas to R.color.hijau_utama
            StatusAsupan.LEBIH -> R.string.status_lebih to R.color.merah_error
        }

        b.tvTerjadwal.text = getString(R.string.format_asupan, total, der)
        b.progresAsupan.setProgressCompat(persen, true)
        b.tvStatusAsupan.setText(teksStatus)
        b.tvStatusAsupan.setTextColor(ContextCompat.getColor(requireContext(), warna))

        if (tanpaKkal > 0) {
            b.tvCatatanAsupan.text = getString(R.string.format_kkal_kosong, tanpaKkal)
            b.tvCatatanAsupan.visibility = View.VISIBLE
        } else {
            b.tvCatatanAsupan.visibility = View.GONE
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}