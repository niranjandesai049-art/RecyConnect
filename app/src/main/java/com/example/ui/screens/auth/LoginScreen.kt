package com.example.ui.screens.auth

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.viewmodel.AuthState
import com.example.viewmodel.AuthViewModel

@Composable
fun LoginScreen(authViewModel: AuthViewModel) {
    val authState by authViewModel.authState.collectAsState()

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "RecyConnect",
            style = MaterialTheme.typography.displaySmall,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        Text(
            text = "Turn Waste Into Value",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.secondary,
            modifier = Modifier.padding(bottom = 32.dp)
        )

        if (authState is AuthState.Loading) {
            Text("Loading...")
        } else {
            Button(
                onClick = { authViewModel.loginAsCitizen() },
                modifier = Modifier.fillMaxWidth().height(56.dp).padding(bottom = 16.dp)
            ) {
                Text("Login as Citizen")
            }
            
            Button(
                onClick = { authViewModel.loginAsRecycler() },
                modifier = Modifier.fillMaxWidth().height(56.dp)
            ) {
                Text("Login as Recycler")
            }
        }
    }
}
