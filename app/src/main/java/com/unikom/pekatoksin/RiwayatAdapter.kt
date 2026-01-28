package com.unikom.pekatoksin

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.unikom.pekatoksin.model.Riwayat

class RiwayatAdapter(private val context: Context, private val list: List<Riwayat>) :
    RecyclerView.Adapter<RiwayatAdapter.RiwayatViewHolder>() {

    class RiwayatViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val txtHasil: TextView = view.findViewById(R.id.txtHasil)
        val txtWaktu: TextView = view.findViewById(R.id.txtWaktu)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RiwayatViewHolder {
        val view = LayoutInflater.from(context).inflate(R.layout.item_riwayat, parent, false)
        return RiwayatViewHolder(view)
    }

    override fun onBindViewHolder(holder: RiwayatViewHolder, position: Int) {
        val item = list[position]
        holder.txtHasil.text = "${item.hasil} (Keyakinan: ${item.keyakinan}%)"
        holder.txtWaktu.text = item.timestamp
    }

    override fun getItemCount(): Int = list.size
}
