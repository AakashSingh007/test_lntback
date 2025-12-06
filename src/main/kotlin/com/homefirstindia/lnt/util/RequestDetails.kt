package com.homefirstindia.lnt.util

import com.homefirstindia.lnt.model.User
import com.homefirstindia.lnt.model.UserLoginInfo
import com.homefirstindia.lnt.repository.UserLoginInfoRepository
import jakarta.servlet.http.HttpServletRequest
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Service


@Service
class RequestDetails @Autowired constructor(
    private val userLoginInfoRepository: UserLoginInfoRepository
) {

    fun getReferer(request: HttpServletRequest): String? =
        request.getHeader("referer")

    fun getFullURL(request: HttpServletRequest): String {
        val requestURL = request.requestURL
        val queryString = request.queryString
        return if (queryString == null) requestURL.toString()
        else "$requestURL?$queryString"
    }

    fun getClientIpAddr(request: HttpServletRequest): String {
        val headers = listOf(
            "X-Forwarded-For",
            "Proxy-Client-IP",
            "WL-Proxy-Client-IP",
            "HTTP_CLIENT_IP",
            "HTTP_X_FORWARDED_FOR"
        )

        for (header in headers) {
            val ip = request.getHeader(header)
            if (!ip.isNullOrEmpty() && !ip.equals("unknown", ignoreCase = true)) {
                return ip
            }
        }

        return request.remoteAddr
    }

    fun getClientOS(request: HttpServletRequest): String {
        val agent = request.getHeader("User-Agent")?.lowercase() ?: return "Unknown"
        return when {
            "windows" in agent -> "Windows"
            "mac" in agent -> "Mac"
            "x11" in agent -> "Unix"
            "android" in agent -> "Android"
            "iphone" in agent -> "iPhone"
            else -> "Unknown, More-Info: ${request.getHeader("User-Agent")}"
        }
    }

    fun getClientBrowser(request: HttpServletRequest): String {
        val agent = request.getHeader("User-Agent") ?: return "Unknown"
        val user = agent.lowercase()

        return when {
            "msie" in user -> {
                val substring = agent.substringAfter("MSIE").substringBefore(";")
                "IE-${substring.trim().split(" ")[0]}"
            }
            "safari" in user && "version" in user -> {
                val version = agent.substringAfter("Version/").substringBefore(" ")
                "Safari-$version"
            }
            "opr" in user || "opera" in user -> {
                when {
                    "opera" in user -> {
                        val version = agent.substringAfter("Version/").substringBefore(" ")
                        "Opera-$version"
                    }
                    "opr" in user -> agent.substringAfter("OPR/").substringBefore(" ").let { "Opera-$it" }
                    else -> "Opera"
                }
            }
            "chrome" in user -> agent.substringAfter("Chrome/").substringBefore(" ").let { "Chrome-$it" }
            "firefox" in user -> agent.substringAfter("Firefox/").substringBefore(" ").let { "Firefox-$it" }
            user.contains("rv") -> "IE"
            else -> "Unknown, More-Info: $agent"
        }
    }

    fun addLoginInfo(request: HttpServletRequest, user: User, status: Boolean): Boolean {
        val info = UserLoginInfo().apply {
            ipAddress = getClientIpAddr(request)
            browser = getClientBrowser(request)
            os = getClientOS(request)
            emailId = user.emailId
            userId = user.id
            success = status
        }

        return try {
            userLoginInfoRepository.save(info)
            LoggerUtils.log("RequestDetails.addLoginInfo - Login info added successfully.")
            true
        } catch (ex: Exception) {
            LoggerUtils.log("RequestDetails.addLoginInfo - Exception: ${ex.message}")
            false
        }
    }


}
