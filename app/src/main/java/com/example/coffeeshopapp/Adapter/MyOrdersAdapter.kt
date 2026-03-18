package com.example.coffeeshopapp.Adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.coffeeshopapp.Helper.OrdersClass
import com.example.coffeeshopapp.databinding.ItemMyorderBinding

class MyOrdersAdapter(
    private val orders: List<OrdersClass>,
    private val onRepeatClick: (OrdersClass) -> Unit,
    private val onRateClick: (OrdersClass) -> Unit
) : RecyclerView.Adapter<MyOrdersAdapter.OrderViewHolder>() {

    inner class OrderViewHolder(val binding: ItemMyorderBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OrderViewHolder {
        val binding = ItemMyorderBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return OrderViewHolder(binding)
    }

    override fun onBindViewHolder(holder: OrderViewHolder, position: Int) {
        val order = orders[position]
        holder.binding.txtOrderId.text = "Order ID: ${order.orderId}"
        holder.binding.txtOrderDate.text = "Date: ${order.date}"
        holder.binding.txtTotalAmount.text = "Total: €${String.format("%.2f", order.totalAmount)}"

        val itemsText = order.items.joinToString("\n") {
            "- ${it.productTitle} x${it.quantity}"
        }
        holder.binding.txtItems.text = itemsText

        holder.binding.btnRepeat.setOnClickListener { onRepeatClick(order) }
        holder.binding.btnRate.setOnClickListener { onRateClick(order) }
    }

    override fun getItemCount(): Int = orders.size
}