package com.homefirstindia.lnt.controller

import com.homefirstindia.lnt.service.SFService
import com.homefirstindia.lnt.util.LoggerUtils
import com.homefirstindia.lnt.util.OneResponse
import org.json.JSONObject
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/v1/sf")
class SFController(
    private val oneResponse: OneResponse,
    private val sfService: SFService,
) {

    private fun logMethod(value: String) = LoggerUtils.logMethodCall("/v1/sf/$value")
    private fun log(value: String) = LoggerUtils.log("v1/${this.javaClass.simpleName}.$value")

    @PostMapping("/register")
    fun register(@RequestBody body: String): ResponseEntity<*> {
        logMethod("register")
        LoggerUtils.logBody(body)

        return try {
            sfService.register(JSONObject(body))
        } catch (e: Exception) {
            LoggerUtils.log("Error while register: ${e.message}")
            e.printStackTrace()
            oneResponse.defaultFailureResponse
        }
    }



}