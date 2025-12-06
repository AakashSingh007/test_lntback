package com.homefirstindia.lnt.util

import java.util.*
import java.util.concurrent.ThreadLocalRandom

object BasicUtils {

    fun getRandomUUID(): String = UUID.randomUUID().toString()

    fun isNotNullOrNA(value: String?): Boolean {
        return (null != value && !value.equals(NA, ignoreCase = true) && !value.equals(
            "Null",
            ignoreCase = true
        ) && value.isNotEmpty())
    }

    fun isNullOrNA(value: String?): Boolean {
        return !isNotNullOrNA(value)
    }

//    fun isNullOrEmpty(value: String?): Boolean {
//        return (null == value && value.equals(NA, ignoreCase = true) && value.equals(
//            "Null",
//            ignoreCase = true
//        ))
//    }

    fun getRandomPassword(count: Int): String {
        return randomAlphanumeric(count)
    }

    fun randomAlphanumeric(count: Int): String {
        val chars = ('A'..'Z') + ('a'..'z') + ('0'..'9')
        return (1..count)
            .map { chars.random() }
            .joinToString("")
    }

    fun isValidPassword(cred: String): Boolean {
        return cred.length >= 8
    }

    fun isValidEmail(email: String): Boolean {
        val regex = "^[\\w.+-]+@[\\w.-]+\\.[a-zA-Z]{2,}$"
        return isNotNullOrNA(email) && email.matches(regex.toRegex())
    }


    fun generateNewOTP(): String {
        val otp = ThreadLocalRandom.current().nextInt(1_000_000)  // Generates a number between 0 and 999,999
        return String.format("%06d", otp)    // Pads the number to 6 digits
    }
}