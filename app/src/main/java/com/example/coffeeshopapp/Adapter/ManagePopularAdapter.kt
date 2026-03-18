package com.example.coffeeshopapp.Adapter


import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.coffeeshopapp.Domain.ItemsModel
import com.example.coffeeshopapp.R

class ManagePopularAdapter(
    private val items: List<ItemsModel>,
    private val onDelete: (ItemsModel) -> Unit
) : RecyclerView.Adapter<ManagePopularAdapter.ViewHolder>() {

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val title: TextView = itemView.findViewById(R.id.popularTitle)
        val price: TextView = itemView.findViewById(R.id.popularPrice)
        val deleteBtn: ImageView = itemView.findViewById(R.id.btnDeleteItemPopular)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.popular_item, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]
        holder.title.text = item.title
        holder.price.text = "€${item.price}"

        holder.deleteBtn.setOnClickListener {
            onDelete(item)
        }
    }

    override fun getItemCount(): Int = items.size
}