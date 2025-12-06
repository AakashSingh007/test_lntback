package com.homefirstindia.lnt.util

import com.homefirstindia.lnt.model.User
import com.homefirstindia.lnt.repository.BreachedRepository
import com.homefirstindia.lnt.security.AppProperty
import io.jsonwebtoken.Jwts
import io.jsonwebtoken.SignatureAlgorithm
import io.jsonwebtoken.security.Keys
import org.json.JSONObject
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder
import org.springframework.stereotype.Component
import java.security.Key
import java.security.MessageDigest
import java.util.*
import javax.crypto.Cipher
import javax.crypto.spec.SecretKeySpec

@Component
class CryptoUtils(
    private val appProperty: AppProperty,
    private val breachedRepository: BreachedRepository,
) {
    private  val ALGO = "AES"
    val REQUEST_RESPONSE_KEY = "f+YAgBHL6KYI7oIuVtj9RlsO9n99fq+dELhMgiI3orc="
    val AES_ECB_PKCS5Padding = "AES/ECB/PKCS5Padding"

    private val keyValue = byteArrayOf(
        'T'.code.toByte(),
        'T'.code.toByte(),
        '%'.code.toByte(),
        '*'.code.toByte(),
        '5'.code.toByte(),
        '7'.code.toByte(),
        'R'.code.toByte(),
        'S'.code.toByte(),
        'e'.code.toByte(),
        'y'.code.toByte(),
        'r'.code.toByte(),
        '*'.code.toByte(),
        '('.code.toByte(),
        '{'.code.toByte(),
        '}'.code.toByte(),
        'h'.code.toByte()
    )

    fun generateToken(user: User): String {
        val now = Date()
        val exp = Date(now.time + appProperty.expiration)

        val claims = mutableMapOf<String, Any>(
            "sub" to user.emailId!!,
            "jti" to user.id!!,
            "iat" to now.time / 1000,
            "Roles" to user.roles
        )

        val keys = Keys.hmacShaKeyFor(appProperty.jwtSecretKey.toByteArray())

        return Jwts
            .builder()
            .setClaims(claims)
            .signWith(keys, SignatureAlgorithm.HS512)
            .setExpiration(exp)
            .compact()
    }


    fun encryptAesEcb(plainText: String, key: String = REQUEST_RESPONSE_KEY): String? {

        return try {
            val cipher = Cipher.getInstance(AES_ECB_PKCS5Padding)
            cipher.init(Cipher.ENCRYPT_MODE, SecretKeySpec(Base64.getDecoder().decode(key), "AES"))
            return Base64.getEncoder().encodeToString(cipher.doFinal(plainText.toByteArray()))
        } catch (e : Exception) {
            LoggerUtils.log("encrypt - error while encrypting: $plainText")
            null
        }

    }

    fun decryptAesEcb(encryptedData: String, key: String = REQUEST_RESPONSE_KEY): String? {

        return try {
            val cipher = Cipher.getInstance(AES_ECB_PKCS5Padding)
            cipher.init(Cipher.DECRYPT_MODE, SecretKeySpec(Base64.getDecoder().decode(key), "AES"))
            String(cipher.doFinal(Base64.getDecoder().decode(encryptedData)))
        } catch (e : Exception) {
            LoggerUtils.log("decrypt - error while decrypting: $encryptedData")
            null
        }

    }

    fun decryptRequest(encryptedRequest: String): String? {

        val jsonObject = JSONObject(encryptedRequest)
        val encryptedData = jsonObject.optString("data")
            ?: throw IllegalArgumentException("No 'data' field present")

        return decryptAesEcb(encryptedData)

    }

    fun getPassCredential(data: String): String {
        val decoded = String(Base64.getDecoder().decode(data))
        return decoded.replace(appProperty.salt, "").trim()
    }


    fun isBreachedPassword(cPassword: String?): Boolean {
        val password = breachedRepository.findEncryptedPasswords()
        return password.contains(cPassword)
    }

    fun getSHA512Hash(plainText: String, extraPadding: String = appProperty.mamasSpaghetti): String {
        val input = plainText + extraPadding
        return sha512HexNative(input)
    }

    fun sha512HexNative(input: String): String {
        val digest = MessageDigest.getInstance("SHA-512")
        val hashBytes = digest.digest(input.toByteArray())
        return hashBytes.joinToString("") { "%02x".format(it) }
    }

    fun decryptAnyKey(encryptedData: String): String? {
        return runCatching {
            val key: Key = generateKey()
            val cipher = Cipher.getInstance(ALGO)
            cipher.init(Cipher.DECRYPT_MODE, key)
            val decodedBytes = Base64.getDecoder().decode(encryptedData)
            val decryptedBytes = cipher.doFinal(decodedBytes)
            String(decryptedBytes)
        }.onFailure {
            LoggerUtils.log("decrypt - error while decrypting: $encryptedData | reason: ${it.message}")
        }.getOrNull()
    }

    private fun generateKey(): Key {
        return SecretKeySpec(keyValue, ALGO)
    }

    fun encryptAnyKey(str: String): String {
        val key: Key = generateKey()
        val c = Cipher.getInstance(ALGO)
        c.init(Cipher.ENCRYPT_MODE, key)
        val encVal = c.doFinal(str.toByteArray())
        return Base64.getEncoder().encodeToString(encVal)
    }

    fun bEncrypt(value: String?): String {
        return BCryptPasswordEncoder(10).encode(value)
    }

    fun bCryptMatches(rawPassword: String?, encodedPassword: String?): Boolean {
        if (rawPassword == null || encodedPassword == null) return false
        return BCryptPasswordEncoder().matches(rawPassword, encodedPassword)
    }
}