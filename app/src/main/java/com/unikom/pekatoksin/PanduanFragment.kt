package com.unikom.pekatoksin

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ScrollView
import androidx.fragment.app.Fragment
import com.unikom.pekatoksin.databinding.FragmentPanduanBinding

class PanduanFragment : Fragment() {

    private var _binding: FragmentPanduanBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPanduanBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val scrollTo = arguments?.getString("scrollTo")

        val btnPenanganan = view.findViewById<View>(R.id.btnPenanganan)
        val btnPencegahan = view.findViewById<View>(R.id.btnPencegahan)
        val btnBahaya = view.findViewById<View>(R.id.btnBahaya)
        val scrollView = view.findViewById<ScrollView>(R.id.scrollRoot)

        // Scroll otomatis ke tombol yang diinginkan
        scrollTo?.let {
            view.post {
                when (it) {
                    "penanganan" -> scrollView.smoothScrollTo(0, btnPenanganan.top)
                    "pencegahan" -> scrollView.smoothScrollTo(0, btnPencegahan.top)
                }
            }
        }

        btnPencegahan.setOnClickListener {
            showDialog("Langkah Pencegahan", """
            1. Jaga kelembapan ruangan dengan ventilasi baik.
            2. Perbaiki kebocoran air sesegera mungkin.
            3. Gunakan cat anti jamur di dinding dan atap.
            4. Bersihkan area lembap secara rutin.
        """.trimIndent())
        }

        btnPenanganan.setOnClickListener {
            showDialog("Langkah Penanganan", """
            1. Gunakan masker & sarung tangan saat membersihkan jamur.
            2. Bersihkan dengan cairan pembersih anti jamur.
            3. Buang material yang sudah terkontaminasi berat.
            4. Panggil tenaga profesional jika jamur menyebar luas.
        """.trimIndent())
        }

        btnBahaya.setOnClickListener {
            showDialog("Tanda Bahaya Kesehatan", """
            ⚠️ Sesak napas
            ⚠️ Batuk kronis
            ⚠️ Alergi/iritasi kulit
            ⚠️ Infeksi saluran pernapasan
            ⚠️ Anak-anak dan lansia lebih rentan
        """.trimIndent())
        }
    }

    private fun showDialog(title: String, message: String) {
        AlertDialog.Builder(requireContext())
            .setTitle(title)
            .setMessage(message)
            .setPositiveButton("Tutup", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
