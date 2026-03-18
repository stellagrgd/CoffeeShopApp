package com.example.coffeeshopapp.Activity


import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.coffeeshopapp.Adapter.OrderAdapter
import com.example.coffeeshopapp.Helper.OrdersClass
import com.example.coffeeshopapp.Helper.OrdersItem
import com.example.coffeeshopapp.databinding.ActivityManageOrdersBinding
import com.google.firebase.database.*

class ManageOrdersActivity : AppCompatActivity() {

    private lateinit var binding: ActivityManageOrdersBinding
    private lateinit var database: DatabaseReference
    private lateinit var orderAdapter: OrderAdapter
    private val orderList = mutableListOf<OrdersClass>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityManageOrdersBinding.inflate(layoutInflater)
        setContentView(binding.root)

        database = FirebaseDatabase.getInstance().getReference("orders")

        binding.recyclerOrders.layoutManager = LinearLayoutManager(this)

        orderAdapter = OrderAdapter(
            orderList,
            onDeleteClick = { key -> deleteOrder(key) }
        )
        binding.recyclerOrders.adapter = orderAdapter

        loadOrders()

        binding.backBtn.setOnClickListener {
            finish()
        }


    }

    private fun loadOrders() {
        database.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                orderList.clear()
                for (orderSnapshot in snapshot.children) {
                    val orderId = orderSnapshot.key ?: continue
                    val username = orderSnapshot.child("username").getValue(String::class.java) ?: "Unknown"
                    val date = orderSnapshot.child("date").getValue(String::class.java) ?: ""
                    val totalAmount = orderSnapshot.child("totalAmount").getValue(Double::class.java) ?: 0.0

                    val itemsSnapshot = orderSnapshot.child("items")
                    val items = mutableListOf<OrdersItem>()
                    for (itemSnap in itemsSnapshot.children) {
                        val productTitle = itemSnap.child("productTitle").getValue(String::class.java) ?: ""
                        val quantity = itemSnap.child("quantity").getValue(Int::class.java) ?: 0

                        items.add(OrdersItem(productTitle, quantity))
                    }

                    val order = OrdersClass(orderId,username,totalAmount,items,date)
                    orderList.add(order)
                }
                orderAdapter.notifyDataSetChanged()
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(this@ManageOrdersActivity, "Failed to load orders", Toast.LENGTH_SHORT).show()
            }
        })
    }

        private fun deleteOrder(orderKey: String) {
            AlertDialog.Builder(this)
                .setTitle("Confirm Deletion")
                .setMessage("Are you sure you want to delete this order?")
                .setPositiveButton("OK") { _, _ ->
                    database.child(orderKey).removeValue().addOnSuccessListener {
                        Toast.makeText(this, "Order deleted", Toast.LENGTH_SHORT).show()
                    }.addOnFailureListener {
                        Toast.makeText(this, "Failed to delete order", Toast.LENGTH_SHORT).show()
                    }
                }
                .setNegativeButton("Cancel") { dialog, _ ->
                    dialog.dismiss()
                }
                .create()
                .show()
        }
}