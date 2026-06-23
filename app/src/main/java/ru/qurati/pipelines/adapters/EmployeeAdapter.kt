package ru.qurati.pipelines.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import ru.qurati.pipelines.R

class EmployeeAdapter(
    private val data: List<Map<String, Any>>,
    private val onItemClick: (Int) -> Unit
) : RecyclerView.Adapter<EmployeeAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvName: TextView = view.findViewById(R.id.tv_employee_name)
        val tvPosition: TextView = view.findViewById(R.id.tv_employee_position)
        val tvPhone: TextView = view.findViewById(R.id.tv_employee_phone)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_employee, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = data[position]
        holder.tvName.text = item["fullName"] as? String ?: ""
        holder.tvPosition.text = item["position"] as? String ?: ""
        holder.tvPhone.text = "${item["phone"] as? String ?: ""}"

        holder.itemView.setOnClickListener {
            onItemClick(position)
        }
    }

    override fun getItemCount(): Int = data.size
}