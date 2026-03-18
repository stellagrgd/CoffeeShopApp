package com.example.coffeeshopapp.Activity

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.example.coffeeshopapp.databinding.ActivityAdminBinding

class AdminActivity : AppCompatActivity() {

    lateinit var binding: ActivityAdminBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityAdminBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initBack()
        initButtons()
    }

    private fun initBack() {
        binding.backBtn.setOnClickListener { finish() }
    }

    private fun initButtons() {
        binding.btnEditCategory.setOnClickListener {
            startActivity(Intent(this, ManageCategoriesActivity::class.java))
        }

        binding.btnEditItem.setOnClickListener {
            startActivity(Intent(this, ManageItemsActivity::class.java))
        }

        binding.btnEditPopular.setOnClickListener {
            startActivity(Intent(this, ManagePopularItemsActivity::class.java))
        }

        binding.btnEditOrder.setOnClickListener {
            startActivity(Intent(this, ManageOrdersActivity::class.java))
        }

        binding.btnEditReview.setOnClickListener {
            startActivity(Intent(this, ManageReviewsActivity::class.java))
        }

        binding.btnEditUser.setOnClickListener {
            startActivity(Intent(this, ManageUsersActivity::class.java))
        }
    }
}