package com.homefirstindia.lnt.controller

import com.homefirstindia.lnt.service.NonceService
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.ui.Model
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import java.security.SecureRandom
import java.util.Base64

@RestController
@RequestMapping("/api/nonce")
class NonceController(private val nonceService: NonceService) {

    @GetMapping("/getNonce/{userId}")
    fun getNonce(@PathVariable("userId") userId: String): Map<String, String> {
        val nonce = nonceService.generateNonce(userId)
        return mapOf("nonce" to nonce, "expiresInSeconds" to "300")
    }

    @GetMapping("/")
    fun home(request: HttpServletRequest, model: Model): String {
        val nonce = request.getAttribute("cspNonce") as String
        model.addAttribute("cspNonce", nonce)
        return "index"
    }
}