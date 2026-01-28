package com.unikom.pekatoksin.storage

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.unikom.pekatoksin.model.Riwayat

object RiwayatStorage {
    private const val PREF_NAME = "riwayat_pref"
    private const val KEY_DATA = "riwayat_list"

    fun simpan(context: Context, riwayat: Riwayat) {
        val list = getAll(context).toMutableList()
        list.add(0, riwayat)
        val json = Gson().toJson(list)
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .edit().putString(KEY_DATA, json).apply()
    }

    fun getAll(context: Context): List<Riwayat> {
        val json = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .getString(KEY_DATA, null)
        val type = object : TypeToken<List<Riwayat>>() {}.type
        return json?.let { Gson().fromJson(it, type) } ?: emptyList()
    }
}