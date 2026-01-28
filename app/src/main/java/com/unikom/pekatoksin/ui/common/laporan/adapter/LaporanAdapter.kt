package com.unikom.pekatoksin.ui.common.laporan.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.unikom.pekatoksin.R
import com.unikom.pekatoksin.model.User // DIUBAH

class LaporanAdapter(private val userList: List<User>) : // DIUBAH
    RecyclerView.Adapter<LaporanAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvNama: TextView = view.findViewById(R.id.tv_nama)
        val tvRW: TextView = view.findViewById(R.id.tv_rw)
        val tvNoHp: TextView = view.findViewById(R.id.tv_no_hp)
        val tvStatus: TextView = view.findViewById(R.id.tv_status)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_laporan, parent, false)
        return ViewHolder(view)
    }

    override fun getItemCount() = userList.size // DIUBAH

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val user = userList[position] // DIUBAH
        holder.tvNama.text = user.nama
        holder.tvRW.text = user.rw ?: "-"
        holder.tvNoHp.text = user.no_hp ?: "-"
        holder.tvStatus.text = user.status_deteksi?.replace("_", " ")?.replaceFirstChar { it.uppercase() } ?: "Belum Deteksi"
    }
}