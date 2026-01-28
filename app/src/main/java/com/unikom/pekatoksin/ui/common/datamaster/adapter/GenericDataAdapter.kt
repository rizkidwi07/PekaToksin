package com.unikom.pekatoksin.ui.common.datamaster.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.unikom.pekatoksin.R

class GenericDataAdapter<T>(
    private val items: List<T>,
    private val binder: (item: T, view: View) -> Unit
) : RecyclerView.Adapter<GenericDataAdapter<T>.GenericViewHolder>() {

    inner class GenericViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        fun bind(item: T) {
            binder(item, itemView)
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): GenericViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_generic_data, parent, false)
        return GenericViewHolder(view)
    }

    override fun onBindViewHolder(holder: GenericViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount() = items.size
}
