package com.homefirstindia.lnt.util

import com.homefirstindia.lnt.util.BasicUtils.isNotNullOrNA
import org.json.JSONObject
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.stereotype.Component

@Component
class OneResponse(
    private val cryptoUtils: CryptoUtils,
) {
    private fun buildResponse(code: Int, body: String): ResponseEntity<String> =
        ResponseEntity.status(code).contentType(MediaType.APPLICATION_JSON).body(body)

    private fun encryptedBody(json: String): String =
        JSONObject().put(ENCRYPT_DECRYPT_REQUEST_KEY, cryptoUtils.encryptAesEcb(json)).toString()

    private fun localResponse(
        message: String,
        error: Errors,
        action: Actions,
        status: Boolean = false,
    ): String = LocalResponse()
        .setStatus(status)
        .setMessage(message)
        .setError(error.value)
        .setAction(action.value)
        .toJson()
        .toString()

    fun getSuccessResponse(successResponse: JSONObject): ResponseEntity<String> =
        ResponseEntity.status(200).body(successResponse.toString())

    fun getEncryptedSuccessResponse(successResponse: JSONObject): ResponseEntity<String> =
        buildResponse(200, encryptedBody(successResponse.toString()))

    fun getFailureResponse(failureResponse: JSONObject): ResponseEntity<String> =
        buildResponse(201, failureResponse.toString())

    fun getEncryptedFailureResponse(failureResponse: JSONObject): ResponseEntity<String> =
        buildResponse(201, encryptedBody(failureResponse.toString()))

    fun operationFailedResponse(message: String = DEFAULT_ERROR_MESSAGE): ResponseEntity<String> =
        buildResponse(201, localResponse(message, Errors.OPERATION_FAILED, Actions.RETRY))

    fun encryptedOperationFailedResponse(message: String = DEFAULT_ERROR_MESSAGE): ResponseEntity<String> =
        buildResponse(201, encryptedBody(localResponse(message, Errors.OPERATION_FAILED, Actions.RETRY)))

    val accessDeniedResponse: ResponseEntity<String>
        get() = buildResponse(
            401,
            localResponse("Authentication failed.", Errors.UNAUTHORIZED_ACCESS, Actions.AUTHENTICATE_AGAIN)
        )

    fun encryptedAccessDeniedResponse(): ResponseEntity<String> =
        buildResponse(
            401,
            encryptedBody(
                localResponse(
                    "Authentication failed.",
                    Errors.UNAUTHORIZED_ACCESS,
                    Actions.AUTHENTICATE_AGAIN
                )
            )
        )

    val defaultFailureResponse: ResponseEntity<String>
        get() = buildResponse(500, LocalResponse().toJson().toString())

    fun simpleResponse(code: Int, response: String?): ResponseEntity<String> =
        ResponseEntity.status(code).body(response)

    fun invalidData(message: String = "Invalid data."): ResponseEntity<String> =
        buildResponse(201, localResponse(message, Errors.INVALID_DATA, Actions.FIX_RETRY))

    fun encryptInvalidData(message: String = "Invalid data.", shouldEncrypt: Boolean = true): ResponseEntity<String> {
        val response = localResponse(message, Errors.INVALID_DATA, Actions.FIX_RETRY)
        return buildResponse(201, if (shouldEncrypt) encryptedBody(response) else response)
    }

    fun resourceNotFound(message: String = "Resource not found."): ResponseEntity<String> =
        buildResponse(201, localResponse(message, Errors.RESOURCE_NOT_FOUND, Actions.CANCEL))

    fun encryptResourceNotFound(
        message: String = "Resource not found.",
        shouldEncrypt: Boolean = true,
    ): ResponseEntity<String> {
        val response = localResponse(message, Errors.RESOURCE_NOT_FOUND, Actions.CANCEL)
        return buildResponse(201, if (shouldEncrypt) encryptedBody(response) else response)
    }

    fun duplicateRecord(message: String = "Duplicate record."): ResponseEntity<String> =
        buildResponse(201, localResponse(message, Errors.DUPLICATE_RECORD, Actions.CANCEL))

    fun invalidCredentials(message: String = "Invalid username or password."): ResponseEntity<String> =
        buildResponse(201, localResponse(message, Errors.INVALID_CREDENTIALS, Actions.FIX_RETRY))

    fun decryptInvalidCredentials(
        message: String = "Invalid credentials.",
        shouldEncrypt: Boolean = true,
    ): ResponseEntity<String> {
        val response = localResponse(message, Errors.INVALID_CREDENTIALS, Actions.FIX_RETRY)
        return buildResponse(201, if (shouldEncrypt) encryptedBody(response) else response)
    }
}


class LocalResponse() {

    var isSuccess = false
    var message: String = DEFAULT_ERROR_MESSAGE
    var error: String = NA
    var action: String = NA
    var response: String = NA

    constructor(json: JSONObject?) : this() {
        json ?: return
        isSuccess = json.optBoolean(SUCCESS, false)
        message = json.optString(MESSAGE, NA)
        error = json.optString(ERROR, NA)
        action = json.optString(ACTION, NA)
    }

    fun setStatus(status: Boolean): LocalResponse {
        isSuccess = status
        return this
    }

    fun setMessage(message: String): LocalResponse {
        this.message = message
        return this
    }

    fun setError(error: String): LocalResponse {
        this.error = error
        return this
    }

    fun setAction(action: String): LocalResponse {
        this.action = action
        return this
    }

    fun toJson(): JSONObject {
        val jsonObject = JSONObject()
        try {
            jsonObject.put(STATUS, if (isSuccess) SUCCESS else FAILURE)
            jsonObject.put(MESSAGE, message)
            jsonObject.put(ERROR, error)
            jsonObject.put(ACTION, action)
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return jsonObject
    }

    fun getErrorMessage(): String {
        message = if (isNotNullOrNA(response) && response.startsWith("{")) {
            val entityResponse = JSONObject(response)
            if (!entityResponse.isEmpty) {
                entityResponse.optString(MESSAGE, DEFAULT_ERROR_MESSAGE)
            } else DEFAULT_ERROR_MESSAGE
        } else {
            DEFAULT_ERROR_MESSAGE
        }
        return message
    }
}

class LocalHTTPResponse(
    var statusCode: Int = 0,
    var stringEntity: String? = null,
    var isSuccess: Boolean = false,
    var message: String? = null,
    var errorMessage: String? = null
)

