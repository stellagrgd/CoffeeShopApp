package com.example.coffeeshopapp.Helper

data class UsersClass(
    var name: String? = null,
    var email: String? = null,
    var username: String? = null,
    var password: String? = null,
    val role: String = "user",
)