package com.example.coffeeshopapp.Activity

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.Observer
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.coffeeshopapp.Adapter.ItemsListCategoryAdapter
import com.example.coffeeshopapp.R
import com.example.coffeeshopapp.ViewModel.MainViewModel
import com.example.coffeeshopapp.databinding.ActivityItemsListBinding
import java.util.ResourceBundle.getBundle

class ItemsListActivity : AppCompatActivity() {
    lateinit var binding:ActivityItemsListBinding
    private val viewModel=MainViewModel()
    private var id:String=""
    private var title:String=""
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding=ActivityItemsListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        getBundle()
        initList()
        setVariable()
    }
    private fun setVariable() {
        binding.backBtn.setOnClickListener{finish()}
    }
    private fun initList() {
        binding.apply {
            viewModel.loadItems(id).observe(this@ItemsListActivity,Observer{
                listView.layoutManager= LinearLayoutManager(this@ItemsListActivity,LinearLayoutManager.VERTICAL,false)
                listView.adapter=ItemsListCategoryAdapter(it)

            })
        }
    }

    private fun getBundle() {
        id=intent.getStringExtra("id")!!
        title=intent.getStringExtra("title")!!
        // !!-> ypothetw oti den einai null
        binding.categorytxt.text=title

    }
}