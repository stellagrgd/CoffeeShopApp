    package com.example.coffeeshopapp.Activity

    import android.os.Bundle
    import android.widget.EditText
    import android.widget.Toast
    import androidx.appcompat.app.AlertDialog
    import androidx.appcompat.app.AppCompatActivity
    import androidx.recyclerview.widget.LinearLayoutManager
    import com.example.coffeeshopapp.Adapter.ManagePopularAdapter
    import com.example.coffeeshopapp.Domain.ItemsModel
    import com.example.coffeeshopapp.databinding.ActivityManagePopularItemsBinding
    import com.google.firebase.database.*

    class ManagePopularItemsActivity : AppCompatActivity() {

        private lateinit var binding: ActivityManagePopularItemsBinding
        private lateinit var database: DatabaseReference
        private lateinit var adapter: ManagePopularAdapter
        private val popularList = mutableListOf<ItemsModel>()

        override fun onCreate(savedInstanceState: Bundle?) {
            super.onCreate(savedInstanceState)
            binding = ActivityManagePopularItemsBinding.inflate(layoutInflater)
            setContentView(binding.root)

            database = FirebaseDatabase.getInstance().reference

            binding.recyclerPopular.layoutManager = LinearLayoutManager(this)
            adapter = ManagePopularAdapter(popularList) { item ->
                deletePopularItem(item)
            }
            binding.recyclerPopular.adapter = adapter

            loadPopularItems()

            binding.backBtn.setOnClickListener { finish() }

            binding.btnAddPopular.setOnClickListener {
                showAddPopularDialog()
            }
        }

        private fun loadPopularItems() {
            database.child("Popular").addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    popularList.clear()
                    for (itemSnap in snapshot.children) {
                        val product = itemSnap.getValue(ItemsModel::class.java)
                        product?.let { popularList.add(it) }
                    }
                    adapter.notifyDataSetChanged()
                }

                override fun onCancelled(error: DatabaseError) {
                    Toast.makeText(this@ManagePopularItemsActivity, "Failed to load popular items", Toast.LENGTH_SHORT).show()
                }
            })
        }

        private fun showAddPopularDialog() {
            val editText = EditText(this)
            val dialog = AlertDialog.Builder(this)
                .setTitle("Add Popular Item")
                .setMessage("Enter product title:")
                .setView(editText)
                .setPositiveButton("Add") { _, _ ->
                    val title = editText.text.toString().trim()
                    if (title.isNotEmpty()) {
                        addPopularItem(title)
                    }
                }
                .setNegativeButton("Cancel", null)
                .create()
            dialog.show()
        }

        private fun addPopularItem(title: String) {
            database.child("Popular").orderByChild("title").equalTo(title)
                .addListenerForSingleValueEvent(object : ValueEventListener {
                    override fun onDataChange(popularSnapshot: DataSnapshot) {
                        if (popularSnapshot.exists()) {
                            Toast.makeText(this@ManagePopularItemsActivity, "Item already in Popular", Toast.LENGTH_SHORT).show()
                        } else {
                            database.child("Items").orderByChild("title").equalTo(title)
                                .addListenerForSingleValueEvent(object : ValueEventListener {
                                    override fun onDataChange(snapshot: DataSnapshot) {
                                        if (snapshot.exists()) {
                                            for (productSnap in snapshot.children) {
                                                val product = productSnap.getValue(ItemsModel::class.java)
                                                product?.let {
                                                    database.child("Popular").child(productSnap.key!!)
                                                        .setValue(it)
                                                        .addOnSuccessListener {
                                                            Toast.makeText(this@ManagePopularItemsActivity, "Popular item added", Toast.LENGTH_SHORT).show()
                                                        }
                                                }
                                            }
                                        } else {
                                            Toast.makeText(this@ManagePopularItemsActivity, "Product not found", Toast.LENGTH_SHORT).show()
                                        }
                                    }

                                    override fun onCancelled(error: DatabaseError) {
                                        Toast.makeText(this@ManagePopularItemsActivity, "Error searching product", Toast.LENGTH_SHORT).show()
                                    }
                                })
                        }
                    }

                    override fun onCancelled(error: DatabaseError) {}
                })
        }

        private fun deletePopularItem(item: ItemsModel) {
            AlertDialog.Builder(this)
                .setTitle("Confirm Deletion")
                .setMessage("Are you sure you want to delete '${item.title}' from Popular items?")
                .setPositiveButton("Delete") { _, _ ->
                    database.child("Popular").orderByChild("title").equalTo(item.title)
                        .addListenerForSingleValueEvent(object : ValueEventListener {
                            override fun onDataChange(snapshot: DataSnapshot) {
                                if (snapshot.exists()) {
                                    for (itemSnap in snapshot.children) {
                                        itemSnap.ref.removeValue()
                                    }
                                    Toast.makeText(this@ManagePopularItemsActivity, "Item removed from Popular", Toast.LENGTH_SHORT).show()
                                } else {
                                    Toast.makeText(this@ManagePopularItemsActivity, "Item not found", Toast.LENGTH_SHORT).show()
                                }
                            }

                            override fun onCancelled(error: DatabaseError) {
                                Toast.makeText(this@ManagePopularItemsActivity, "Error deleting item", Toast.LENGTH_SHORT).show()
                            }
                        })
                }
                .setNegativeButton("Cancel", null)
                .show()
        }
    }