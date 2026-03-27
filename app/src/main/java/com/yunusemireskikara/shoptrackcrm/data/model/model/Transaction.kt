package com.yunusemireskikara.shoptrackcrm.data.model.model

data class Transaction(
    val id: String = "",
    val customerId: String = "",
    val amount: Double = 0.0, // + borç, - ödeme
    val description: String = "",
    val timestamp: Long = System.currentTimeMillis()
)
