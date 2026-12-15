package com.example.myfirstapp.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.myfirstapp.ui.screen.DataSourceScreen
import com.example.myfirstapp.ui.screen.MealAddScreen
import com.example.myfirstapp.ui.screen.MealAnalysisScreen
import com.example.myfirstapp.ui.screen.MealDetailScreen
import com.example.myfirstapp.ui.screen.MealListScreen

@Composable
fun MealNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController()
) {
    NavHost(
        navController = navController,
        startDestination = Screen.MealList.route,
        modifier = modifier
    ) {
        composable(Screen.MealList.route) {
            MealListScreen(
                onNavigateToAddMeal = {
                    navController.navigate(Screen.MealAdd.route)
                },
                onNavigateToAnalysis = {
                    navController.navigate(Screen.MealAnalysis.route)
                },
                onNavigateToDetail = { mealId ->
                    navController.navigate(Screen.MealDetail.createRoute(mealId))
                },
                onNavigateToDataSource = {
                    navController.navigate(Screen.DataSource.route)
                }
            )
        }

        composable(Screen.MealAdd.route) {
            MealAddScreen(
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        composable(Screen.MealAnalysis.route) {
            MealAnalysisScreen(
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        composable(Screen.DataSource.route) {
            DataSourceScreen(
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        composable(
            route = Screen.MealDetail.route,
            arguments = listOf(navArgument("mealId") { type = NavType.LongType })
        ) { backStackEntry ->
            val mealId = backStackEntry.arguments?.getLong("mealId") ?: 0L
            MealDetailScreen(
                mealId = mealId,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}
