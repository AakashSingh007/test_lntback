package com.homefirstindia.lnt.networking

import com.fasterxml.jackson.databind.ObjectMapper
import com.homefirstindia.lnt.util.Errors
import com.homefirstindia.lnt.util.LocalHTTPResponse
import com.homefirstindia.lnt.util.LoggerUtils
import com.homefirstindia.lnt.util.NA
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Component
import java.util.concurrent.TimeUnit

@Component
class CommonNetworkingClient(
    @Autowired private val objectMapper: ObjectMapper
) {

    companion object {
        private const val TIMEOUT = 480L
        private val client: OkHttpClient = OkHttpClient.Builder()
            .connectTimeout(TIMEOUT, TimeUnit.SECONDS)
            .writeTimeout(TIMEOUT, TimeUnit.SECONDS)
            .readTimeout(TIMEOUT, TimeUnit.SECONDS)
            .build()
    }

    enum class HttpMethods { GET, POST }

    private fun log(value: String) = LoggerUtils.log("v1/${this.javaClass.simpleName}.$value")
    private fun printLog(value: String) = LoggerUtils.printLog("v1/${this.javaClass.simpleName}.$value")

    inner class NewRequest {
        private val requestBuilder = Request.Builder()

        fun getCall(url: String): NewRequest = apply {
            requestBuilder.method(HttpMethods.GET.name, null)
            requestBuilder.url(url)
        }

        fun postCall(url: String, requestJson: JSONObject): NewRequest = apply {
            val mediaType = "application/json".toMediaTypeOrNull()
            val body = requestJson.toString().toRequestBody(mediaType)
            requestBuilder.method(HttpMethods.POST.name, body)
            requestBuilder.url(url)
        }

        fun postFormDataCall(url: String, requestBody: RequestBody): NewRequest = apply {
            requestBuilder.url(url)
                .addHeader("Content-Type", "multipart/form-data")
                .post(requestBody)
        }

        fun urlEncodedCall(url: String, bodyString: String): NewRequest = apply {
            val mediaType = "application/x-www-form-urlencoded".toMediaTypeOrNull()
            val body = bodyString.toRequestBody(mediaType)
            requestBuilder.method(HttpMethods.POST.name, body)
                .url(url)
                .addHeader("Content-Type", "application/x-www-form-urlencoded")
        }

        fun addHeader(key: String, value: String?): NewRequest = apply {
            requestBuilder.addHeader(key, value ?: NA)
        }

        fun send(): LocalHTTPResponse {
            val request = requestBuilder.build()

            printLog("send - Request URL: ${request.url}")
            printLog("send - Request Headers: ${objectMapper.writeValueAsString(request.headers)}")
            printLog("send - Request Body: ${request.body}")

            client.newCall(request).execute().use { res ->
                val responseBody = res.body?.string() ?: ""
                printLog("send - Response Code: ${res.code}")
                printLog("send - Response Body: $responseBody")

                return LocalHTTPResponse().apply {
                    statusCode = res.code
                    stringEntity = responseBody
                    isSuccess = res.isSuccessful

                    if (!isSuccess) {
                        errorMessage = when (res.code) {
                            401 -> Errors.UNAUTHORIZED_ACCESS.value
                            else -> responseBody
                        }
                    }
                }
            }
        }
    }
}
