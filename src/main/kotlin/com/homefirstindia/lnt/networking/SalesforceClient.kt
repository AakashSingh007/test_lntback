package com.homefirstindia.lnt.networking


import com.fasterxml.jackson.databind.ObjectMapper
import com.homefirstindia.lnt.manager.CredentialManager
import com.homefirstindia.lnt.manager.EnCredType
import com.homefirstindia.lnt.manager.EnPartnerName
import com.homefirstindia.lnt.model.Creds
import com.homefirstindia.lnt.security.AppProperty
import com.homefirstindia.lnt.util.*
import org.json.JSONArray
import org.json.JSONObject
import org.springframework.stereotype.Component
import java.net.URI
import java.net.URLEncoder
import java.net.http.HttpClient
import java.net.http.HttpClient.newHttpClient
import java.net.http.HttpResponse
import java.net.http.HttpRequest
import java.nio.charset.StandardCharsets

@Component
class SalesforceClient (
    private val cryptoUtils: CryptoUtils,
    private val credentialManager: CredentialManager,
    private val flagProperty: AppProperty
) {

    companion object {
        private const val GRANT_SERVICE = "/services/oauth2/token?grant_type=password"
        private const val REST_ENDPOINT = "/services/data"
        private const val APEX_REST_ENDPOINT = "/services/apexrest"
        private const val API_VERSION = "/v57.0"
        private const val MAX_RETRIES = 3

        private var _sfCredentials: Creds? = null
    }
    private val httpClient: HttpClient = HttpClient.newHttpClient()
    private var retryCount = 0
    private var baseUri: String? = null
    private var instanceUri: String? = null
    private var apexBaseUri: String? = null
    private var oauthHeader: String? = null
    private val prettyPrintHeaderKey = "X-PrettyPrint"
    private val prettyPrintHeaderValue = "1"

    private fun log(value: String) = println("SFConnection: $value")

    private fun getModifiedQuery(query: String) = URLEncoder.encode(query, StandardCharsets.UTF_8.toString())


    enum class EnSFObjects(val value: String) {
        LEGAL_N_TECHNICAL("/sobjects/L_T_Assignment__c/"),
        DOCUMENTS("/sobjects/L_T_Documents__c/"),
        CONTENT_VERSION("/sobjects/ContentVersion/"),
        CONTENT_DOCUMENT_LINK("/sobjects/ContentDocumentLink/"),
    }


    private fun getCredentials(): Creds? {
        return _sfCredentials ?: run {
            credentialManager.fetchCredentials(
                EnPartnerName.SALESFORCE,
                if (flagProperty.isSalesforceLive) EnCredType.PRODUCTION else EnCredType.FULL_COPY
            )?.also {
                _sfCredentials = it
            }
        }
    }


    private fun checkAuth() {
        if (baseUri == null || oauthHeader == null) authenticate()
    }

    fun authenticate() {

        val creds = getCredentials()

        val loginUrl = buildString {
            append(creds!!.apiUrl)
            append(GRANT_SERVICE)
            append("&client_id=").append(cryptoUtils.decryptAnyKey(creds.memberPasscode!!))
            append("&client_secret=").append(cryptoUtils.decryptAnyKey(creds.memberId!!))
            append("&username=").append(cryptoUtils.decryptAnyKey(creds.username!!))
            append("&password=").append(cryptoUtils.decryptAnyKey(creds.password!!))
        }

        val client = newHttpClient()

        val request = HttpRequest.newBuilder()
            .uri(URI.create(loginUrl))
            .header(CONTENT_TYPE, CONTENT_TYPE_APPLICATION_FORM_URLENCODED)
            .POST(HttpRequest.BodyPublishers.noBody())
            .build()

        val response = client.send(request, java.net.http.HttpResponse.BodyHandlers.ofString())

        require(response.statusCode() == 200) {
            "Auth failed with status ${response.statusCode()}: ${response.body()}"
        }

        val json = JSONObject(response.body())
        val token = json.getString("access_token")
        val instance = json.getString("instance_url")

        instanceUri = instance
        baseUri = "$instance$REST_ENDPOINT$API_VERSION"
        apexBaseUri = "$instance$APEX_REST_ENDPOINT"
        oauthHeader = "OAuth $token"

        log("Auth successful: instance=$instance")
    }

    fun getSfData(query: String): JSONObject? = executeWithRetry {
        val client = newHttpClient()
        val uri = URI.create("$baseUri/query?q=${getModifiedQuery(query)}")
        val request = HttpRequest.newBuilder()
            .uri(uri)
            .header(AUTHORIZATION, oauthHeader)
            .header(prettyPrintHeaderKey, prettyPrintHeaderValue)
            .GET()
            .build()

        log("getSfData - ${request.headers()}")

        log("getSfData - ${request.uri()}")

        val response = client.send(request, java.net.http.HttpResponse.BodyHandlers.ofString())

        log("getSfData - ${response.statusCode()}")

        log("getSfData - ${ObjectMapper().writeValueAsString(response.body())}" )

        JSONObject(response.body())
    }

    fun post(data: JSONObject, endpoint: String): JSONObject {
        checkAuth()

        val jsonResponse = JSONObject()
        val uri = URI.create("$baseUri$endpoint")

        val request = HttpRequest.newBuilder()
            .uri(uri)
            .header(AUTHORIZATION, oauthHeader ?: "")
            .header(prettyPrintHeaderKey, prettyPrintHeaderValue)
            .header(CONTENT_TYPE, CONTENT_TYPE_APPLICATION_JSON)
            .POST(HttpRequest.BodyPublishers.ofString(data.toString(1)))
            .build()

        log("POST - Request URI: ${request.uri()}")
        log("POST - Headers: ${request.headers()}")

        val response = httpClient.send(request, HttpResponse.BodyHandlers.ofString())
        val statusCode = response.statusCode()

        log("POST - Status code: ${response.body()}")

        when (statusCode) {
            200, 201 -> {
                retryCount = 0
                jsonResponse.put("success", true)
                jsonResponse.put("statusCode", statusCode)
                jsonResponse.put("body", response.body())
            }

            204 -> {
                retryCount = 0
                jsonResponse.put("success", true)
                jsonResponse.put("statusCode", statusCode)
                jsonResponse.put("body", NA)
            }

            401 -> {
                if (retryCount < MAX_RETRIES) {
                    log("POST - Unauthorized (401). Retrying... attempt #${retryCount + 1}")
                    baseUri = null
                    oauthHeader = null
                    retryCount++
                    authenticate()
                    return post(data, endpoint)
                } else {
                    jsonResponse.put("success", false)
                    jsonResponse.put("statusCode", statusCode)
                    jsonResponse.put("message", "Unauthorized after max retries")
                }
            }

            else -> {
                retryCount = 0
                jsonResponse.put("success", false)
                jsonResponse.put("statusCode", statusCode)

                try {
                    val errorArray = JSONArray(response.body())
                    val errorObj = errorArray.optJSONObject(0)
                    val errorCode = errorObj?.optString("errorCode", "Unknown") ?: "Unknown"
                    jsonResponse.put("message", errorCode)
                    log("POST - Error: $errorCode | Full: ${errorObj.toString()}")
                } catch (e: Exception) {
                    jsonResponse.put("message", "Error parsing response")
                    log("POST - Exception parsing error: ${e.message}")
                }
            }
        }

        return jsonResponse
    }


    fun patch(data: JSONObject, endpoint: String): JSONObject {
        checkAuth()

        val jsonResponse : JSONObject = JSONObject()
        val uri = URI.create("$baseUri$endpoint")

        log("PATCH - Request URL: $uri")

        val request = HttpRequest.newBuilder()
            .uri(uri)
            .method("PATCH", HttpRequest.BodyPublishers.ofString(data.toString(1)))
            .header(AUTHORIZATION, oauthHeader ?: "")
            .header(prettyPrintHeaderKey, prettyPrintHeaderValue)
            .header(CONTENT_TYPE, CONTENT_TYPE_APPLICATION_JSON)
            .build()

        val response = httpClient.send(request, HttpResponse.BodyHandlers.ofString())
        val statusCode = response.statusCode()

        log("PATCH - Status code: $statusCode")

        when (statusCode) {
            200, 204 -> {
                retryCount = 0
                jsonResponse.put("success", true)
                jsonResponse.put("statusCode", statusCode)
                jsonResponse.put("body", response.body())
            }

            401 -> {
                if (retryCount < MAX_RETRIES) {
                    log("PATCH - Unauthorized (401). Retrying... attempt #${retryCount + 1}")
                    baseUri = null
                    oauthHeader = null
                    retryCount++
                    authenticate()
                    return patch(data, endpoint)
                } else {
                    jsonResponse.put("success", false)
                    jsonResponse.put("statusCode", statusCode)
                    jsonResponse.put("message", "Unauthorized after max retries")
                }
            }

            else -> {
                retryCount = 0
                jsonResponse.put("success", false)
                jsonResponse.put("statusCode", statusCode)

                try {
                    val errorArray = JSONArray(response.body())
                    val errorObj = errorArray.optJSONObject(0)
                    val errorCode = errorObj?.optString("errorCode", "Unknown") ?: "Unknown"
                    log("PATCH - Error: $errorCode | Full: ${errorObj.toString()}")
                    jsonResponse.put("message", errorCode)
                } catch (e: Exception) {
                    log("PATCH - Failed to parse error: ${e.message}")
                    jsonResponse.put("message", "Error parsing response")
                }
            }
        }

        return jsonResponse
    }

    private inline fun <T> executeWithRetry(block: () -> T): T? {
        repeat(MAX_RETRIES) { attempt ->
            try {
                checkAuth()
                return block()
            } catch (e: Exception) {
                log("Attempt ${attempt + 1} failed: ${e.message}")
                baseUri = null
                oauthHeader = null
            }
        }
        return null
    }
}
