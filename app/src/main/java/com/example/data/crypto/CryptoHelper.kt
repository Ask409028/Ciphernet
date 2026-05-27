package com.example.data.crypto

import android.util.Base64
import java.security.KeyPair
import java.security.KeyPairGenerator
import java.security.MessageDigest
import java.security.PrivateKey
import java.security.PublicKey
import java.security.Signature
import javax.crypto.Cipher
import javax.crypto.spec.IvParameterSpec
import javax.crypto.spec.SecretKeySpec

/**
 * Robust encryption tool supporting real AES-256-CBC local encryption and RSA visual keys.
 * Handles background encoding/decoding gracefully.
 */
object CryptoHelper {
    private const val AES_TRANSFORMATION = "AES/CBC/PKCS5Padding"
    private const val RSA_TRANSFORMATION = "RSA/ECB/PKCS1Padding"

    /**
     * Derives a 256-bit AES Key Spec from any seed string (like a shared secret or passphrase)
     */
    fun deriveAESKey(seed: String): SecretKeySpec {
        val digest = MessageDigest.getInstance("SHA-256")
        val bytes = digest.digest(seed.toByteArray(Charsets.UTF_8))
        return SecretKeySpec(bytes, "AES")
    }

    /**
     * Generates a random 16-byte Initialization Vector (IV)
     */
    fun generateIV(): ByteArray {
        val iv = ByteArray(16)
        java.security.SecureRandom().nextBytes(iv)
        return iv
    }

    /**
     * Encrypts plain text using AES/CBC/PKCS5Padding.
     * Returns a Pair of: (Base64 Ciphertext, Base64 IV)
     */
    fun encryptAES(plainText: String, secretKey: SecretKeySpec, iv: ByteArray): Pair<String, String> {
        return try {
            val cipher = Cipher.getInstance(AES_TRANSFORMATION)
            val ivSpec = IvParameterSpec(iv)
            cipher.init(Cipher.ENCRYPT_MODE, secretKey, ivSpec)
            val encryptedBytes = cipher.doFinal(plainText.toByteArray(Charsets.UTF_8))
            val base64Cipher = Base64.encodeToString(encryptedBytes, Base64.NO_WRAP)
            val base64IV = Base64.encodeToString(iv, Base64.NO_WRAP)
            Pair(base64Cipher, base64IV)
        } catch (e: Exception) {
            e.printStackTrace()
            Pair("ERROR_ENCRYPTION_FAILED", "")
        }
    }

    /**
     * Decrypts AES/CBC/PKCS5Padding ciphertext using a Base64 key and Base64 IV.
     */
    fun decryptAES(ciphertextBase64: String, secretKey: SecretKeySpec, ivBase64: String): String {
        return try {
            val encryptedBytes = Base64.decode(ciphertextBase64, Base64.NO_WRAP)
            val iv = Base64.decode(ivBase64, Base64.NO_WRAP)
            val cipher = Cipher.getInstance(AES_TRANSFORMATION)
            val ivSpec = IvParameterSpec(iv)
            cipher.init(Cipher.DECRYPT_MODE, secretKey, ivSpec)
            val decryptedBytes = cipher.doFinal(encryptedBytes)
            String(decryptedBytes, Charsets.UTF_8)
        } catch (e: Exception) {
            e.printStackTrace()
            "Decryption Error: Key mismatch or tampered payload."
        }
    }

    /**
     * Generates an RSA KeyPair for a user to simulate secure key exchanges.
     */
    fun generateRSAKeyPair(): KeyPair {
        return try {
            val generator = KeyPairGenerator.getInstance("RSA")
            generator.initialize(2048)
            generator.generateKeyPair()
        } catch (e: Exception) {
            KeyPairGenerator.getInstance("RSA").generateKeyPair() // fallback
        }
    }

    /**
     * Helper to encode Key to readable text (e.g., fingerprinted/abbreviated form)
     */
    fun getKeyFingerprint(keyBytes: ByteArray): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val hash = digest.digest(keyBytes)
        return hash.joinToString("") { "%02X".format(it) }.take(24).chunked(4).joinToString(":")
    }
}
