package ru.qurati.pipelines.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import ru.qurati.pipelines.R

class SectionAdapter(
    private val data: List<Map<String, Any>>,
    private val onItemClick: (Int) -> Unit
) : RecyclerView.Adapter<SectionAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvStartEnd: TextView = view.findViewById(R.id.tv_section_start_end)
        val tvDetails: TextView = view.findViewById(R.id.tv_section_details)
        val tvDate: TextView = view.findViewById(R.id.tv_section_date)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_section, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = data[position]
        holder.tvStartEnd.text = "${item["startPoint"]} → ${item["endPoint"]}"
        holder.tvDetails.text = "Покрытие: ${item["coatingType"]}"
        holder.tvDate.text = "Осмотр: ${item["lastInspectionDate"]}"

        holder.itemView.setOnClickListener {
            onItemClick(position)
        }
    }

    override fun getItemCount(): Int = data.size
}