package com.example.coffeeshopapp.Helper

data class OrdersClass(
    val orderId: String = "",
    val username: String = "",
    val totalAmount: Double = 0.0,
    val items: List<OrdersItem> = emptyList(),
    val date: String = "")

data class OrdersItem(
    val productTitle: String = "",
    val quantity: Int = 0
)