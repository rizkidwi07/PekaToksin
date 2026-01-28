package com.unikom.pekatoksin.ui.common.laporan

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Typeface
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.unikom.pekatoksin.R
import com.unikom.pekatoksin.model.User
import com.unikom.pekatoksin.ui.common.laporan.adapter.LaporanAdapter
import com.unikom.pekatoksin.ui.common.laporan.adapter.WilayahAdapter
import com.unikom.pekatoksin.ui.common.laporan.utils.PdfGenerator
import com.unikom.pekatoksin.ui.common.model.WilayahReportItem
import com.unikom.pekatoksin.ui.viewmodel.LaporanViewModel

class LaporanFragment : Fragment() {

    private lateinit var viewModel: LaporanViewModel
    private lateinit var spinnerLaporan: Spinner
    private lateinit var etFilterRw: EditText
    private lateinit var btnFilter: Button
    private lateinit var btnDownloadPdf: Button
    private lateinit var recyclerView: RecyclerView
    private lateinit var tableHeader: LinearLayout

    private var currentReportKey = "SEMUA_WARGA"
    private var currentReportTitle = "Laporan Semua Warga"
    private var currentReportDataUser: List<User> = emptyList()
    private var currentReportDataWilayah: List<WilayahReportItem> = emptyList()

    // Launcher untuk meminta izin penyimpanan
    private val requestPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted: Boolean ->
            if (isGranted) {
                Toast.makeText(requireContext(), "Izin diberikan", Toast.LENGTH_SHORT).show()
                downloadCurrentReportAsPdf()
            } else {
                Toast.makeText(requireContext(), "Izin ditolak, tidak bisa menyimpan PDF", Toast.LENGTH_LONG).show()
            }
        }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        val view = inflater.inflate(R.layout.fragment_laporan, container, false)
        spinnerLaporan = view.findViewById(R.id.spinner_laporan)
        etFilterRw = view.findViewById(R.id.et_filter_rw)
        btnFilter = view.findViewById(R.id.btn_filter)
        btnDownloadPdf = view.findViewById(R.id.btn_download_pdf)
        recyclerView = view.findViewById(R.id.rv_laporan)
        tableHeader = view.findViewById(R.id.table_header)
        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        return view
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel = ViewModelProvider(this).get(LaporanViewModel::class.java)

        setupSpinner()
        viewModel.fetchAllWargaData() // Panggil untuk mengambil data master

        // Observer untuk laporan berbasis pengguna
        viewModel.reportDataUser.observe(viewLifecycleOwner) { data ->
            currentReportDataUser = data
            currentReportDataWilayah = emptyList() // Kosongkan data lain
            setupHeaderForUser()
            recyclerView.adapter = LaporanAdapter(data)
        }

        // Observer untuk laporan berbasis wilayah
        viewModel.reportDataWilayah.observe(viewLifecycleOwner) { data ->
            currentReportDataWilayah = data
            currentReportDataUser = emptyList() // Kosongkan data lain
            setupHeaderForWilayah()
            recyclerView.adapter = WilayahAdapter(data)
        }

        btnFilter.setOnClickListener {
            val rwFilter = etFilterRw.text.toString().trim()
            viewModel.generateReport(currentReportKey, rwFilter)
        }

        btnDownloadPdf.setOnClickListener {
            checkAndRequestPermission()
        }
    }

    private fun checkAndRequestPermission() {
        if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.P) {
            when {
                ContextCompat.checkSelfPermission(
                    requireContext(),
                    Manifest.permission.WRITE_EXTERNAL_STORAGE
                ) == PackageManager.PERMISSION_GRANTED -> {
                    downloadCurrentReportAsPdf()
                }
                else -> {
                    requestPermissionLauncher.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE)
                }
            }
        } else {
            downloadCurrentReportAsPdf()
        }
    }

    private fun downloadCurrentReportAsPdf() {
        val title = currentReportTitle
        val headers: List<String>
        val dataRows: List<List<String>>

        when {
            // Logika untuk handle data pengguna
            currentReportDataUser.isNotEmpty() -> {
                headers = listOf("Nama", "RW", "No HP", "Status Deteksi")
                dataRows = currentReportDataUser.map { user ->
                    listOf(
                        user.nama,
                        user.rw ?: "-",
                        user.no_hp ?: "-",
                        user.status_deteksi?.replace("_", " ")?.replaceFirstChar { it.uppercase() } ?: "Belum Deteksi"
                    )
                }
            }
            // Logika untuk handle data wilayah
            currentReportDataWilayah.isNotEmpty() -> {
                headers = listOf("Nama Wilayah (RW)", "Status")
                dataRows = currentReportDataWilayah.map { wilayah ->
                    listOf(wilayah.namaRw, wilayah.status)
                }
            }
            else -> {
                Toast.makeText(requireContext(), "Tidak ada data untuk di-download", Toast.LENGTH_SHORT).show()
                return
            }
        }

        PdfGenerator.generatePdf(requireContext(), title, headers, dataRows)
    }

    private fun setupSpinner() {
        // TODO: Ganti ini dengan cara mendapatkan peran pengguna yg login secara dinamis
        val userRole = "kantor_desa"
        val reports = if (userRole == "kantor_desa") {
            R.array.laporan_kantor_desa_array
        } else {
            R.array.laporan_karang_taruna_array
        }

        ArrayAdapter.createFromResource(
            requireContext(), reports, android.R.layout.simple_spinner_item
        ).also { adapter ->
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            spinnerLaporan.adapter = adapter
        }

        spinnerLaporan.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                val selectedItem = parent?.getItemAtPosition(position).toString()

                // Menetapkan kunci dan judul laporan berdasarkan pilihan
                currentReportKey = when (selectedItem) {
                    "Terdeteksi Jamur" -> "TERDETEKSI_JAMUR"
                    "Aman" -> "AMAN"
                    "Wilayah Diuji" -> "WILAYAH_DIUJI"
                    "Wilayah Belum Diuji" -> "WILAYAH_BELUM_DIUJI"
                    else -> "SEMUA_WARGA"
                }

                currentReportTitle = when (currentReportKey) {
                    "TERDETEKSI_JAMUR" -> "Laporan Warga Yang Terdeteksi Jamur Hitam"
                    "AMAN" -> "Laporan Warga Yang Aman Dari Jamur Hitam"
                    "WILAYAH_DIUJI" -> "Laporan Wilayah (RW) Yang Sudah Diuji"
                    "WILAYAH_BELUM_DIUJI" -> "Laporan Wilayah (RW) Yang Belum Diuji"
                    else -> "Laporan Semua Warga Yang Mencoba Mendeteksi Jamur Hitam"
                }

                viewModel.generateReport(currentReportKey, etFilterRw.text.toString().trim())
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }

    private fun setupHeaderForUser() {
        tableHeader.visibility = View.VISIBLE
        tableHeader.removeAllViews()
        val inflater = LayoutInflater.from(requireContext())
        val headerView = inflater.inflate(R.layout.item_laporan_header, tableHeader, false)
        tableHeader.addView(headerView)
    }

    private fun setupHeaderForWilayah() {
        tableHeader.visibility = View.VISIBLE
        tableHeader.removeAllViews()
        val inflater = LayoutInflater.from(requireContext())
        val headerView = inflater.inflate(R.layout.item_laporan_wilayah, tableHeader, false)
        (headerView.findViewById<TextView>(R.id.tv_nama_rw)).apply { text = "Nama Wilayah"; setTypeface(null, Typeface.BOLD) }
        (headerView.findViewById<TextView>(R.id.tv_status_rw)).apply { text = "Status"; setTypeface(null, Typeface.BOLD) }
        tableHeader.addView(headerView)
    }
}