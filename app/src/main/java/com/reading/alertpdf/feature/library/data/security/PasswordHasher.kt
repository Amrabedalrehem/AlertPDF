package com.reading.alertpdf.feature.library.data.security

import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Base64
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

internal object PasswordHasher {

    private const val ALGORITHM = "PBKDF2WithHmacSHA256"
    private const val ITERATIONS = 10_000
    private const val KEY_LENGTH_BITS = 256
    private const val SALT_BYTES = 16

    data class HashedPassword(
        val hash: String,
        val salt: String
    )

    fun hash(password: String): HashedPassword {
        val saltBytes = ByteArray(SALT_BYTES).also { SecureRandom().nextBytes(it) }
        val hashBytes = deriveKey(password, saltBytes)
        val encoder = Base64.getEncoder()
        return HashedPassword(
            hash = encoder.encodeToString(hashBytes),
            salt = encoder.encodeToString(saltBytes)
        )
    }

    fun verify(password: String, expectedHash: String, salt: String): Boolean {
        val decoder = Base64.getDecoder()
        val saltBytes = decoder.decode(salt)
        val expectedBytes = decoder.decode(expectedHash)
        val actualBytes = deriveKey(password, saltBytes)
        return MessageDigest.isEqual(actualBytes, expectedBytes)
    }

    private fun deriveKey(password: String, saltBytes: ByteArray): ByteArray {
        val spec = PBEKeySpec(password.toCharArray(), saltBytes, ITERATIONS, KEY_LENGTH_BITS)
        return try {
            SecretKeyFactory.getInstance(ALGORITHM).generateSecret(spec).encoded
        } finally {
            spec.clearPassword()
        }
    }
}
