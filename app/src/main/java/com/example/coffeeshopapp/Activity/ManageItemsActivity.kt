package com.example.coffeeshopapp.Activity

import android.os.Bundle
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.coffeeshopapp.databinding.ActivityManageItemsBinding
import com.example.coffeeshopapp.databinding.ItemItemBinding
import com.google.firebase.database.*

data class Item(val id: Int = 0, val name: String = "", val price: Double = 0.0, val categoryId: Int = 0)

class ManageItemsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityManageItemsBinding
    private lateinit var database: DatabaseReference
    private val items = mutableListOf<Item>()
    private lateinit var adapter: ItemsAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityManageItemsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        database = FirebaseDatabase.getInstance().getReference("Items")

        binding.recyclerItems.layoutManager = LinearLayoutManager(this)
        adapter = ItemsAdapter(items)
        binding.recyclerItems.adapter = adapter

        loadItems()
        initback()

        binding.btnAddItem.setOnClickListener {
            showAddItemDialog()
        }
    }

    private fun initback() {
        binding.backBtn.setOnClickListener { finish() }
    }

    private fun loadItems() {
        database.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                items.clear()
                snapshot.children.forEach { data ->
                    val id = data.child("id").getValue(Int::class.java) ?: 0
                    val title = data.child("title").getValue(String::class.java) ?: ""

                    val priceRaw = data.child("price").value
                    val price = when (priceRaw) {
                        is Double -> priceRaw
                        is Long -> priceRaw.toDouble()
                        is String -> priceRaw.toDoubleOrNull() ?: 0.0
                        else -> 0.0
                    }

                    val categoryRaw = data.child("categoryId").value
                    val categoryId = when (categoryRaw) {
                        is Long -> categoryRaw.toInt()
                        is Int -> categoryRaw
                        is String -> categoryRaw.toIntOrNull() ?: 0
                        else -> 0
                    }

                    val item = Item(id = id, name = title, price = price, categoryId = categoryId)
                    items.add(item)
                }
                adapter.notifyDataSetChanged()
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(this@ManageItemsActivity, "Failed to load items", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun showAddItemDialog() {
        val layout = LinearLayout(this)
        layout.orientation = LinearLayout.VERTICAL

        val nameInput = EditText(this)
        nameInput.hint = "Item Title"
        layout.addView(nameInput)

        val priceInput = EditText(this)
        priceInput.hint = "Price"
        priceInput.inputType = android.text.InputType.TYPE_CLASS_NUMBER or android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL
        layout.addView(priceInput)

        val categoryInput = EditText(this)
        categoryInput.hint = "Category (0=Classics, 1=Latte, etc.)"
        categoryInput.inputType = android.text.InputType.TYPE_CLASS_NUMBER
        layout.addView(categoryInput)

        AlertDialog.Builder(this)
            .setTitle("Add New Item")
            .setView(layout)
            .setPositiveButton("Add") { _, _ ->
                val name = nameInput.text.toString()
                val price = priceInput.text.toString().toDoubleOrNull() ?: 0.0
                val categoryId = categoryInput.text.toString().toIntOrNull() ?: 0

                if (name.isNotEmpty()) {
                    val newId = (items.maxOfOrNull { it.id } ?: -1) + 1

                    val itemData = mapOf(
                        "id" to newId,
                        "title" to name,
                        "price" to price,
                        "categoryId" to categoryId
                    )

                    database.child(newId.toString()).setValue(itemData).addOnSuccessListener {
                        // ayto kanei refresh thn lista otan mpei new item
                        loadItems()
                        Toast.makeText(this, "Item added", Toast.LENGTH_SHORT).show()
                    }.addOnFailureListener {
                        Toast.makeText(this, "Failed to add item", Toast.LENGTH_SHORT).show()
                    }
                }
            }
            .setNegativeButton("Cancel", null)
            .create()
            .show()
    }
    private fun showEditItemDialog(item: Item) {
        val layout = LinearLayout(this)
        layout.orientation = LinearLayout.VERTICAL

        val nameInput = EditText(this)
        nameInput.setText(item.name)
        layout.addView(nameInput)

        val priceInput = EditText(this)
        priceInput.setText(item.price.toString())
        priceInput.inputType = android.text.InputType.TYPE_CLASS_NUMBER or android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL
        layout.addView(priceInput)

        val categoryInput = EditText(this)
        categoryInput.setText(item.categoryId.toString())
        categoryInput.inputType = android.text.InputType.TYPE_CLASS_NUMBER
        layout.addView(categoryInput)

        AlertDialog.Builder(this)
            .setTitle("Edit Item")
            .setView(layout)
            .setPositiveButton("Update") { _, _ ->
                val newName = nameInput.text.toString()
                val newPrice = priceInput.text.toString().toDoubleOrNull() ?: 0.0
                val newCategoryId = categoryInput.text.toString().toIntOrNull() ?: 0

                if (newName.isNotEmpty()) {
                    val updatedItemData = mapOf(
                        "id" to item.id,
                        "title" to newName,
                        "price" to newPrice,
                        "categoryId" to newCategoryId
                    )

                    database.child(item.id.toString()).setValue(updatedItemData)
                }
            }
            .setNegativeButton("Cancel", null)
            .create()
            .show()
    }

    inner class ItemsAdapter(private val items: List<Item>) :
        RecyclerView.Adapter<ItemsAdapter.ItemViewHolder>() {

        inner class ItemViewHolder(val binding: ItemItemBinding) : RecyclerView.ViewHolder(binding.root)

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ItemViewHolder {
            val binding = ItemItemBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            return ItemViewHolder(binding)
        }

        override fun onBindViewHolder(holder: ItemViewHolder, position: Int) {
            val item = items[position]
            holder.binding.txtItemName.text = item.name
            holder.binding.txtItemPrice.text = " ${String.format("%.2f", item.price)}€"
            holder.binding.txtItemCategory.text = "Category: ${item.categoryId}"

            holder.binding.btnEditItem.setOnClickListener {
                showEditItemDialog(item)
            }

            holder.binding.btnDeleteItem.setOnClickListener {
                AlertDialog.Builder(this@ManageItemsActivity)
                    .setTitle("Confirm Deletion")
                    .setMessage("Are you sure you want to delete the item \"${item.name}\"?")
                    .setPositiveButton("OK") { _, _ ->
                        database.child(item.id.toString()).removeValue()
                    }
                    .setNegativeButton("Cancel") { dialog, _ ->
                        dialog.dismiss()
                    }
                    .create()
                    .show()
            }
        }

        override fun getItemCount(): Int = items.size
    }
}