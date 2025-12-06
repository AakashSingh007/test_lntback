/*
package com.homefirstindia.lnt.service

import com.fasterxml.jackson.databind.ObjectMapper
import com.homefirstindia.lnt.manager.SfManager
import com.homefirstindia.lnt.model.User
import com.homefirstindia.lnt.repository.UserRepository
import com.homefirstindia.lnt.security.EmailService
import com.homefirstindia.lnt.util.CryptoUtils
import com.homefirstindia.lnt.util.OneResponse
import io.mockk.MockKAnnotations
import io.mockk.every
import io.mockk.impl.annotations.MockK
import org.json.JSONObject
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity

class SFServiceTest {

   @MockK lateinit var sfManager: SfManager
    @MockK lateinit var objectMapper: ObjectMapper
    @MockK lateinit var userRepository: UserRepository
    @MockK lateinit var emailService: EmailService
    @MockK lateinit var oneResponse: OneResponse
    @MockK lateinit var cryptoUtils: CryptoUtils

    @MockK lateinit var sfService: SFService
    @MockK lateinit var eUser: User

    @BeforeEach
    fun setUp() {
        MockKAnnotations.init(this, relaxed = true)

        sfService = SFService(
            sfManager,
            objectMapper,
            userRepository,
            emailService,
            oneResponse,
            cryptoUtils
        )

    }
    fun buildRequestJson(): JSONObject {
        return JSONObject()
            .put("emailId", "test@vendor.com")
            .put("vendorId", "VND1234")
    }

    fun buildUser(): User {
        return User().apply {
            emailId = "test@vendor.com"
            vendorId = "VND1234"
            stage = "Stage 4 - Approved Vendor for Implement"
        }
    }
    @Test
    fun `should return failure when email or vendorId is invalid`() {
        val reqJson = buildRequestJson().put("emailId", "invalid-email")
        val user = buildUser().apply { emailId = "invalid-email" }

        every { objectMapper.readValue(any<String>(), User::class.java) } returns user
        every { oneResponse.getFailureResponse(any()) } returns ResponseEntity.badRequest().body("Invalid")

        val response = sfService.register(reqJson)

        assertEquals(HttpStatus.BAD_REQUEST, response.statusCode)
        assertEquals("Invalid", response.body)
    }

    @Test
    fun `should return success if user already exists and is onboarded`() {
        val reqJson = buildRequestJson()
        val user = buildUser()
        val existingUser = buildUser().apply { isFirstTimeLogin = false }

        every { objectMapper.readValue(any<String>(), User::class.java) } returns user
        every { userRepository.findByEmailIdAndVendorId(any(), any()) } returns existingUser
        every { oneResponse.getSuccessResponse(any()) } returns ResponseEntity.ok("Already onboarded")

        val response = sfService.register(reqJson)

        assertEquals(HttpStatus.OK, response.statusCode)
        assertEquals("Already onboarded", response.body)
    }
    @Test
    fun `should return failure if vendor not found in Salesforce`() {
        val reqJson = buildRequestJson()
        val user = buildUser()

        every { objectMapper.readValue(any<String>(), User::class.java) } returns user
        every { userRepository.findByEmailIdAndVendorId(any(), any()) } returns null
        every { sfManager.findVenderByEmailAndVendorId(any(), any()) } returns null
        every { oneResponse.getFailureResponse(any()) } returns ResponseEntity.status(404).body("Vendor not found")

        val response = sfService.register(reqJson)

        assertEquals(HttpStatus.NOT_FOUND, response.statusCode)
        assertEquals("Vendor not found", response.body)
    }
    @Test
    fun `should return failure if vendor is in declined stage`() {
        val reqJson = buildRequestJson()
        val user = buildUser()
        val sfUser = buildUser().apply { stage = "DECLINED" }

        every { objectMapper.readValue(any<String>(), User::class.java) } returns user
        every { userRepository.findByEmailIdAndVendorId(any(), any()) } returns null
        every { sfManager.findVenderByEmailAndVendorId(any(), any()) } returns sfUser
        every { oneResponse.getFailureResponse(any()) } returns ResponseEntity.status(403).body("Declined")

        val response = sfService.register(reqJson)

        assertEquals(HttpStatus.FORBIDDEN, response.statusCode)
        assertEquals("Declined", response.body)
    }

    @Test
    fun `should register new user successfully`() {
        val reqJson = buildRequestJson()
        val user = buildUser()
        val sfUser = buildUser().apply { stage = "Stage 4 - Approved Vendor for Implement" }

        every { objectMapper.readValue(any<String>(), User::class.java) } returns user
        every { userRepository.findByEmailIdAndVendorId(any(), any()) } returns null
        every { sfManager.findVenderByEmailAndVendorId(any(), any()) } returns sfUser
        every { oneResponse.getSuccessResponse(any()) } returns ResponseEntity.ok("Success")
        every { sfService.updatePasswordAndSendEmail(user) } returns Unit

        val response = sfService.register(reqJson)

        println("response:${JSONObject(response)}")
        assertEquals(HttpStatus.OK, response.statusCode)
        assertEquals("Success", response.body)
    }

    @Test
    fun `should update password and return success if existing user is first time login`() {
        val reqJson = buildRequestJson()
        val user = buildUser()
        val eUser = buildUser().apply {
            isFirstTimeLogin = true
        }

        every { objectMapper.readValue(any<String>(), User::class.java) } returns user
        every { userRepository.findByEmailIdAndVendorId(user.emailId, user.vendorId) } returns eUser
        every { sfService.updatePasswordAndSendEmail(eUser) } returns Unit
        every { oneResponse.getSuccessResponse(any()) } returns ResponseEntity.ok("Registration successful. Please check your email for login credentials.")

        val response = sfService.register(reqJson)

        assertEquals(HttpStatus.OK, response.statusCode)
        assertEquals("Registration successful. Please check your email for login credentials.", response.body)
    }





}*/
