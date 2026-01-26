package com.xaenithra

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.*
import com.xaenithra.ui.login.LoginScreen
import com.xaenithra.ui.theme.XaenithraTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            XaenithraTheme {
                // Simple state-based navigation for now
                var isLoggedIn by remember { mutableStateOf(false) }
                var loggedInUser by remember { mutableStateOf("") }
                var statusText by remember { mutableStateOf("Ready") }
                
                // Using a ref to hold the WS client to pass to ChatScreen
                var webSocketClient by remember { mutableStateOf<com.xaenithra.network.WebSocketClient?>(null) }
                
                // Initialize Crypto (LazySodium needs context)
                val context = androidx.compose.ui.platform.LocalContext.current
                LaunchedEffect(Unit) {
                    com.xaenithra.crypto.KeyManager.init(context)
                }

                if (!isLoggedIn) {

                    LoginScreen(onLoginSuccess = { user, pass ->
                        // 1. Initialize Crypto (Shared Secret)
                        com.xaenithra.crypto.KeyManager.init(context)
                        
                        // 2. Connect to Server
                        val url = com.xaenithra.config.AppConfig.SERVER_URL
                        com.xaenithra.network.FileClient.BASE_URL = url.replace("ws://", "http://").replace("wss://", "https://").replace("/ws", "")
                        
                        val ws = com.xaenithra.network.WebSocketClient(url)
                        // Simple Connect
                        ws.connect(user, pass)
                        webSocketClient = ws
                        loggedInUser = user
                        
                        ws.listener = object : com.xaenithra.network.WebSocketClient.Listener {
                            override fun onConnected() {}
                            
                            override fun onMessage(text: String) {
                                // Rudimentary check for auth success
                                if (text.contains("auth_success")) {
                                    isLoggedIn = true
                                    statusText = "Secure Link Established"
                                }
                            }
                            override fun onDisconnected() {
                                isLoggedIn = false
                                statusText = "Disconnected"
                            }
                        }
                    })
                } else {
                    // Chat Screen when logged in
                    com.xaenithra.ui.chat.ChatScreen(
                        username = loggedInUser, // We need to store this state
                        webSocketClient = webSocketClient!!, // Passed from state
                        onLogout = { isLoggedIn = false }
                    )
                }
            }
        }
    }
}
