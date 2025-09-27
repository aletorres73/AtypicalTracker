package com.example.atypicaltracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import com.example.atypicaltracker.ui.screens.navigation.Navigation
import com.example.atypicaltracker.ui.theme.AtypicalTrackerTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AtypicalTrackerTheme {
                Navigation(
                    activity = this@MainActivity,
                    modifier = Modifier
                        .fillMaxSize()
                )
            }
        }
    }
}
