package com.homefirstindia.lnt.service

import com.github.benmanes.caffeine.cache.Caffeine
import org.springframework.stereotype.Service
import java.security.SecureRandom
import java.util.Base64
import java.util.concurrent.TimeUnit

@Service
class NonceService {
    private val random = SecureRandom()
    private val encoder = Base64.getUrlEncoder().withoutPadding()

    private val cache = Caffeine.newBuilder()
        .expireAfterWrite(5, TimeUnit.MINUTES)
        .maximumSize(100_000)
        .build<String, String>()

    fun generateNonce(userId: String): String {
        val bytes = ByteArray(24)
        random.nextBytes(bytes)
        val nonce = encoder.encodeToString(bytes)
        cache.put(nonce, userId)
        return nonce
    }

    fun consumeNonce(userId: String, nonce: String): Boolean {
        val storedUser = cache.getIfPresent(nonce) ?: return false
        println("sotot$storedUser")
        return if (storedUser == userId) {
            cache.invalidate(nonce)
            true
        } else {
            false
        }
    }
}