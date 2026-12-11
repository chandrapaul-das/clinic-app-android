package com.example.clinic_app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.example.clinic_app.data.api.RetrofitClient
import com.example.clinic_app.ui.navigation.AppNavigation
import com.example.clinic_app.ui.theme.DynamicDentalTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Initialize API client & SharedPreferences
        RetrofitClient.init(applicationContext)

        setContent {
            DynamicDentalTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    AppNavigation()
                }
            }
        }
    }
}
