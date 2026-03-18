package com.example.coffeeshopapp.Activity

import android.content.Context
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import com.example.coffeeshopapp.databinding.ActivitySettingsBinding
import com.example.coffeeshopapp.Helper.ThemeManager


class SettingsActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySettingsBinding

    override fun onCreate(savedInstanceState: Bundle?) {

        if (ThemeManager.isDarkMode(this)) {
            ThemeManager.setDarkMode(this, true)
        } else {
            ThemeManager.setDarkMode(this, false)
        }

        super.onCreate(savedInstanceState)

        binding = ActivitySettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.themeSwitch?.isChecked = ThemeManager.isDarkMode(this)

        binding.themeSwitch?.setOnCheckedChangeListener { _, isChecked ->
            ThemeManager.setDarkMode(this, isChecked)
            recreate()
        }

        initback()
    }

    private fun initback() {
        binding.backBtn.setOnClickListener {finish()}
    }
}