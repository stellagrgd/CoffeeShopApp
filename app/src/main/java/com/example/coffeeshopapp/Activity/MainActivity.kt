package com.example.coffeeshopapp.Activity

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.Menu
import android.view.MenuItem
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.ActionBarDrawerToggle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.GravityCompat
import androidx.drawerlayout.widget.DrawerLayout
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.coffeeshopapp.Adapter.CategoryAdapter
import com.example.coffeeshopapp.Adapter.PopularAdapter
import com.example.coffeeshopapp.Helper.SharedPreferencesHelper
import com.example.coffeeshopapp.R
import com.example.coffeeshopapp.ViewModel.MainViewModel
import com.example.coffeeshopapp.databinding.ActivityMainBinding
import com.google.android.material.navigation.NavigationView


class  MainActivity : AppCompatActivity() {

    private lateinit var drawerLayout: DrawerLayout
    private lateinit var navigationView: NavigationView
    lateinit var toggle: ActionBarDrawerToggle
    lateinit var binding:ActivityMainBinding
    private val viewModel=MainViewModel()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding=ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        //pairnw username apo sharedpref!!!
        val username = SharedPreferencesHelper.getUsername(this)
        Toast.makeText(this, "Logged in as: $username", Toast.LENGTH_SHORT).show()

        drawerLayout = binding.drawerLayout
        navigationView = binding.navView

        setupNavigationView()
        initcategory()
        initPopular()
        initCart()

        //gia drawer menu
        val menuButton = findViewById<ImageView>(R.id.imageView2)
        menuButton.setOnClickListener {
            drawerLayout.openDrawer(GravityCompat.START)
        }

        toggle=ActionBarDrawerToggle(this,drawerLayout, R.string.nav_dr_open, R.string.nav_dr_close)
        drawerLayout.addDrawerListener(toggle)
        toggle.syncState()

        supportActionBar?.setDisplayHomeAsUpEnabled(true)
    }


    private fun setupNavigationView() {
        navigationView.post {
            val role = SharedPreferencesHelper.getRole(this)//elegxos gia role admin wste na emfanistei to eikonidio nav_admin
            val adminItem = navigationView.menu.findItem(R.id.nav_admin)
            adminItem?.isVisible = (role == "admin")
        }

        navigationView.setNavigationItemSelectedListener { menuItem ->
            when (menuItem.itemId) {
                R.id.nav_settings -> {
                    startActivity(Intent(this, SettingsActivity::class.java))
                    true
                }
                R.id.nav_home -> {
                    startActivity(Intent(this, MainActivity::class.java))
                    true
                }
                R.id.nav_profile -> {
                    startActivity(Intent(this, MyOrdersActivity::class.java))
                    true
                }

                R.id.nav_logout -> {
                    SharedPreferencesHelper.logout(this)
                    val intent = Intent(this, LoginActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    startActivity(intent)
                    finish()
                    true
                }
                R.id.nav_admin -> {
                    startActivity(Intent(this, AdminActivity::class.java))
                    true
                }
                R.id.nav_rate -> {
                    startActivity(Intent(this, RatingActivity::class.java))
                    true
                }
                else -> false
            }
        }
    }
    //psaxnw sygkekrimeno antikeimeno akoma kai se submenu
    fun findMenuItemById(menu: Menu, id: Int): MenuItem? {
        for (i in 0 until menu.size()) {
            val menuItem = menu.getItem(i)
            if (menuItem.itemId == id) {
                return menuItem
            }
            val subMenu = menuItem.subMenu
            if (subMenu != null) {
                val subMenuItem = findMenuItemById(subMenu, id)
                if (subMenuItem != null) {
                    return subMenuItem
                }
            }
        }
        return null
    }

    private fun initCart() {
        val username = SharedPreferencesHelper.getUsername(this)

        binding.cartBtn.setOnClickListener {
            val intent = Intent(this, CartActivity::class.java)
            intent.putExtra("username", username)
            startActivity(intent)
        }
    }


    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if(toggle.onOptionsItemSelected(item)){
            return true
        }
        return super.onOptionsItemSelected(item)

        if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
            drawerLayout.closeDrawer(GravityCompat.START)
        } else {
            super.onBackPressed()
        }
    }

    private fun initcategory(){
        viewModel.loadCategory().observeForever{
            binding.recyclerViewCategory.layoutManager=
                LinearLayoutManager(this@MainActivity, LinearLayoutManager.HORIZONTAL,false)
            binding.recyclerViewCategory.adapter=CategoryAdapter(it)
        }
        viewModel.loadCategory()
    }

    private fun initPopular(){
        viewModel.loadPopular().observeForever{
            binding.recyclerViewPopular.layoutManager= GridLayoutManager(this,2)
            binding.recyclerViewPopular.adapter= PopularAdapter(it)
        }
        viewModel.loadPopular()

    }


}