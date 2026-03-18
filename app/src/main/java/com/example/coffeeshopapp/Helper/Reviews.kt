package com.example.coffeeshopapp.Helper

data class Reviews(
    val reviewId: String = "",
    val username: String = "",
    val rating: Int=0,
    val comment: String="",
    val date: String = ""
)