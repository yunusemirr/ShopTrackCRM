package com.yunusemireskikara.shoptrackcrm.data.model.model

data class User(
    val uid: String = "",
    val email: String = "",
    val firstName: String = "",
    val lastName: String = ""
) {
    val fullName: String
        get() = "$firstName $lastName".trim().ifEmpty { email }
}