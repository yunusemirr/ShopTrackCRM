package com.yunusemireskikara.shoptrackcrm

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.google.firebase.auth.FirebaseAuth
import com.yunusemireskikara.shoptrackcrm.navigation.NavGraph
import com.yunusemireskikara.shoptrackcrm.navigation.Screen
import com.yunusemireskikara.shoptrackcrm.ui.theme.ShopTrackCRMTheme


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val startDestination = if (FirebaseAuth.getInstance().currentUser != null) {
            Screen.Home.route
        } else {
            Screen.Login.route
        }

        setContent {
            ShopTrackCRMTheme {
                NavGraph(startDestination = startDestination)
            }
        }
    }
}
