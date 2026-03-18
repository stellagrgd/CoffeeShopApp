package com.example.coffeeshopapp.Activity

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.InputType
import android.text.TextWatcher
import android.view.MotionEvent
import android.widget.EditText
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import android.widget.*
import com.example.coffeeshopapp.R
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.coffeeshopapp.Helper.UsersClass
import com.example.coffeeshopapp.databinding.ActivityLoginBinding
import com.example.coffeeshopapp.databinding.ActivitySignUpBinding

class SignUpActivity : AppCompatActivity() {

    lateinit var binding: ActivitySignUpBinding
    private lateinit var signup_name: EditText
    private lateinit var signup_username: EditText
    private lateinit var signup_email: EditText
    private lateinit var signup_password: EditText
    private lateinit var loginRedirect: TextView
    private lateinit var signupBtn: Button

    private lateinit var database: FirebaseDatabase
    private lateinit var reference: DatabaseReference

    @SuppressLint("ClickableViewAccessibility")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding= ActivitySignUpBinding.inflate(layoutInflater)

        setContentView(binding.root)
        signup_name = findViewById(R.id.signup_name)
        signup_email = findViewById(R.id.signup_email)
        signup_username = findViewById(R.id.signup_username)
        signup_password = findViewById(R.id.signup_password)
        loginRedirect = findViewById(R.id.loginRedirect)
        signupBtn = findViewById(R.id.signupBtn)


        signupBtn.setOnClickListener {
            database = FirebaseDatabase.getInstance()
            reference = database.getReference("users")

            val name = signup_name.text.toString()
            val email = signup_email.text.toString()
            val username = signup_username.text.toString()
            val password = signup_password.text.toString()

            val helperClass = UsersClass(name, email, username, password, role = "user")
            reference.child(username).setValue(helperClass)

            Toast.makeText(this, "You have signed up successfully!", Toast.LENGTH_SHORT).show()

        }

        val signupPassword = findViewById<EditText>(R.id.signup_password)
        var isPasswordVisible = false
        signupPassword.setOnTouchListener { _, event ->
            val drawableEnd = 2

            if (event.action == MotionEvent.ACTION_UP) {
                val drawable = signupPassword.compoundDrawables[drawableEnd]
                if (drawable != null) {
                    val bounds = drawable.bounds
                    val x = event.rawX.toInt()
                    val right = signupPassword.right
                    val drawableWidth = bounds.width()

                    if (x >= right - drawableWidth - signupPassword.paddingEnd) {
                        isPasswordVisible = !isPasswordVisible
                        if (isPasswordVisible) {
                            signupPassword.inputType = InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
                        } else {
                            signupPassword.inputType =
                                InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
                        }

                        signupPassword.setSelection(signupPassword.text.length)
                        return@setOnTouchListener true
                    }
                }
            }
            false
        }
        //email validation
        signup_email.addTextChangedListener(object: TextWatcher{
            override fun afterTextChanged(s: Editable?) {
            }

            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
            }

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                if(android.util.Patterns.EMAIL_ADDRESS.matcher(signup_email.text.toString()).matches())
                else{signup_email.setError("Invalid Email")}
            }
        })

        initLoginRedirect()

    }

    private fun initLoginRedirect() {
        binding.loginRedirect.setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
        }
    }
}