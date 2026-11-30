package com.freedomstudio.hustle

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Repo.init(applicationContext)
        @Suppress("DEPRECATION")
        window.statusBarColor = android.graphics.Color.parseColor("#075234")
        setContent {
            HustleTheme { App() }
        }
    }
}
