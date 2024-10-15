package com.example.atypicaltracker.ui.screens.detail

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage
import com.example.atypicaltracker.ui.common.LocalImage

@Composable
fun SetImageStockDetail(image: String, onClickImage: () -> Unit) {
    if (image.isNotEmpty()) {
//        val imageUrl = "https://drive.google.com/uc?export=download&id=$image"
        AsyncImage(model = image,
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .clickable { onClickImage() }
                .wrapContentSize()
                .aspectRatio(16f / 9f)
                .clip(MaterialTheme.shapes.extraSmall)
        )
    } else {
        LocalImage(
            modifier = Modifier
                .clickable { onClickImage() }
                .fillMaxSize()
                .aspectRatio(16 / 9f)
                .clip(MaterialTheme.shapes.extraSmall)
        )
    }
}

