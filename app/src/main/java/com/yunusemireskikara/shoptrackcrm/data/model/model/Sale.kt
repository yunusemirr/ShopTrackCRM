package com.yunusemireskikara.shoptrackcrm.data.model.model


data class Sale(
    val id: String = "",
    val productName: String = "",
    val quantity: Int = 0,
    val unitPrice: Double = 0.0,
    val date: Long = System.currentTimeMillis()
)