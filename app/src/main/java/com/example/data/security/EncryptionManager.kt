package com.example.data.security

import android.util.Base64
import javax.crypto.Cipher
import javax.crypto.spec.IvParameterSpec
import javax.crypto.spec.SecretKeySpec

object EncryptionManager {
    private const val ALGORITHM = "AES/CBC/PKCS5Padding"
    // Static demo 256-bit key for local E2EE simulation
    private val KEY_BYTES = "AmorChatSecretKeyForE2EE2026!!".toByteArray().copyOf(32)
    private val IV_BYTES = "1234567890123456".toByteArray()

    fun encrypt(plainText: String): String {
        return try {
            val cipher = Cipher.getInstance(ALGORITHM)
            val secretKey = SecretKeySpec(KEY_BYTES, "AES")
            val ivSpec = IvParameterSpec(IV_BYTES)
            cipher.init(Cipher.ENCRYPT_MODE, secretKey, ivSpec)
            val encrypted = cipher.doFinal(plainText.toByteArray(Charsets.UTF_8))
            Base64.encodeToString(encrypted, Base64.NO_WRAP)
        } catch (e: Exception) {
            plainText
        }
    }

    fun decrypt(encryptedText: String): String {
        return try {
            val cipher = Cipher.getInstance(ALGORITHM)
            val secretKey = SecretKeySpec(KEY_BYTES, "AES")
            val ivSpec = IvParameterSpec(IV_BYTES)
            cipher.init(Cipher.DECRYPT_MODE, secretKey, ivSpec)
            val decoded = Base64.decode(encryptedText, Base64.NO_WRAP)
            String(cipher.doFinal(decoded), Charsets.UTF_8)
        } catch (e: Exception) {
            encryptedText
        }
    }
}
