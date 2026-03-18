package com.example.coffeeshopapp.Adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.coffeeshopapp.Helper.OrdersClass
import com.example.coffeeshopapp.databinding.OrderItemBinding

class OrderAdapter(
    private val orders:  List<OrdersClass>,
    private val onDeleteClick: (String) -> Unit,
) : RecyclerView.Adapter<OrderAdapter.OrderViewHolder>() {

    inner class OrderViewHolder(val binding: OrderItemBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OrderViewHolder {
        val binding = OrderItemBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return OrderViewHolder(binding)
    }

    override fun getItemCount(): Int = orders.size

    override fun onBindViewHolder(holder: OrderViewHolder, position: Int) {
        val order = orders[position]

        val itemsText = order.items.joinToString(", ") { "${it.productTitle} x${it.quantity}" }

        holder.binding.txtOrderUser.text = "User: ${order.username}"
        holder.binding.txtOrderItems.text = "Items: $itemsText"
        holder.binding.txtOrderQnt.text = "Total Items: ${order.items.sumOf { it.quantity }}"
        holder.binding.txtOrderTotal.text = "Total: €${order.totalAmount}"

        holder.binding.btnDeleteItem.setOnClickListener { onDeleteClick(order.orderId) }
    }
}