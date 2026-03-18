package com.example.coffeeshopapp.Activity


import android.os.Bundle
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.coffeeshopapp.databinding.ActivityManageCategoriesBinding
import com.example.coffeeshopapp.databinding.ItemCategoryBinding
import com.google.firebase.database.*

data class Category(val id: Int = 0, val title: String = "")

class ManageCategoriesActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var btnAddCategory: Button
    private lateinit var database: DatabaseReference
    private val categories = mutableListOf<Category>()
    private lateinit var adapter: CategoriesAdapter
    lateinit var binding: ActivityManageCategoriesBinding


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding= ActivityManageCategoriesBinding.inflate(layoutInflater)
        setContentView(binding.root)

        recyclerView = binding.recyclerCategories
        btnAddCategory = binding.btnAddCategory

        recyclerView.layoutManager = LinearLayoutManager(this)
        adapter = CategoriesAdapter(categories)
        recyclerView.adapter = adapter

        database = FirebaseDatabase.getInstance().getReference("Category")

        loadCategories()
        initback()

        btnAddCategory.setOnClickListener {
            showAddCategoryDialog()
        }
    }
    private fun initback() {
        binding.backBtn.setOnClickListener {finish()}
    }
    //trexon stigmiotypo twn data sto firebase
    private fun loadCategories() {
        database.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                categories.clear()
                snapshot.children.forEach { data ->
                    val category = data.getValue(Category::class.java)
                    if (category != null) {
                        categories.add(category)
                    }
                }
                adapter.notifyDataSetChanged()
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(this@ManageCategoriesActivity, "Failed to load categories", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun showAddCategoryDialog() {
        val editText = EditText(this)
        val dialog = AlertDialog.Builder(this)
            .setTitle("Add New Category")
            .setView(editText)
            .setPositiveButton("Add") { _, _ ->
                val title = editText.text.toString()
                if (title.isNotEmpty()) {
                    val newId = (categories.maxOfOrNull { it.id } ?: -1) + 1
                    val newCategory = Category(id = newId, title = title)
                    database.child(newId.toString()).setValue(newCategory)
                }
            }
            .setNegativeButton("Cancel", null)
            .create()
        dialog.show()
    }

    private fun showEditCategoryDialog(category: Category) {
        val editText = EditText(this)
        editText.setText(category.title)
        val dialog = AlertDialog.Builder(this)
            .setTitle("Edit Category")
            .setView(editText)
            .setPositiveButton("Update") { _, _ ->
                val newTitle = editText.text.toString()
                if (newTitle.isNotEmpty()) {
                    val updatedCategory = category.copy(title = newTitle)
                    database.child(category.id.toString()).setValue(updatedCategory)
                }
            }
            .setNegativeButton("Cancel", null)
            .create()
        dialog.show()
    }

    inner class CategoriesAdapter(private val categories: List<Category>) :
        RecyclerView.Adapter<CategoriesAdapter.CategoryViewHolder>() {

        inner class CategoryViewHolder(val binding: ItemCategoryBinding) : RecyclerView.ViewHolder(binding.root)

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CategoryViewHolder {
            val binding = ItemCategoryBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            return CategoryViewHolder(binding)
        }

        override fun onBindViewHolder(holder: CategoryViewHolder, position: Int) {
            val category = categories[position]
            holder.binding.txtTitle.text = category.title

            holder.binding.btnEdit.setOnClickListener {
                showEditCategoryDialog(category)
            }

            holder.binding.btnDelete.setOnClickListener {
                AlertDialog.Builder(this@ManageCategoriesActivity)
                    .setTitle("Confirm Deletion")
                    .setMessage("Are you sure you want to delete the category \"${category.title}\"?")
                    .setPositiveButton("OK") { _, _ ->
                        database.child(category.id.toString()).removeValue()
                    }
                    .setNegativeButton("Cancel") { dialog, _ ->
                        dialog.dismiss()
                    }
                    .create()
                    .show()
            }
        }

        override fun getItemCount(): Int = categories.size
    }
}
