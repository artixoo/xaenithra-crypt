package com.xaenithra.ui.chat

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.xaenithra.crypto.KeyManager
import com.xaenithra.network.WebSocketClient
import com.xaenithra.ui.theme.DarkGray
import com.xaenithra.ui.theme.NeonAccent
import org.json.JSONObject

data class ChatMessage(
    val sender: String,
    val text: String,
    val isMe: Boolean,
    val timestamp: Long = System.currentTimeMillis()
)

// Zero-Config Profiles
val UserColors = mapOf(
    "Artix" to Color(0xFFFF5252), // Red
    "Aryan" to Color(0xFF448AFF), // Blue
    "Yashika" to Color(0xFFFF4081), // Pink
    "Harmless Bot" to Color(0xFFE0E0E0), // Gray
    "Pikas" to Color(0xFFFFAB40), // Orange
    "Aquib" to Color(0xFF69F0AE)  // Green
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(
    username: String,
    webSocketClient: WebSocketClient,
    onLogout: () -> Unit
) {
    var messageText by remember { mutableStateOf("") }
    val messages = remember { mutableStateListOf<ChatMessage>() }
    
    // No more Peer Discovery Needed - We trust the Shared Key.

    DisposableEffect(Unit) {
        val listener = object : WebSocketClient.Listener {
            override fun onConnected() {}
            override fun onDisconnected() {}
            override fun onMessage(text: String) {
                try {
                    val json = JSONObject(text)
                    val type = json.optString("type")
                    val sender = json.optString("sender")
                    
                    if (type == "text") {
                        val payload = json.getJSONObject("payload")
                        val encryptedContent = payload.getString("content")
                        
                        // Try to decrypt with Shared Secret
                        val decrypted = KeyManager.decryptShared(encryptedContent)
                        if (decrypted != null) {
                             messages.add(ChatMessage(sender, decrypted, false)) 
                        } else {
                             messages.add(ChatMessage(sender, "⚠️ Decryption Failed", false))
                        }
                    } else if (type == "file") {
                         val payload = json.getJSONObject("payload")
                         val encryptedMeta = payload.getString("content")
                         val decryptedMetaJson = KeyManager.decryptShared(encryptedMeta)
                         
                         if (decryptedMetaJson != null) {
                             val meta = JSONObject(decryptedMetaJson)
                             val fileId = meta.getString("id")
                             // In real app, we would download logic here
                             messages.add(ChatMessage(sender, "📷 Secure Photo (ID: $fileId)", false)) 
                         }
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }
        webSocketClient.listener = listener
        onDispose { webSocketClient.listener = null }
    }
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // App Bar
        SmallTopAppBar(
            title = { Text("XAENITHRA // $username", style = MaterialTheme.typography.titleLarge) },
            colors = TopAppBarDefaults.smallTopAppBarColors(
                containerColor = DarkGray,
                titleContentColor = NeonAccent
            )
        )

        // Messages List
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 16.dp),
            reverseLayout = false // Normal layout for history
        ) {
            items(messages) { msg ->
                MessageBubble(msg)
            }
        }
        
        // Auto-scroll logic could be added here

        // Input Area
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
                .background(DarkGray, RoundedCornerShape(8.dp))
                .padding(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextField(
                value = messageText,
                onValueChange = { messageText = it },
                placeholder = { Text("Secure Broadcast...", color = Color.Gray) },
                modifier = Modifier.weight(1f),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                ),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(onSend = {
                    if (messageText.isNotEmpty()) {
                        // Shared Secret Broadcast
                        val encrypted = KeyManager.encryptShared(messageText)
                        val payload = JSONObject()
                        payload.put("content", encrypted)
                        
                        // Target ALL
                        webSocketClient.sendMessage("all", "text", payload.toString())
                        
                        // Add to my UI
                        messages.add(ChatMessage(username, messageText, true))
                        messageText = ""
                    }
                })
            )
            
            Button(
                onClick = {
                    if (messageText.isNotEmpty()) {
                        val encrypted = KeyManager.encryptShared(messageText)
                        val payload = JSONObject()
                        payload.put("content", encrypted)
                        webSocketClient.sendMessage("all", "text", payload.toString())
                        
                        messages.add(ChatMessage(username, messageText, true))
                        messageText = ""
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = NeonAccent)
            ) {
                Text("SEND", color = Color.Black)
            }
            
            // Attachment Button
             Button(
                onClick = {
                   val secretData = "This is a secret image bytes".toByteArray()
                   // Use KeyManager to encrypt file data (it uses random key internally now)
                   val encFile = KeyManager.encryptDataSymmetric(secretData)
                   
                   com.xaenithra.network.FileClient.uploadFile(encFile.cipherText, 
                       onSuccess = { uuid ->
                           // Prepare Metadata
                            val meta = JSONObject()
                            meta.put("id", uuid)
                            meta.put("key", encFile.key)
                            meta.put("nonce", encFile.nonce)
                            
                            // Encrypt Metadata with Shared Secret so everyone can read it
                            val encryptedMeta = KeyManager.encryptShared(meta.toString())
                            
                            val payload = JSONObject()
                            payload.put("content", encryptedMeta)
                            webSocketClient.sendMessage("all", "file", payload.toString())
                            
                            messages.add(ChatMessage(username, "Sent Secure Photo", true))
                       },
                       onError = { e ->
                           e.printStackTrace()
                           messages.add(ChatMessage(username, "Upload Failed", true))
                       }
                   )
                },
                 colors = ButtonDefaults.buttonColors(containerColor = DarkGray)
            ) {
                Text("+", color = androidx.compose.ui.graphics.Color.White)
            }
        }
    }
}

@Composable
fun MessageBubble(msg: ChatMessage) {
    val profileColor = UserColors[msg.sender] ?: NeonAccent
    
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalAlignment = if (msg.isMe) Alignment.End else Alignment.Start
    ) {
        if (!msg.isMe) {
            Text(
                text = msg.sender,
                style = MaterialTheme.typography.labelSmall,
                color = profileColor,
                modifier = Modifier.padding(start = 8.dp, bottom = 2.dp)
            )
        }
        
        Card(
            colors = CardDefaults.cardColors(
                containerColor = if (msg.isMe) Color.DarkGray else Color(0xFF1E1E1E)
            ),
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier.widthIn(max = 280.dp)
        ) {
            Text(
                text = msg.text,
                modifier = Modifier.padding(12.dp),
                color = Color.White
            )
        }
    }
}
