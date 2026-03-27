package com.yunusemireskikara.shoptrackcrm.presentation.auth.auth.components

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import com.yunusemireskikara.shoptrackcrm.data.model.model.Customer


@Composable
fun CustomerCard(customer: Customer) {
    Card {
        Text(customer.name)
    }
}