package ru.qurati.pipelines.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import ru.qurati.pipelines.R

class PipelineAdapter(
    private val data: List<Map<String, Any>>,
    private val onItemClick: (Int) -> Unit
) : RecyclerView.Adapter<PipelineAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvName: TextView = view.findViewById(R.id.tv_pipeline_name)
        val tvDetails: TextView = view.findViewById(R.id.tv_pipeline_details)
        val tvStatus: TextView = view.findViewById(R.id.tv_pipeline_status)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_pipeline, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = data[position]
        holder.tvName.text = item["name"] as? String ?: ""
        holder.tvDetails.text = "Длина: ${item["length"]} км | Диаметр: ${item["diameter"]} мм"
        holder.tvStatus.text = item["status"] as? String ?: ""

        holder.itemView.setOnClickListener {
            onItemClick(position)
        }
    }

    override fun getItemCount(): Int = data.size
}