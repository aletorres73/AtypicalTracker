package com.example.atypicaltracker.ui.screens.splash

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import com.example.atypicaltracker.R
import com.example.atypicaltracker.ui.theme.AtypicalTrackerTheme
import com.example.atypicaltracker.ui.theme.Screen

@Composable
fun SplashScreen(onNavigate: @Composable () -> Unit) {
    Screen {
        Splash()
        onNavigate()
    }
}

@Composable
fun Splash() {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Image(
            painter = painterResource(id = R.drawable.atypical_icon),
            contentDescription = "Empty Image",
            contentScale = ContentScale.Crop,
            modifier = Modifier.clip(CircleShape)
        )
    }
}

@Preview(showBackground = true)
@Composable
fun SplashScreenPreview() {
    AtypicalTrackerTheme {
        Screen {
            Splash()
        }
    }
}