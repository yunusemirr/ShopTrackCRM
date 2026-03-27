package com.yunusemireskikara.shoptrackcrm.data.model.model


data class Customer(
    val id: String = "",
    val userId: String = "", // Müşteriyi ekleyen kullanıcının ID'si
    val name: String = "",
    val phone: String = "",
    val debt: Double = 0.0,
    val totalDebt: Double = 0.0,
    val note: String = ""
)