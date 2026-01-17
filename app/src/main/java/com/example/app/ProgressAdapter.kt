package com.healthcoach.app

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView

class ProgressAdapter(
    private val onEdit: (DailyProgressModel) -> Unit,
    private val onDelete: (DailyProgressModel) -> Unit
) : ListAdapter<DailyProgressModel, ProgressAdapter.VH>(Diff) {

    object Diff : DiffUtil.ItemCallback<DailyProgressModel>() {
        override fun areItemsTheSame(oldItem: DailyProgressModel, newItem: DailyProgressModel) =
            oldItem.dateKey == newItem.dateKey

        override fun areContentsTheSame(oldItem: DailyProgressModel, newItem: DailyProgressModel) =
            oldItem == newItem
    }

    inner class VH(v: View) : RecyclerView.ViewHolder(v) {
        val tvDayDate: TextView = v.findViewById(R.id.tv_day_date)
        val tvWeight: TextView = v.findViewById(R.id.tv_weight)
        val tvFood: TextView = v.findViewById(R.id.tv_food)
        val tvActivity: TextView = v.findViewById(R.id.tv_activity)
        val btnEdit: TextView = v.findViewById(R.id.btn_edit)
        val btnDelete: TextView = v.findViewById(R.id.btn_delete)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_progress_note, parent, false)
        return VH(view)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = getItem(position)

        holder.tvDayDate.text = item.dateKey
        holder.tvWeight.text = "Berat: ${item.weightKg ?: "-"} kg"
        holder.tvFood.text = "Makan/Minum: ${item.foodNote.ifBlank { "-" }}"
        holder.tvActivity.text = "Kegiatan: ${item.activityNote.ifBlank { "-" }}"

        holder.btnEdit.setOnClickListener { onEdit(item) }
        holder.btnDelete.setOnClickListener { onDelete(item) }
    }
}
