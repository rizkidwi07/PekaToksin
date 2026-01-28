package com.unikom.pekatoksin.ui.common.laporan.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.unikom.pekatoksin.R
import com.unikom.pekatoksin.ui.common.model.WilayahReportItem

class WilayahAdapter(private val items: List<WilayahReportItem>) :
    RecyclerView.Adapter<WilayahAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvNamaRw: TextView = view.findViewById(R.id.tv_nama_rw)
        val tvStatusRw: TextView = view.findViewById(R.id.tv_status_rw)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_laporan_wilayah, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]
        holder.tvNamaRw.text = item.namaRw
        holder.tvStatusRw.text = item.status
    }

    override fun getItemCount() = items.size
}