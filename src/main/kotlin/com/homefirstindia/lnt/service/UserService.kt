package com.homefirstindia.lnt.service

import com.homefirstindia.lnt.dto.AuthResponse
import com.homefirstindia.lnt.dto.ChangePasswordRequest
import com.homefirstindia.lnt.dto.SetPassword
import com.homefirstindia.lnt.dto.UserAuthRequest
import com.homefirstindia.lnt.repository.UserRepository
import com.homefirstindia.lnt.security.ContextProvider
import com.homefirstindia.lnt.util.*
import com.homefirstindia.lnt.util.DateTimeUtil.getDateTimeByAddingDays
import org.json.JSONObject
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.http.ResponseEntity
import org.springframework.stereotype.Service


@Service
class UserService(
    @Autowired val contextProvider: ContextProvider,
    @Autowired val oneResponse: OneResponse,
    @Autowired val cryptoUtils: CryptoUtils,
    @Autowired val userRepository: UserRepository
) {

    @Throws(Exception::class)
    fun setPassword(request: SetPassword): ResponseEntity<String>? {

        val user = contextProvider.getLoggedInUser() ?:
        return oneResponse.accessDeniedResponse

        if (!BasicUtils.isValidPassword(cryptoUtils.getPassCredential(request.newPassword!!))) {
            return oneResponse
                .getFailureResponse(
                    LocalResponse().setMessage("Password should be at least 8 character long.")
                        .setError(Errors.INVALID_DATA.value).setAction(Actions.FIX_RETRY.value).toJson()
                )
        }

        user.passwordDateTime = getDateTimeByAddingDays(
            PASSWORD_EXPIRE_DAY_COUNT,
            DateTimeUtil.DateTimeFormat.yyyy_MM_dd_HH_mm_ss,
            DateTimeUtil.DateTimeZone.IST
        )

        user.password = cryptoUtils.bEncrypt(cryptoUtils.getPassCredential(request.newPassword))
        user.updateDatetime = DateTimeUtil.getCurrentDateTimeInIST()

        if (user.isFirstTimeLogin) {
            user.isFirstTimeLogin = false

            userRepository.save(user)

            val accessToken =
                cryptoUtils.generateToken(user)

            val authUser = AuthResponse(accessToken, user.hideInfo(), Actions.CONTINUE.value)
            return oneResponse.getSuccessResponse(JSONObject().put(MESSAGE,authUser))
        }

        userRepository.save(user)

        return oneResponse.getSuccessResponse(
            LocalResponse().setMessage("Password Reset Successfully")
                .setAction(Actions.DO_LOGIN.value).setStatus(true).toJson()
        )
    }

    fun changePassword(changePasswordRequest: ChangePasswordRequest): ResponseEntity<String> {
        LoggerUtils.log("UserService.changePassword")

        val user = userRepository.findByEmailId(changePasswordRequest.email).orElse(null)
            ?: return oneResponse.getFailureResponse(
                LocalResponse()
                    .setMessage("User not found.")
                    .setError(Errors.RESOURCE_NOT_FOUND.value)
                    .setAction(Actions.CANCEL.value)
                    .toJson()
            )

        val isMatch = cryptoUtils.bCryptMatches(changePasswordRequest.oldPassword, user.password)

        if (!isMatch) {
            return oneResponse.getFailureResponse(
                LocalResponse()
                    .setMessage("Old password does not match.")
                    .setError(Errors.INVALID_CREDENTIALS.value)
                    .setAction(Actions.FIX_RETRY.value)
                    .toJson()
            )
        }

        // ✅ New password cannot be the same as current password
        val isSameAsCurrent = cryptoUtils.bCryptMatches(changePasswordRequest.newPassword, user.password)
        if (isSameAsCurrent) {
            return oneResponse.getFailureResponse(
                LocalResponse()
                    .setMessage("New password cannot be the same as the current password.")
                    .setError(Errors.INVALID_CREDENTIALS.value)
                    .setAction(Actions.FIX_RETRY.value)
                    .toJson()
            )
        }

        // Update new password
        user.password = cryptoUtils.bEncrypt(changePasswordRequest.newPassword)
        user.updateDatetime = DateTimeUtil.getCurrentDateTimeInIST()
        userRepository.save(user)

        return oneResponse.getSuccessResponse(
            LocalResponse()
                .setStatus(true)
                .setMessage("Password changed successfully.")
                .toJson()
        )
    }


}