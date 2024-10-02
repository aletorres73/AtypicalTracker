package com.example.atypicaltracker.ui.common

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.sp
import com.example.atypicaltracker.R
import com.example.atypicaltracker.ui.theme.DarkGreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainTopAppBar(
    title: String = String(),
    scrollBehavior: TopAppBarScrollBehavior,
    onBack: () -> Unit = {},
    isNavigationOn: Boolean = false,
    onSearchIconClick: () -> Unit = {},
    onSignOutUser: () -> Unit = {}
) {
    TopAppBar(
        title = {
            Text(
                text = title,
                color = Color.LightGray,
                fontSize = 18.sp
            )
        },
        scrollBehavior = scrollBehavior,
        colors = TopAppBarDefaults.topAppBarColors(DarkGreen),
        actions = {
            if (!isNavigationOn) {
                IconButton(onClick = onSearchIconClick) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = stringResource(R.string.iconContentSearch),
                        tint = Color.LightGray
                    )
                }
                IconButton(onClick = onSignOutUser) {
                    Icon(
                        imageVector = Icons.Default.Logout,
                        contentDescription = "SignOut",
                        tint = Color.LightGray
                    )
                }
            }
        },
        navigationIcon = {
            if (isNavigationOn) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = stringResource(R.string.iconContentBack),
                        tint = Color.LightGray
                    )
                }
            }
        }
    )
}