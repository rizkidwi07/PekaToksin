package com.unikom.pekatoksin

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.unikom.pekatoksin.databinding.FragmentRiwayatBinding
import com.unikom.pekatoksin.model.Riwayat
import java.text.SimpleDateFormat
import java.util.*

class RiwayatFragment : Fragment() {

    private var _binding: FragmentRiwayatBinding? = null
    private val binding get() = _binding!!

    private lateinit var adapter: RiwayatAdapter
    private val riwayatList = mutableListOf<Riwayat>()

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentRiwayatBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
    }

    override fun onResume() {
        super.onResume()
        // Panggil kedua fungsi untuk memuat data pengguna dan riwayatnya
        loadUserData()
        loadRiwayatFromFirestore()
    }

    private fun setupRecyclerView() {
        adapter = RiwayatAdapter(requireContext(), riwayatList)
        binding.recyclerRiwayat.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerRiwayat.adapter = adapter
    }

    // BARU: Fungsi untuk mengambil data profil pengguna (nama dan rw)
    private fun loadUserData() {
        val currentUserUid = auth.currentUser?.uid
        if (currentUserUid == null) {
            binding.txtGreeting.text = "Hai, Pengguna!"
            binding.txtRw.visibility = View.GONE
            return
        }

        // Ambil data dari koleksi 'users' berdasarkan UID pengguna
        db.collection("users").document(currentUserUid).get()
            .addOnSuccessListener { document ->
                if (document != null && document.exists()) {
                    val nama = document.getString("nama") ?: "Pengguna"
                    val rw = document.getString("rw") // Asumsi 'rw' disimpan sebagai String, cth: "RW 2"

                    binding.txtGreeting.text = "Hai, $nama!"

                    // Tampilkan RW jika ada dan tidak kosong
                    if (!rw.isNullOrEmpty()) {
                        binding.txtRw.text = rw
                        binding.txtRw.visibility = View.VISIBLE
                    } else {
                        binding.txtRw.visibility = View.GONE
                    }
                } else {
                    // Jika data profil tidak ditemukan
                    binding.txtGreeting.text = "Hai, Pengguna!"
                    binding.txtRw.visibility = View.GONE
                    Log.d("RiwayatFragment", "Dokumen profil untuk UID $currentUserUid tidak ditemukan.")
                }
            }
            .addOnFailureListener { exception ->
                // Jika terjadi error saat mengambil data profil
                binding.txtGreeting.text = "Hai, Pengguna!"
                binding.txtRw.visibility = View.GONE
                Log.e("RiwayatFragment", "Error mengambil data pengguna.", exception)
            }
    }


    private fun loadRiwayatFromFirestore() {
        val currentUserUid = auth.currentUser?.uid

        if (currentUserUid == null) {
            Log.e("RiwayatFragment", "Gagal memuat riwayat: Pengguna belum login (currentUserUid is null).")
            riwayatList.clear()
            adapter.notifyDataSetChanged()
            // Anda bisa menampilkan pesan kosong di sini jika perlu
            return
        }

        Log.d("RiwayatFragment", "Mencoba memuat riwayat untuk UID: $currentUserUid")

        db.collection("deteksi")
            .whereEqualTo("userId", currentUserUid)
            .orderBy("tanggal", Query.Direction.DESCENDING)
            .limit(50)
            .get()
            .addOnSuccessListener { documents ->
                Log.d("RiwayatFragment", "Query berhasil! Ditemukan ${documents.size()} dokumen riwayat.")

                riwayatList.clear()
                val sdf = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())

                for (doc in documents) {
                    val hasil = doc.getString("hasil") ?: "Data Tidak Ditemukan"
                    val keyakinan = doc.getLong("keyakinan")?.toInt() ?: 0
                    val tanggalTimestamp = doc.getTimestamp("tanggal")

                    val formattedTime = if (tanggalTimestamp != null) {
                        sdf.format(tanggalTimestamp.toDate())
                    } else {
                        "Waktu Tidak Diketahui"
                    }

                    riwayatList.add(Riwayat(formattedTime, hasil, keyakinan))
                }
                adapter.notifyDataSetChanged()
            }
            .addOnFailureListener { exception ->
                Log.e("RiwayatFragment", "Error saat mengambil data dari Firestore.", exception)
            }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}