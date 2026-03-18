package com.example.coffeeshopapp.Domain

import java.io.Serializable

data class ItemsModel(
    val id: Int=0,
    var title:String="",
    var description:String="",
    var picUrl:ArrayList<String> = ArrayList(),
    var price:Double=0.0,
    var numberInCart:Int=0,
    var extra:String=""
    ):Serializable
