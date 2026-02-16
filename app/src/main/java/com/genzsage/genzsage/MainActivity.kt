package com.genzsage.genzsage

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.genzsage.genzsage.presentation.mainapp.MainApp
import com.genzsage.genzsage.presentation.mainapp.MainViewModel
import com.genzsage.genzsage.ui.theme.GenZSageTheme
import dagger.hilt.android.AndroidEntryPoint


@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GenZSageTheme {
            MainApp(splashScreen)                }
            }
        }
    }

