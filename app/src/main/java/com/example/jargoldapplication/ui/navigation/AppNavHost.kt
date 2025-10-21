package com.example.jargoldapplication.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.jargoldapplication.ui.screens.ScreenA
import com.example.jargoldapplication.ui.screens.ScreenB
import com.example.jargoldapplication.ui.viewmodel.OnBoardingViewModel

private const val ANIMATION_SCREEN = "ANIMATION_SCREEN"
private const val LANDING_PAGE = "LANDING_PAGE"


@Composable
fun AppNavHost(navController: NavHostController, viewModel: OnBoardingViewModel) {
    NavHost(navController = navController, startDestination = ANIMATION_SCREEN) {
        composable(ANIMATION_SCREEN) {
            ScreenA(viewModel = viewModel, onCompleteNavigate = {
                navController.navigate(LANDING_PAGE)
            })
        }
        composable(LANDING_PAGE) {
            ScreenB(onBack = { navController.popBackStack() })
        }
    }
}


