package com.xaenithra.ui.login

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.xaenithra.ui.theme.NeonAccent

@Composable
fun LoginScreen(
    onLoginSuccess: (String, String) -> Unit // returns user, pass
) {
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }

    val allowedUsers = listOf("Artix", "Aryan", "Yashika", "Harmless Bot", "Pikas", "Aquib")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "XAENITHRA",
            style = MaterialTheme.typography.displayMedium,
            color = MaterialTheme.colorScheme.onBackground
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Text(
            text = "RESTRICTED ACCESS",
            style = MaterialTheme.typography.labelSmall,
            color = Color.Red
        )

        Spacer(modifier = Modifier.height(48.dp))

        OutlinedTextField(
            value = username,
            onValueChange = { username = it },
            label = { Text("Operative ID") },
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = NeonAccent,
                unfocusedBorderColor = Color.Gray,
                focusedLabelColor = NeonAccent,
                unfocusedLabelColor = Color.Gray
            )
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Passphrase") },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = NeonAccent,
                unfocusedBorderColor = Color.Gray,
                focusedLabelColor = NeonAccent,
                unfocusedLabelColor = Color.Gray
            )
        )
        
        if (error.isNotEmpty()) {
            Spacer(modifier = Modifier.height(16.dp))
            Text(text = error, color = MaterialTheme.colorScheme.error)
        }

        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = {
                if (username in allowedUsers && password.isNotEmpty()) {
                    onLoginSuccess(username, password)
                } else {
                    error = "ACCESS DENIED"
                }
            },
            colors = ButtonDefaults.buttonColors(containerColor = NeonAccent),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("AUTHENTICATE", color = Color.Black)
        }
    }
}
