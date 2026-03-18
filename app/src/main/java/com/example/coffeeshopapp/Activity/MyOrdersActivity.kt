package com.example.coffeeshopapp.Activity


import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.coffeeshopapp.Adapter.MyOrdersAdapter
import com.example.coffeeshopapp.Helper.OrdersClass
import com.example.coffeeshopapp.Helper.SharedPreferencesHelper
import com.example.coffeeshopapp.databinding.ActivityMyOrdersBinding
import com.google.firebase.database.*

class MyOrdersActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMyOrdersBinding
    private lateinit var database: DatabaseReference
    private val ordersList = mutableListOf<OrdersClass>()
    private lateinit var adapter: MyOrdersAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMyOrdersBinding.inflate(layoutInflater)
        setContentView(binding.root)

        database = FirebaseDatabase.getInstance().getReference("orders")

        adapter = MyOrdersAdapter(ordersList,
            onRepeatClick = { order ->
                repeatOrder(order)
            },
            onRateClick = { order ->
                val intent = Intent(this, RatingActivity::class.java)
                intent.putExtra("orderId", order.orderId)
                startActivity(intent)
            }
        )
        binding.recyclerOrders.layoutManager = LinearLayoutManager(this)
        binding.recyclerOrders.adapter = adapter

        loadUserOrders()
        initback()
    }

    private fun initback() {
        binding.backBtn.setOnClickListener {finish()}
    }

    private fun loadUserOrders() {
        val username = SharedPreferencesHelper.getUsername(this)

        if (username == null) {
            Toast.makeText(this, "User not found", Toast.LENGTH_SHORT).show()
            return
        }

        database.orderByChild("username").equalTo(username)
            .addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    ordersList.clear()
                    for (orderSnapshot in snapshot.children) {
                        val order = orderSnapshot.getValue(OrdersClass::class.java)
                        order?.let { ordersList.add(it) }
                    }
                    adapter.notifyDataSetChanged()
                }

                override fun onCancelled(error: DatabaseError) {
                    Toast.makeText(this@MyOrdersActivity, "Failed to load orders", Toast.LENGTH_SHORT).show()
                }
            })
    }

    private fun repeatOrder(order: OrdersClass) {
        val currentDate = getCurrentDate()
        val username = SharedPreferencesHelper.getUsername(this)

        if (username == null) {
            Toast.makeText(this, "User not found", Toast.LENGTH_SHORT).show()
            return
        }

        val newOrderId = "${currentDate}_$username"

        val newOrder = order.copy(orderId = newOrderId, date = currentDate)

        database.child(newOrderId).setValue(newOrder)
            .addOnSuccessListener {
                Toast.makeText(this, "Order repeated successfully!", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener {
                Toast.makeText(this, "Failed to repeat order.", Toast.LENGTH_SHORT).show()
            }
    }

    private fun getCurrentDate(): String {
        val sdf = java.text.SimpleDateFormat("dd-MM-yyyy", java.util.Locale.getDefault())
        return sdf.format(java.util.Date())
    }
}