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
    val image =
        "https://firebasestorage.googleapis.com/v0/b/atypicaltracker.appspot.com/o/Common%2Fempyt_image.png?alt=media&token=eb0f4df3-b34b-4b7d-8358-65006a46c1b1"
    AsyncImage(
        model = ImageRequest.Builder(LocalContext.current)
            .data(Images.Empty.url)
            .build(),
        contentDescription = "Empty Image",
        contentScale = ContentScale.Crop,
        modifier = modifier
    )
}

