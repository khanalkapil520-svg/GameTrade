package com.example.myfirstapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.example.myfirstapp.ui.navigation.AppNav
import com.example.myfirstapp.ui.theme.MyFirstAppTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)

        var darkThemeEnabled by mutableStateOf(false)

        setContent {
            MyFirstAppTheme(
                darkTheme = darkThemeEnabled
            ) {
                AppNav(
                    darkThemeEnabled = darkThemeEnabled,
                    onToggleTheme = {
                        darkThemeEnabled = !darkThemeEnabled
                    }
                )
            }
        }
    }
}
