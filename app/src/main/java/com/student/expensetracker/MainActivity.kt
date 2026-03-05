package com.student.expensetracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.student.expensetracker.ui.navigation.AppNavigation
import com.student.expensetracker.ui.theme.StudentExpenseTrackerTheme
import com.student.expensetracker.viewmodel.ExpenseViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: ExpenseViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()

        // Keep splash screen visible while loading
        var isReady = false
        splashScreen.setKeepOnScreenCondition { !isReady }

        super.onCreate(savedInstanceState)

        // Data is ready once we reach this point
        isReady = true

        enableEdgeToEdge()

        setContent {
            StudentExpenseTrackerTheme {
                AppNavigation(viewModel = viewModel)
            }
        }
    }
}
