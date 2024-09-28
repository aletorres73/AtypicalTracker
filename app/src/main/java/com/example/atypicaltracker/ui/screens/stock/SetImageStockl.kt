package com.example.atypicaltracker.ui.screens.stock

import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage
import com.example.atypicaltracker.ui.common.LocalImage

@Composable
fun SetImageStock(image: String) {
    if (image.isNotEmpty()) {
        val imageUrl = "https://drive.google.com/uc?export=download&id=$image"
        AsyncImage(
            model = imageUrl,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .aspectRatio(4f / 4f)
                .clip(MaterialTheme.shapes.extraSmall)
        )
    } else {
        LocalImage(
            modifier = Modifier
                .fillMaxSize()
                .aspectRatio(4 / 4f)
                .clip(MaterialTheme.shapes.extraSmall)
        )
    }
}
