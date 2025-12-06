package com.homefirstindia.lnt.controller

import com.homefirstindia.lnt.dto.ChangePasswordRequest
import com.homefirstindia.lnt.dto.CommonRequest
import com.homefirstindia.lnt.dto.SetPassword
import com.homefirstindia.lnt.dto.UserAuthRequest
import com.homefirstindia.lnt.service.UserService
import com.homefirstindia.lnt.util.LoggerUtils
import com.homefirstindia.lnt.util.OneResponse
import org.json.JSONObject
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/v1/user")
class UserController(
    @Autowired val userService: UserService,
    @Autowired val oneResponse: OneResponse
) {


     private fun log(value: String) = LoggerUtils.log("v1/${this.javaClass.simpleName}.$value")
    private fun logMethod(value: String) = LoggerUtils.logMethodCall("/public/v1/$value")
    @PreAuthorize("isAuthenticated()")
    @PostMapping(
        "/setPassword",
        produces = [MediaType.APPLICATION_JSON_VALUE],
        consumes = [MediaType.APPLICATION_JSON_VALUE]
    )

    fun pcVerifyOTP(@RequestBody request: SetPassword): ResponseEntity<String>? {

        logMethod("pcVerifyOTP $request")

        return try {
            userService.setPassword(request)
        }catch (e: Exception){
            log("pcVerifyOTP - Error : ${e.message}")
            e.printStackTrace()
            oneResponse.defaultFailureResponse
        }
    }

    @PreAuthorize("isAuthenticated()")
    @PostMapping(
        "/changePassword",
        produces = [MediaType.APPLICATION_JSON_VALUE],
        consumes = [MediaType.APPLICATION_JSON_VALUE]
    )
    fun changePassword(@RequestBody changePasswordRequest: ChangePasswordRequest): ResponseEntity<String>? {

        logMethod("changePassword")

        return try {
            userService.changePassword(changePasswordRequest)
        } catch (e: Exception) {
            log("changePassword - Error : ${e.message}")
            e.printStackTrace()
            oneResponse.defaultFailureResponse
        }
    }

}