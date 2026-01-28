package com.unikom.pekatoksin

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.unikom.pekatoksin.databinding.FragmentHomeBinding

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    // BARU: Tambahkan properti untuk Firebase
    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    // DIUBAH: Pindahkan logika ke onViewCreated
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Setup UI berdasarkan peran pengguna
        setupUiBasedOnUserRole()

        binding.btnMulaiDeteksi.setOnClickListener {
            // Cek jika NavController terikat dengan BottomNavigationView dari MainActivity
            // agar tidak crash jika tombol diklik oleh peran lain (meskipun disembunyikan)
            if (activity is MainActivity) {
                (activity as MainActivity).findViewById<com.google.android.material.bottomnavigation.BottomNavigationView>(R.id.bottom_nav)
                    .selectedItemId = R.id.navigation_deteksi
            }
        }
    }

    // BARU: Fungsi untuk mengambil data peran dan menyesuaikan UI
    private fun setupUiBasedOnUserRole() {
        val currentUserUid = auth.currentUser?.uid
        if (currentUserUid == null) {
            // Jika tidak ada pengguna, set ke tampilan non-warga
            updateUiForRole(null)
            return
        }

        db.collection("users").document(currentUserUid).get()
            .addOnSuccessListener { document ->
                if (document != null && document.exists()) {
                    val peran = document.getString("peran")
                    updateUiForRole(peran)
                } else {
                    // Jika data tidak ditemukan, set ke tampilan non-warga
                    updateUiForRole(null)
                }
            }
            .addOnFailureListener { exception ->
                // Jika gagal, set ke tampilan non-warga
                Log.e("HomeFragment", "Gagal mengambil data peran", exception)
                updateUiForRole(null)
            }
    }

    // BARU: Fungsi untuk mengubah UI sesuai peran
    private fun updateUiForRole(role: String?) {
        if (role == "warga") {
            // Tampilan untuk Warga
            binding.textInstruction.text = getString(R.string.home_instruction_warga)
            binding.btnMulaiDeteksi.visibility = View.VISIBLE
        } else {
            // Tampilan untuk Karang Taruna, Kantor Desa, atau jika terjadi error
            binding.textInstruction.text = getString(R.string.home_instruction_admin)
            binding.btnMulaiDeteksi.visibility = View.GONE
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}