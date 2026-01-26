package com.xaenithra.network

import android.util.Log
import okhttp3.*
import org.json.JSONObject
import java.util.concurrent.TimeUnit

class WebSocketClient(private val serverUrl: String) {
    private val client = OkHttpClient.Builder()
        .readTimeout(0, TimeUnit.MILLISECONDS)
        .build()
    
    private var webSocket: WebSocket? = null
    
    interface Listener {
        fun onConnected()
        fun onMessage(text: String)
        fun onDisconnected()
    }
    
    var listener: Listener? = null

    fun connect(username: String, password: String) {
        val request = Request.Builder()
            .url(serverUrl)
            .build()
            
        webSocket = client.newWebSocket(request, object : WebSocketListener() {
            override fun onOpen(webSocket: WebSocket, response: Response) {
                Log.d("XAENITHRA_NET", "Connected to server")
                
                // Send Auth
                val authPayload = JSONObject()
                authPayload.put("username", username)
                authPayload.put("password", password)
                
                val msg = JSONObject()
                msg.put("type", "auth")
                msg.put("payload", authPayload)
                
                webSocket.send(msg.toString())
                listener?.onConnected()
            }

            override fun onMessage(webSocket: WebSocket, text: String) {
                Log.d("XAENITHRA_NET", "Received: $text")
                listener?.onMessage(text)
            }

            override fun onClosed(webSocket: WebSocket, code: Int, reason: String) {
                Log.d("XAENITHRA_NET", "Closed: $reason")
                listener?.onDisconnected()
            }

            override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
                Log.e("XAENITHRA_NET", "Error: ${t.message}")
                listener?.onDisconnected()
            }
        })
    }
    
    fun sendMessage(target: String, type: String, payloadJson: String) {
        val msg = JSONObject()
        msg.put("type", type)
        msg.put("target", target)
        msg.put("payload", JSONObject(payloadJson))
        
        webSocket?.send(msg.toString())
    }
}
