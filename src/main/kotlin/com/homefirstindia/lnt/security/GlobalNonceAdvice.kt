package com.homefirstindia.lnt.security

import org.springframework.security.crypto.keygen.KeyGenerators
import org.springframework.web.bind.annotation.ControllerAdvice
import org.springframework.web.bind.annotation.ModelAttribute
import java.util.Base64

@ControllerAdvice
class GlobalNonceAdvice {
    private val generator = KeyGenerators.secureRandom(16)

    @ModelAttribute("cspNonce")
    fun nonce(): String {
        return Base64.getEncoder().encodeToString(generator.generateKey())
    }
}