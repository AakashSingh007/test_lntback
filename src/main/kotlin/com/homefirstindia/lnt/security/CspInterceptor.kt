package com.homefirstindia.lnt.security

import com.homefirstindia.lnt.util.NonceGenerator
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.stereotype.Component
import org.springframework.web.servlet.HandlerInterceptor

@Component
class CspInterceptor : HandlerInterceptor {

    override fun preHandle(
        request: HttpServletRequest,
        response: HttpServletResponse,
        handler: Any
    ): Boolean {
        // Generate a nonce for potential inline scripts
        val nonce = NonceGenerator.generateNonce()
        request.setAttribute("cspNonce", nonce)

        // Content Security Policy header with nonce
        val cspHeader = """
            default-src 'self';
            script-src 'self' 'nonce-$nonce' https://www.google.com/recaptcha/ https://jsd-widget.atlassian.com https://www.googletagmanager.com https://dev.homefirstindia.com https://developer.homefirstindia.com https://in-ccaas.ozonetel.com;
            style-src 'self' https://fonts.googleapis.com *.homefirstindia.com;
            img-src 'self' data:;
            font-src 'self' https://fonts.gstatic.com;
            object-src 'none';
            connect-src 'self' http://localhost:8080 https://api.homefirstindia.com https://www.google-analytics.com https://www.google.com/ https://dev.homefirstindia.com https://dev.homefirstindia.com:8080;
            frame-ancestors 'none';
            base-uri 'self';
            form-action 'self';
            frame-src 'self' https://www.google.com/ https://www.gstatic.com/firebasejs/ https://jsd-widget.atlassian.com https://www.googletagmanager.com https://maps.googleapis.com https://www.google.com https://dev.homefirstindia.com https://developer.homefirstindia.com https://in-ccaas.ozonetel.com;
            require-trusted-types-for 'script'
        """.trimIndent().replace("\n", " ")
        response.setHeader("Content-Security-Policy", cspHeader)

        // Strict Transport Security: enforce HTTPS for 1 year including subdomains
        response.setHeader("Strict-Transport-Security", "max-age=31536000; includeSubDomains")

        // Referrer Policy: only send origin when navigating
        response.setHeader("Referrer-Policy", "strict-origin-when-cross-origin")

        // Permissions Policy: limit APIs and features
        response.setHeader(
            "Permissions-Policy",
            "geolocation=(), microphone=(), camera=(), fullscreen=(self)"
        )

        return true
    }
}
