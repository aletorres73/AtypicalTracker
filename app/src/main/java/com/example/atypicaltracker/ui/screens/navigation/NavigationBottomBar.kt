package com.example.atypicaltracker.ui.screens.navigation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Sell
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.atypicaltracker.ui.theme.AtypicalTheme

@Composable
fun NavigationBottomBar(
    onNavigationRoute: (Any) -> Unit = {}
) {
    BottomAppBar(
        containerColor = AtypicalTheme.colorScheme.onPrimary
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            NavigationIcons(
                icon = Icons.Default.Home,
                description = "Inventario",
                onClickNavigationIcon = { onNavigationRoute(NavStock) })
            NavigationIcons(
                icon = Icons.Default.Sell,
                description = "Pedidos",
                onClickNavigationIcon = { onNavigationRoute(NavOrders) })
            NavigationIcons(
                icon = Icons.Default.Person,
                description = "Clientes",
                onClickNavigationIcon = { onNavigationRoute(NavClients) })
            NavigationIcons(
                icon = Icons.Default.Info,
                description = "Perfil",
                onClickNavigationIcon = { onNavigationRoute(NavUser) })
        }
    }
}

@Composable
fun NavigationIcons(
    icon: ImageVector,
    description: String,
    onClickNavigationIcon: () -> Unit
) {
    IconButton(onClick = { onClickNavigationIcon() }, modifier = Modifier.size(80.dp)) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(imageVector = icon, contentDescription = description)
            Text(text = description, style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Preview
@Composable
fun NavigationBottomBarPreview() {
    NavigationBottomBar()
}