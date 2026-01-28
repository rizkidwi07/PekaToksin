package com.unikom.pekatoksin.ui.viewmodel

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.firestore.FirebaseFirestore
import com.unikom.pekatoksin.model.User
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.lang.Exception

class DataMasterViewModel : ViewModel() {

    private val db = FirebaseFirestore.getInstance()

    private val _userList = MutableLiveData<List<User>>()
    val userList: LiveData<List<User>> = _userList

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    fun loadUsersByRole(role: String) {
        // Jangan muat ulang jika sedang memuat
        if (_isLoading.value == true) return

        _isLoading.value = true
        Log.d("DataMasterVM", "MEMULAI: Memuat data untuk peran: '$role'")

        viewModelScope.launch {
            try {
                val result = db.collection("users")
                    .whereEqualTo("peran", role)
                    .get()
                    .await()

                // --- LOG PENTING DIMULAI DI SINI ---
                Log.d("DataMasterVM", "QUERY SELESAI: Ditemukan ${result.size()} dokumen untuk peran '$role'.")

                if (result.isEmpty) {
                    Log.w("DataMasterVM", "PERINGATAN: Tidak ada dokumen yang cocok untuk peran '$role'.")
                } else {
                    // Tampilkan data mentah dari setiap dokumen yang ditemukan
                    for (document in result.documents) {
                        Log.d("DataMasterVM", "DATA MENTAH DOKUMEN [ID: ${document.id}]: ${document.data}")
                    }
                }
                // --- LOG PENTING SELESAI ---

                // Coba konversi data dengan penanganan error yang lebih detail
                try {
                    val list = result.toObjects(User::class.java)
                    _userList.postValue(list)
                    Log.d("DataMasterVM", "SUKSES MAPPING: Berhasil mengubah ${list.size} dokumen menjadi objek User.")
                } catch (mappingError: Exception) {
                    Log.e("DataMasterVM", "GAGAL MAPPING: Terjadi error saat mengubah data mentah menjadi objek User.", mappingError)
                    _userList.postValue(emptyList())
                }

            } catch (queryError: Exception) {
                Log.e("DataMasterVM", "GAGAL QUERY: Terjadi error saat mengambil data dari Firestore.", queryError)
                _userList.postValue(emptyList())
            } finally {
                _isLoading.postValue(false)
            }
        }
    }
}