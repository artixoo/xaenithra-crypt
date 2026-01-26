package com.xaenithra.network

import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.IOException

object FileClient {
    private val client = OkHttpClient()
    var BASE_URL = "http://10.0.2.2:8080" // Emulator localhost default

    fun uploadFile(data: ByteArray, onSuccess: (String) -> Unit, onError: (Exception) -> Unit) {
        val requestBody = MultipartBody.Builder()
            .setType(MultipartBody.FORM)
            .addFormDataPart(
                "file",
                "secure_upload",
                data.toRequestBody("application/octet-stream".toMediaTypeOrNull())
            )
            .build()

        val request = Request.Builder()
            .url("$BASE_URL/upload")
            .post(requestBody)
            .build()

        client.newCall(request).enqueue(object : okhttp3.Callback {
            override fun onFailure(call: okhttp3.Call, e: IOException) {
                onError(e)
            }

            override fun onResponse(call: okhttp3.Call, response: okhttp3.Response) {
                response.use {
                    if (!response.isSuccessful) {
                        onError(IOException("Unexpected code $response"))
                        return
                    }
                    val uuid = response.body?.string() ?: ""
                    onSuccess(uuid)
                }
            }
        })
    }
}
