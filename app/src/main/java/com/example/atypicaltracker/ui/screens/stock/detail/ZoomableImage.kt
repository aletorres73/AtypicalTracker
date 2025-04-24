package com.example.atypicaltracker.ui.screens.stock.detail

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.gestures.rememberTransformableState
import androidx.compose.foundation.gestures.transformable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage
import kotlinx.coroutines.launch

@Composable
fun ZoomableImage(imageUrl: String) {
    var scale by remember { mutableFloatStateOf(1f) }
    val animatedScale by animateFloatAsState(targetValue = scale, label = "")
    var offset by remember { mutableStateOf(Offset.Zero) }
    val animatedOffsetX = remember { Animatable(0f) }
    val animatedOffsetY = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()

    val scaleState = rememberTransformableState { zoomChange, offsetChange, _ ->
        scale *= zoomChange
        offset += offsetChange
        scope.launch {
            animatedOffsetX.snapTo(offset.x)
            animatedOffsetY.snapTo(offset.y)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .transformable(state = scaleState)
            .pointerInput(Unit) {
                detectTapGestures(
                    onDoubleTap = {
                        scope.launch {
                            animatedOffsetX.animateTo(0f)
                            animatedOffsetY.animateTo(0f)
                            scale = 1f
                        }
                        offset = Offset.Zero
                    }
                )
            }
            .pointerInput(Unit) {
                detectTransformGestures { _, pan, zoom, _ ->
                    scale *= zoom
                    offset += pan
                    scope.launch {
                        animatedOffsetX.snapTo(offset.x)
                        animatedOffsetY.snapTo(offset.y)
                    }
                }
            }
    ) {
        AsyncImage(
            model = imageUrl,
            contentDescription = "Zoomable Image",
            modifier = Modifier
                .graphicsLayer(
                    scaleX = maxOf(1f, minOf(3f, animatedScale)),
                    scaleY = maxOf(1f, minOf(3f, animatedScale)),
                    translationX = animatedOffsetX.value,
                    translationY = animatedOffsetY.value
                )
                .fillMaxSize(),
            contentScale = ContentScale.Fit
        )
    }
}


