package com.unikom.pekatoksin.model

import com.google.firebase.firestore.IgnoreExtraProperties

// Anotasi ini bagus untuk ditambahkan, agar Firestore mengabaikan field ekstra di database yang tidak ada di model ini.
@IgnoreExtraProperties
data class User(
    val nama: String = "",
    val email: String = "",
    val peran: String = "",
    val rw: String? = null,
    val jabatan: String? = null,
    val no_hp: String? = null,
    val uid: String = "",
    val created_at: Long = 0L,
    val status_deteksi: String? = null
)