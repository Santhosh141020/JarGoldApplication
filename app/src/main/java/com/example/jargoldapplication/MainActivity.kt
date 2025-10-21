package com.example.jargoldapplication

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.example.jargoldapplication.ui.theme.JarGoldApplicationTheme
import com.example.jargoldapplication.ui.viewmodel.OnBoardingViewModel
import androidx.navigation.compose.rememberNavController
import com.example.jargoldapplication.ui.navigation.AppNavHost

class MainActivity : ComponentActivity() {
    val viewModel: OnBoardingViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            JarGoldApplicationTheme {
                val navController = rememberNavController()
                AppNavHost(navController = navController, viewModel = viewModel)
            }
        }
    }
}

