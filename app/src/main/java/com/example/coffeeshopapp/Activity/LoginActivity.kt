package com.example.coffeeshopapp.Activity

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.text.InputType
import android.util.Log
import android.view.MotionEvent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import android.widget.*
import com.google.firebase.database.*
import com.google.firebase.database.ktx.getValue
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.coffeeshopapp.Helper.SharedPreferencesHelper
import com.example.coffeeshopapp.R
import com.example.coffeeshopapp.databinding.ActivityCartBinding
import com.example.coffeeshopapp.databinding.ActivityLoginBinding

class LoginActivity : AppCompatActivity() {
        lateinit var binding: ActivityLoginBinding
        private lateinit var login_username: EditText
        private lateinit var login_password: EditText
        private lateinit var signupRedirect: TextView

        @SuppressLint("ClickableViewAccessibility")
        override fun onCreate(savedInstanceState: Bundle?) {
            super.onCreate(savedInstanceState)


            val savedUser = SharedPreferencesHelper.getUsername(this)
            if (savedUser != null) {
                val intent = Intent(this, MainActivity::class.java)//to paw sthn main
                startActivity(intent)
                finish()
                return
            }

            enableEdgeToEdge()
            binding= ActivityLoginBinding.inflate(layoutInflater)
            setContentView(binding.root)

            login_username = findViewById(R.id.login_username)
            login_password = findViewById(R.id.login_password)
            signupRedirect = findViewById(R.id.signupRedirect)

            binding.loginBtn.setOnClickListener {
                if (validateUsername() && validatePassword()) {
                    checkUser()
                }
            }

            //gia mataki sto password
            var isPasswordVisible = false
            login_password.setOnTouchListener { v, event ->

                val drawableEnd = 2

                if (event.action == MotionEvent.ACTION_UP) {
                    val drawable = login_password.compoundDrawables[drawableEnd]
                    if (drawable != null) {
                        val bounds = drawable.bounds
                        val x = event.rawX.toInt()

                        val right = login_password.right
                        val drawableWidth = bounds.width()

                        if (x >= right - drawableWidth - login_password.paddingEnd) {
                            isPasswordVisible = !isPasswordVisible
                            if (isPasswordVisible) {
                                login_password.inputType = InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
                            } else {
                                login_password.inputType =
                                    InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
                            }

                            login_password.setSelection(login_password.text.length)
                            return@setOnTouchListener true
                        }
                    }
                }
                false
            }

            initSignupRedirect()
        }


        // elegxos gia kena pedia
        private fun validateUsername(): Boolean {
            val value = login_username.text.toString()
            return if (value.isEmpty()) {
                login_username.error = "Username cannot be empty"
                false
            } else {
                login_username.error = null
                true
            }
        }
        private fun validatePassword(): Boolean {
            val value = login_password.text.toString()
            return if (value.isEmpty()) {
                login_password.error = "Password cannot be empty"
                false
            } else {
                login_password.error = null
                true
            }
        }


        private fun checkUser() {
            val userUsername = login_username.text.toString().trim()
            val userPassword = login_password.text.toString().trim()

            val reference = FirebaseDatabase.getInstance().getReference("users")
            val checkUserDatabase = reference.orderByChild("username").equalTo(userUsername)//psaxnw username

            checkUserDatabase.addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    if (snapshot.exists()) {
                        login_username.error = null

                        val userSnapshot = snapshot.children.firstOrNull()
                        val passwordFromDB = userSnapshot?.child("password")?.getValue<String>()
                        val roleFromDB = userSnapshot?.child("role")?.getValue<String>()
                        val isAdminFromDB = userSnapshot?.child("isAdmin")?.getValue<Boolean>() ?: false

                        if (passwordFromDB == userPassword) {
                            login_password.error = null
                            val nameFromDB = userSnapshot.child("name").getValue<String>()
                            val emailFromDB = userSnapshot.child("email").getValue<String>()
                            val usernameFromDB = userSnapshot.child("username").getValue<String>()

                            val intent = Intent(this@LoginActivity, MainActivity::class.java)

                            intent.putExtra("name", nameFromDB)
                            intent.putExtra("email", emailFromDB)
                            intent.putExtra("username", usernameFromDB)
                            intent.putExtra("password", passwordFromDB)
                            intent.putExtra("role", roleFromDB)

                            SharedPreferencesHelper.saveUser(this@LoginActivity, usernameFromDB!!)
                            SharedPreferencesHelper.saveAdminStatus(this@LoginActivity, isAdminFromDB)
                            SharedPreferencesHelper.saveRole(this@LoginActivity, roleFromDB ?: "user")
                            startActivity(intent)
                            finish()

                        } else {
                            login_password.error = "Invalid Credentials"
                            login_password.requestFocus()
                        }
                    } else {
                        login_username.error = "User does not exist"
                        login_username.requestFocus()
                    }
                }

                override fun onCancelled(error: DatabaseError) {
                    Toast.makeText(this@LoginActivity, "Database error: ${error.message}", Toast.LENGTH_SHORT).show()
                }


            })
        }

        private fun initSignupRedirect() {
            binding.signupRedirect.setOnClickListener {
                startActivity(Intent(this, SignUpActivity::class.java))
            }
        }
    }