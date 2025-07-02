package com.example.atypicaltracker.ui.common

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.atypicaltracker.domain.entities.Images

@Composable
fun LocalImage(modifier: Modifier = Modifier) {
    AsyncImage(
        model = ImageRequest.Builder(LocalContext.current)
            .data(Images.Empty.url)
            .build(),
        contentDescription = "Empty Image",
        contentScale = ContentScale.Crop,
        modifier = modifier
    )
}

