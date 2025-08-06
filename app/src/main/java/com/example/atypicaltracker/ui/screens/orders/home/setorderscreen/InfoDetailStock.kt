package com.example.atypicaltracker.ui.screens.orders.home.setorderscreen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.atypicaltracker.domain.entities.Images
import com.example.atypicaltracker.ui.viewmodels.SetOrderViewModel

@Composable
fun InfoDetailStock(
    stockSelected: () -> Unit,
    page: Int,
    state: SetOrderViewModel.UiState
) {
    Column(
        modifier = Modifier
            .clickable(onClick = { stockSelected() }),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier.size(150.dp), // Reducido para que entre en 100.dp de alto
            contentAlignment = Alignment.Center
        ) {
            val image = state.detailList[page].image
            val imageItem =
                if (image == "Sin imagen") Images.Empty.url else image
            AsyncImage(
                model = imageItem,
                contentDescription = "set order detail image",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(8.dp))
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = state.detailList[page].color,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
