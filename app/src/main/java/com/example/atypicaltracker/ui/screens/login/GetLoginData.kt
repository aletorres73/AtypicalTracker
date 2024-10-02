package com.example.atypicaltracker.ui.screens.login

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.atypicaltracker.ui.theme.DarkGreen

@Composable
fun GetLoginData(
    vm: LoginViewModel,
    modifier: Modifier = Modifier,
    onLoginClickOk: () -> Unit,
    onLoginClickFail: () -> Unit
) {
    var password by rememberSaveable { mutableStateOf("") }
    var passwordHidden by rememberSaveable { mutableStateOf(true) }
    var email by rememberSaveable { mutableStateOf("") }


    TextField(
        value = email,
        onValueChange = { email = it },
        label = { Text(text = "Email") },
        singleLine = true,
        modifier = modifier,
        trailingIcon = { Icon(Icons.Filled.Email, contentDescription = "Email") }
    )

    TextField(
        value = password,
        onValueChange = { password = it },
        singleLine = true,
        label = { Text("Contraseña") },
        visualTransformation =
        if (passwordHidden) PasswordVisualTransformation() else VisualTransformation.None,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
        trailingIcon = {
            IconButton(onClick = { passwordHidden = !passwordHidden }) {
                val visibilityIcon =
                    if (passwordHidden) Icons.Filled.Visibility else Icons.Filled.VisibilityOff
                val description = if (passwordHidden) "Show password" else "Hide password"
                Icon(imageVector = visibilityIcon, contentDescription = description)
            }
        },
        modifier = modifier
    )

    Button(
        onClick = {
            vm.getUserData(email, password) { isLogged ->
                if (isLogged)
                    onLoginClickOk()
                else
                    onLoginClickFail()

            }
        },
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        colors = ButtonDefaults.buttonColors(DarkGreen)
    ) {
        Text(text = "Ingresar")
    }
}