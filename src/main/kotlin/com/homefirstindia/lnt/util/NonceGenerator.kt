package com.homefirstindia.lnt.util

import org.springframework.security.crypto.keygen.KeyGenerators
import java.util.Base64

object NonceGenerator {
    private val generator = KeyGenerators.secureRandom(16) // 16 bytes of randomness

    fun generateNonce(): String {
        val bytes = generator.generateKey()
        return Base64.getEncoder().encodeToString(bytes)
    }
}
