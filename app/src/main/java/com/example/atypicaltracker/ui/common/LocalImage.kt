package com.example.atypicaltracker.ui.common

import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.example.atypicaltracker.R

@Composable
fun LocalImage(modifier: Modifier = Modifier) {
    Image(
        painter = painterResource(id = R.drawable.empyt_image),
        contentDescription = "Empty Image",
        contentScale = ContentScale.Crop,
        modifier = modifier
    )
}

