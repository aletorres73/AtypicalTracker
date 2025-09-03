package com.example.atypicaltracker.ui.screens.user

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.atypicaltracker.ui.theme.AtypicalTheme

@Composable
fun DataUser(
    paddingValues: PaddingValues,
    name: String,
    lastName: String,
    email: String,
    rol: String,
    onNameChange: (String) -> Unit = {},
    onLastNameChange: (String) -> Unit = {},
    onEmailChange: (String) -> Unit = {},
    onRolChange: (String) -> Unit = {},
    colorText: Color = AtypicalTheme.colorScheme.onSecondary
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(paddingValues),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        val textColor = OutlinedTextFieldDefaults.colors().copy(
            focusedTextColor = colorText,
            unfocusedTextColor = colorText,
            unfocusedLeadingIconColor = colorText
        )
        OutlinedTextField(
            value = name,
            onValueChange = { onNameChange(it) },
            label = { Text("Nombre", color = colorText) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            colors = textColor
        )

        OutlinedTextField(
            value = lastName,
            onValueChange = { onLastNameChange(it) },
            label = { Text("Apellido", color = colorText) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            colors = textColor
        )

        OutlinedTextField(
            value = email,
            onValueChange = { onEmailChange(it) },
            label = { Text("Email", color = colorText) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            colors = textColor,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
        )
        OutlinedTextField(
            enabled = false,
            value = if (rol == "user" || rol == "") "Vendedor" else rol,
            onValueChange = { },
            label = { Text("Rol", color = colorText) },
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors().copy(
                disabledTextColor = AtypicalTheme.colorScheme.onSecondary,
            ),
            singleLine = true,
        )
    }
}

@Preview
@Composable
fun DataUserPreview() {
    DataUser(
        paddingValues = PaddingValues(),
        name = "Name",
        lastName = "LastName",
        email = "Email",
        rol = "Rol"
    )
}