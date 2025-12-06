package com.homefirstindia.lnt.dto

import com.fasterxml.jackson.annotation.JsonProperty
import com.homefirst.utilities.dto.InteractionPoint
import com.homefirstindia.lnt.model.User
import com.homefirstindia.lnt.util.*
import jakarta.validation.constraints.Null

class UserAuthRequest() {

    var id = NA
    var emailId = NA
    var password = NA
    var oldPassword = NA
    var timestamp = NA
    val confirmPassword: String? = null
    var ipAddress = NA
    var requestUri = NA
    var sessionPasscode = NA
    var sourcePasscode = NA
    var captcha: List<InteractionPoint>? = null
    var minTabPress: Int = 0

    fun isMandatoryInformationPresent(): LocalResponse {

        val localResponse = LocalResponse()
            .setAction(Actions.FIX_RETRY.value)
            .setError(Errors.INVALID_DATA.value)

        return when {
            !emailId.isValidEmail() -> localResponse.apply { message = "Invalid email." }
            !BasicUtils.isValidPassword(password) -> localResponse.apply { message = "Password is required." }

            else -> {
                localResponse.apply {
                    isSuccess = true
                    message = AUTHORIZED
                    action = NA
                    error = NA
                }
            }
        }

    }
}


class MFile(
    val name: String,
    val path: String,
)

data class AuthResponse(
    var accessToken: String,
    var user: User?,
    var action: String?
)


data class ChangePasswordRequest(
    val email: String,
    val confirmPassword: String,
    val oldPassword: String,
    val newPassword: String
)

data class SetPassword(
    @JsonProperty("confirmPassword")
    val confirmPassword: String?,
    @JsonProperty("newPassword")
    val newPassword: String?
)


