package com.unikom.pekatoksin.ui.common.datamaster

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.unikom.pekatoksin.R
import com.unikom.pekatoksin.model.User
import com.unikom.pekatoksin.ui.common.datamaster.adapter.GenericDataAdapter
import com.unikom.pekatoksin.ui.viewmodel.DataMasterViewModel
import com.google.android.material.tabs.TabLayout
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class DataMasterFragment : Fragment() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var tabLayout: TabLayout
    private lateinit var viewModel: DataMasterViewModel

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val view = inflater.inflate(R.layout.fragment_data_master, container, false)
        tabLayout = view.findViewById(R.id.tabLayout)
        recyclerView = view.findViewById(R.id.recyclerViewData)
        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        return view
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel = ViewModelProvider(this).get(DataMasterViewModel::class.java)

        // Amati perubahan pada daftar pengguna dari ViewModel
        viewModel.userList.observe(viewLifecycleOwner) { userList ->
            // Jika ada perubahan, perbarui RecyclerView
            setupRecyclerView(userList)
        }

        // Siapkan tab
        setupTabs()
    }

    private fun setupTabs() {
        val headerInfoTambahan = view?.findViewById<TextView>(R.id.headerInfoTambahan)
        tabLayout.addTab(tabLayout.newTab().setText("Data Warga"))
        tabLayout.addTab(tabLayout.newTab().setText("Data Karang Taruna"))
        tabLayout.addTab(tabLayout.newTab().setText("Data Kantor Desa"))

        tabLayout.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab?) {
                // Panggil ViewModel untuk memuat data sesuai tab yang dipilih
                when (tab?.position) {
                    0 -> {
                        headerInfoTambahan?.text = "RW" // Ubah header menjadi "RW"
                        viewModel.loadUsersByRole("warga")
                    }
                    1 -> {
                        headerInfoTambahan?.text = "Jabatan" // Ubah header menjadi "Jabatan"
                        viewModel.loadUsersByRole("karang_taruna")
                    }
                    2 -> {
                        headerInfoTambahan?.text = "Jabatan" // Ubah header menjadi "Jabatan"
                        viewModel.loadUsersByRole("kantor_desa")
                    }
                }
            }
            override fun onTabUnselected(tab: TabLayout.Tab?) {}
            override fun onTabReselected(tab: TabLayout.Tab?) {}
        })

        // Secara default, pilih tab pertama dan muat datanya
        tabLayout.getTabAt(0)?.select()
    }

    // DIUBAH: Sesuaikan fungsi ini untuk mengisi layout item yang baru
    private fun setupRecyclerView(list: List<User>) {
        val adapter = GenericDataAdapter(list) { item, view ->
            // Ambil semua TextView dari layout item
            val tvNama = view.findViewById<TextView>(R.id.textNama)
            val tvEmail = view.findViewById<TextView>(R.id.textEmail)
            val tvNoHp = view.findViewById<TextView>(R.id.textNoHp)
            val tvInfoTambahan = view.findViewById<TextView>(R.id.textInfoTambahan)

            // Isi data ke TextView
            tvNama.text = item.nama
            tvEmail.text = item.email
            tvNoHp.text = item.no_hp ?: "-"

            // Tampilkan info tambahan (RW atau Jabatan) berdasarkan peran
            when (item.peran) {
                "warga" -> {
                    tvInfoTambahan.text = "${item.rw ?: "-"}"
                }
                "karang_taruna" -> {
                    tvInfoTambahan.text = "${item.jabatan ?: "-"}"
                }
                "kantor_desa" -> {
                    tvInfoTambahan.text = "${item.jabatan ?: "-"}"
                }
                else -> {
                    tvInfoTambahan.text = "" // Kosongkan jika peran tidak diketahui
                }
            }
        }
        recyclerView.adapter = adapter
    }
}