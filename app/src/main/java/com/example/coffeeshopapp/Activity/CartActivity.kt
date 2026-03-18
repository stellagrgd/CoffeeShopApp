package com.example.coffeeshopapp.Activity

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.coffeeshopapp.Adapter.CartAdapter
import com.example.coffeeshopapp.Domain.ItemsModel
import com.example.coffeeshopapp.Helper.ChangeNumberItemsListener
import com.example.coffeeshopapp.Helper.ManagmentCart
import com.example.coffeeshopapp.Helper.OrdersClass
import com.example.coffeeshopapp.Helper.OrdersItem
import com.example.coffeeshopapp.R
import com.example.coffeeshopapp.databinding.ActivityCartBinding
import com.google.firebase.database.FirebaseDatabase
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class CartActivity : AppCompatActivity() {

    lateinit var binding: ActivityCartBinding
    lateinit var managmentCart: ManagmentCart
    private lateinit var cartAdapter: CartAdapter
    private lateinit var listItemSelected: ArrayList<ItemsModel>
    private val CHANNEL_ID = "my_channel"
    private val NOTIFICATION_ID = 1

    private var notificationManager: NotificationManager? = null


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding= ActivityCartBinding.inflate(layoutInflater)
        setContentView(binding.root)

        managmentCart= ManagmentCart(this)
        listItemSelected = managmentCart.getListCart()

        notificationManager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
        createNotification_channel()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(arrayOf(android.Manifest.permission.POST_NOTIFICATIONS), 1)
            }
        }

        calculateCart()
        setVariable()
        initCartList()
        setupRecyclerView()
        initback()
    }

    fun showNotification() {
        val intent = Intent(this, CartActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(this,0,
            intent,PendingIntent.FLAG_MUTABLE)
        var builder : Notification.Builder? =null

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q){
            builder = Notification.Builder(this,CHANNEL_ID)
                .setSmallIcon(R.drawable.coffeeicon)
                .setContentTitle("Thank You!")
                .setContentText("Your order is on its way!")
                .setPriority(Notification.PRIORITY_HIGH)
                .setContentIntent(pendingIntent)
                .setAutoCancel(true)  //feugei an thn pathseis
        }
        val notification : Notification
        notification = builder!!.build()
        notificationManager!!.notify(NOTIFICATION_ID,notification)

    }


    private fun createNotification_channel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O){
            val channelName : CharSequence = "MY_Channel"
            val channelDescription = "Description_Channel"
            val importance =NotificationManager.IMPORTANCE_DEFAULT
            val  channel = NotificationChannel(CHANNEL_ID,channelName,importance)
            channel.description = channelDescription
            notificationManager!!.createNotificationChannel(channel)
        }
    }

    private fun initback() {
        binding.backBtn.setOnClickListener {finish()}
    }

    private fun setupRecyclerView() { //ftiaxnei adapter gia allagh arithmou items
        cartAdapter = CartAdapter(listItemSelected, this, object : ChangeNumberItemsListener {
            override fun onChanged() {
                calculateCart()
            }
        })
        binding.cartView.adapter = cartAdapter
        binding.cartView.layoutManager = LinearLayoutManager(this)
    }

    private fun initCartList() {//arxikopoihsh cart
        binding.apply{
            cartView.layoutManager= LinearLayoutManager(this@CartActivity, LinearLayoutManager.VERTICAL,false)
                cartView.adapter= CartAdapter(managmentCart.getListCart(),this@CartActivity,object :
                    ChangeNumberItemsListener{
                    override fun onChanged() {
                        calculateCart()
                    }

                })
        }
    }

    private fun setVariable() {
        binding.checkoutBtn.setOnClickListener {
            saveOrderToFirebase() }
    }

    private fun calculateCart() {
        val delivery = 2.0
        val itemTotal = managmentCart.getTotalFee()
        val total = itemTotal + delivery

        binding.subtotalTxt.text = "${String.format("%.2f", itemTotal)}€"
        binding.deliveryTxt.text = "${String.format("%.2f", delivery)}€"
        binding.totalTxt.text = "${String.format("%.2f", total)}€"
    }

    private fun saveOrderToFirebase() {
        val cartItems = managmentCart.getListCart()

        if (cartItems.isEmpty()) {
            Toast.makeText(this, "Your cart is empty!", Toast.LENGTH_SHORT).show()
            return
        }

        val username = intent.getStringExtra("username") ?: "guest"

        val dateFormat = SimpleDateFormat("dd_MM_yyyy", Locale.getDefault())
        val dateForId = dateFormat.format(Date())
        val dateReadable = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())

        val orderId = "${dateForId}_${username.replace("@", "_").replace(".", "_")}"

        val orderItems = cartItems.map {
            OrdersItem(
                quantity = it.numberInCart,
                productTitle = it.title
            )
        }

        val totalAmount = managmentCart.getTotalFee()

        val order = OrdersClass(
            orderId = orderId,
            username = username,
            totalAmount = totalAmount,
            items = orderItems,
            date = dateReadable
        )

        FirebaseDatabase.getInstance().getReference("orders")
            .child(orderId)
            .setValue(order)

            .addOnSuccessListener {
                Toast.makeText(this, "Order placed successfully!", Toast.LENGTH_SHORT).show()
                managmentCart.clearCart()

                showNotification() // emfanish notification
            }
            .addOnFailureListener {
                Toast.makeText(this, "Order placement failed.", Toast.LENGTH_SHORT).show()
            }
    }

}