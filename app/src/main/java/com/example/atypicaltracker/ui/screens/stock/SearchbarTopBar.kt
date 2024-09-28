package com.example.atypicaltracker.ui.screens.stock

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.atypicaltracker.ui.theme.DarkGreen

@Composable
fun SearchbarTopBar(
    query: TextFieldValue,
    onQueryChange: (TextFieldValue) -> Unit,
    onCleanQuery: () -> Unit,
    onClose: () -> Unit,
    focusRequester: FocusRequester
) {
    Box(
        modifier = Modifier.background(DarkGreen),
        contentAlignment = Alignment.BottomCenter
    ) {
        TextField(
            value = query,
            onValueChange = onQueryChange,
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentHeight()
                .padding(8.dp)
                .background(DarkGreen)
                .focusRequester(focusRequester),
            placeholder = { Text(text = "Buscar por artículo...", fontSize = 14.sp) },
            singleLine = true,
            shape = RoundedCornerShape(4.dp),
            colors = TextFieldDefaults.colors(
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
            ),
            trailingIcon = {
                IconButton(onClick = onCleanQuery) {
                    Icon(imageVector = Icons.Default.Clear, contentDescription = "Clear query")
                }
            },
            leadingIcon = {
                IconButton(onClick = onClose) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Back to TopBar"
                    )
                }
            },
        )
    }
}
