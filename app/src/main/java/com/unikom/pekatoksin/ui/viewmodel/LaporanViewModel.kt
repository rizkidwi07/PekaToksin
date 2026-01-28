package com.unikom.pekatoksin.ui.viewmodel

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.firestore.FirebaseFirestore
import com.unikom.pekatoksin.model.User
import com.unikom.pekatoksin.ui.common.model.WilayahReportItem
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.lang.Exception

class LaporanViewModel : ViewModel() {

    private val db = FirebaseFirestore.getInstance()

    // LiveData untuk laporan yang menampilkan daftar pengguna
    private val _reportDataUser = MutableLiveData<List<User>>()
    val reportDataUser: LiveData<List<User>> = _reportDataUser

    // LiveData untuk laporan yang menampilkan daftar wilayah (RW)
    private val _reportDataWilayah = MutableLiveData<List<WilayahReportItem>>()
    val reportDataWilayah: LiveData<List<WilayahReportItem>> = _reportDataWilayah

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    // Properti untuk menyimpan data master semua warga agar tidak perlu query berulang kali
    private var allWargaList: List<User> = emptyList()

    /**
     * Mengambil semua data warga dari Firestore.
     * Fungsi ini dirancang untuk dipanggil sekali saja saat Fragment dibuat.
     */
    fun fetchAllWargaData() {
        // Jika data sudah ada di memori, langsung buat laporan default
        if (allWargaList.isNotEmpty()) {
            generateReport("SEMUA_WARGA")
            return
        }

        _isLoading.value = true
        viewModelScope.launch {
            try {
                val result = db.collection("users").whereEqualTo("peran", "warga").get().await()
                allWargaList = result.toObjects(User::class.java)
                Log.d("LaporanViewModel", "Berhasil mengambil ${allWargaList.size} data warga dari Firestore.")
                // Setelah data berhasil diambil, buat laporan default pertama kali
                generateReport("SEMUA_WARGA")
            } catch (e: Exception) {
                Log.e("LaporanViewModel", "Gagal mengambil data warga", e)
                allWargaList = emptyList()
            } finally {
                _isLoading.value = false
            }
        }
    }

    /**
     * Memproses data warga yang sudah ada di memori untuk membuat berbagai jenis laporan.
     * @param reportType Kunci jenis laporan (cth: "TERDETEKSI_JAMUR").
     * @param rwFilter Filter opsional berdasarkan nama RW.
     */
    fun generateReport(reportType: String, rwFilter: String = "") {
        _isLoading.value = true
        // Kosongkan kedua jenis data laporan setiap kali laporan baru dibuat
        _reportDataUser.value = emptyList()
        _reportDataWilayah.value = emptyList()

        var filteredList = allWargaList

        // 1. Terapkan filter RW jika ada
        if (rwFilter.isNotBlank()) {
            // Menggunakan contains untuk pencarian yang lebih fleksibel (misal: "RW 1" akan cocok dengan "1")
            filteredList = filteredList.filter { it.rw?.contains(rwFilter, ignoreCase = true) == true }
        }

        // 2. Buat laporan berdasarkan jenisnya
        when (reportType) {
            "SEMUA_WARGA", "TERDETEKSI_JAMUR", "AMAN" -> {
                val userList = when (reportType) {
                    "SEMUA_WARGA" -> filteredList.filter { !it.status_deteksi.isNullOrEmpty() }
                    "TERDETEKSI_JAMUR" -> filteredList.filter { it.status_deteksi == "jamur_hitam" }
                    "AMAN" -> filteredList.filter { it.status_deteksi == "aman" }
                    else -> emptyList()
                }
                _reportDataUser.postValue(userList)
            }
            "WILAYAH_DIUJI" -> {
                val testedRWs = filteredList
                    .filter { !it.status_deteksi.isNullOrEmpty() }
                    .mapNotNull { it.rw }
                    .distinct()
                    .sorted()
                _reportDataWilayah.postValue(testedRWs.map { WilayahReportItem(it, "Sudah Deteksi") })
            }
            "WILAYAH_BELUM_DIUJI" -> {
                val registeredRWs = filteredList.mapNotNull { it.rw }.toSet()
                val testedRWs = filteredList.filter { !it.status_deteksi.isNullOrEmpty() }.mapNotNull { it.rw }.toSet()
                val untestedRWs = (registeredRWs - testedRWs).toList().sorted()
                _reportDataWilayah.postValue(untestedRWs.map { WilayahReportItem(it, "Belum Deteksi") })
            }
        }
        _isLoading.postValue(false)
    }
}