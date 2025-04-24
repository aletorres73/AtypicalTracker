package com.example.atypicaltracker.ui.screens.stock.detail

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.atypicaltracker.ui.common.LocalImage

@Composable
fun SetImageStockDetail(image: String, onClickImage: () -> Unit) {
    if (image.isNotEmpty() && image != "Sin imagen") {
//        val imageUrl = "https://drive.google.com/uc?export=download&id=$image"
        AsyncImage(
            model = ImageRequest.Builder(LocalContext.current)
                .data(image)
                .build(),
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

