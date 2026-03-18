package com.example.coffeeshopapp.Activity

import android.content.Intent
import android.content.res.Configuration
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.bumptech.glide.Glide
import com.example.coffeeshopapp.Domain.ItemsModel
import com.example.coffeeshopapp.Helper.ManagmentCart
import com.example.coffeeshopapp.R
import com.example.coffeeshopapp.databinding.ActivityDetailBinding


class DetailActivity : AppCompatActivity() {
    lateinit var binding: ActivityDetailBinding
    private lateinit var managmentCart: ManagmentCart

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        managmentCart = ManagmentCart(this)

        bundle()
        initSizeList()
        initBackButton()
    }

    private fun initBackButton() {
        binding.backbtn.setOnClickListener {
            finish()
        }
    }



    private fun initSizeList() {
        val isDarkMode = (resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES
        val selectedBackground = if (isDarkMode) R.drawable.round_cont_dm else R.drawable.round_cont

        binding.apply {
            smallbtn.setOnClickListener {
                smallbtn.setBackgroundResource(selectedBackground)
                mediumbtn.setBackgroundResource(0)
                largebtn.setBackgroundResource(0)
            }
            mediumbtn.setOnClickListener {
                mediumbtn.setBackgroundResource(selectedBackground)
                smallbtn.setBackgroundResource(0)
                largebtn.setBackgroundResource(0)
            }
            largebtn.setOnClickListener {
                largebtn.setBackgroundResource(selectedBackground)
                mediumbtn.setBackgroundResource(0)
                smallbtn.setBackgroundResource(0)
            }
        }
    }

            private fun bundle() {//fortwnei stoixeia tou item
                binding.apply {
                    var item = intent.getSerializableExtra("object") as ItemsModel// pairnei antikeimeno item apo prohgoumeno activity(Main)

                    Glide.with(this@DetailActivity)
                        .load(item.picUrl[0])
                        .into(binding.picMain)

                    titleTxt.text = item.title
                    descriptionTxt.text = item.description
                    priceTxt.text = "€" + item.price

                    addToCartbtn.setOnClickListener {
                        item.numberInCart = Integer.valueOf(
                            numberItemTxt.text.toString()
                        )

                        managmentCart.insertItems(item)
                    }

                    backbtn.setOnClickListener {
                        startActivity(Intent(this@DetailActivity, MainActivity::class.java))
                    }
                    pluscart.setOnClickListener {
                        numberItemTxt.text = (item.numberInCart + 1).toString()
                        item.numberInCart++
                    }

                    minuscart.setOnClickListener {
                        if (item.numberInCart > 0) {
                            numberItemTxt.text = (item.numberInCart - 1).toString()
                            item.numberInCart--
                        }
                    }
                }

            }
        }



