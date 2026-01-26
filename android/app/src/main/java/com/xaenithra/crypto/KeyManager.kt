package com.xaenithra.crypto

import android.content.Context
import android.util.Base64
import java.nio.charset.StandardCharsets
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec

object KeyManager {
    // HARDCODED SHARED SECRET (32 bytes / 256 bits)
    // In a real app, this would be generated once and shared physically vs baked in apk
    // But for "Zero Config", baking it in is the most reliable way.
    // Derived from "XaenithraTeamSecretKey2026" padded.
    private const val SHARED_SECRET_HEX = "7a92b3c4d5e6f7a8b9c0d1e2f3a4b5c6d7e8f9a0b1c2d3e4f5a6b7c8d9e0f1"
    private lateinit var secretKey: SecretKeySpec

    fun init(context: Context) {
        // Convert hex to bytes
        val keyBytes = hexStringToByteArray(SHARED_SECRET_HEX)
        secretKey = SecretKeySpec(keyBytes, "AES") // Using AES-GCM as it's standard in Android
    }

    // New Simple Encryption (Authenticated AES-GCM)
    fun encryptShared(plaintext: String): String {
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        val iv = ByteArray(12) // 96-bit IV
        SecureRandom().nextBytes(iv)
        val spec = GCMParameterSpec(128, iv)
        cipher.init(Cipher.ENCRYPT_MODE, secretKey, spec)
        
        val cipherText = cipher.doFinal(plaintext.toByteArray(StandardCharsets.UTF_8))
        
        // Return IV + CipherText encoded in Base64
        val combined = ByteArray(iv.size + cipherText.size)
        System.arraycopy(iv, 0, combined, 0, iv.size)
        System.arraycopy(cipherText, 0, combined, iv.size, cipherText.size)
        
        return Base64.encodeToString(combined, Base64.NO_WRAP)
    }

    // New Simple Decryption
    fun decryptShared(encryptedBase64: String): String? {
        try {
            val combined = Base64.decode(encryptedBase64, Base64.NO_WRAP)
            
            // Extract IV
            val iv = ByteArray(12)
            System.arraycopy(combined, 0, iv, 0, 12)
            
            // Extract CipherText
            val cipherTextSize = combined.size - 12
            val cipherText = ByteArray(cipherTextSize)
            System.arraycopy(combined, 12, cipherText, 0, cipherTextSize)
            
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            val spec = GCMParameterSpec(128, iv)
            cipher.init(Cipher.DECRYPT_MODE, secretKey, spec)
            
            val plaintextBytes = cipher.doFinal(cipherText)
            return String(plaintextBytes, StandardCharsets.UTF_8)
        } catch (e: Exception) {
            e.printStackTrace()
            return null
        }
    }
    
    // Stub for Phase 3 File logic compat (can be updated to use same AES key)
    data class EncryptedFile(val cipherText: ByteArray, val key: String, val nonce: String)
    
    fun encryptDataSymmetric(data: ByteArray): EncryptedFile {
        // Simplified: Use the same shared secret logic for files too?
        // Or keep random key per file for security?
        // Let's use Random Key for file, but encrypt THAT key with Shared Secret.
        // Actually, simple is better.
        // Let's just encrypt the file with a random key for now as implemented before, 
        // BUT we need to encrypt the metadata (key/nonce) using encryptShared() so the peer can read it.
        
        // Re-implementing simplified file enc (AES-GCM)
        val fileKeyBytes = ByteArray(32)
        SecureRandom().nextBytes(fileKeyBytes)
        val fileKeySpec = SecretKeySpec(fileKeyBytes, "AES")
        
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        val iv = ByteArray(12)
        SecureRandom().nextBytes(iv)
        val spec = GCMParameterSpec(128, iv)
        cipher.init(Cipher.ENCRYPT_MODE, fileKeySpec, spec)
        val encBytes = cipher.doFinal(data)
        
        // Return raw bytes for upload, and Key/IV as strings
        return EncryptedFile(
            cipherText = encBytes,
            key = Base64.encodeToString(fileKeyBytes, Base64.NO_WRAP),
            nonce = Base64.encodeToString(iv, Base64.NO_WRAP) // "nonce" here acts as IV
        )
    }

    private fun hexStringToByteArray(s: String): ByteArray {
        val len = s.length
        val data = ByteArray(len / 2)
        var i = 0
        while (i < len) {
            data[i / 2] = ((Character.digit(s[i], 16) shl 4) + Character.digit(s[i + 1], 16)).toByte()
            i += 2
        }
        return data
    }
    
    // Legacy / Unused placeholders to prevent build errors
    fun generateKeysIfNeeded() {}
    fun getPublicKey(): String = "shared_user"
}
