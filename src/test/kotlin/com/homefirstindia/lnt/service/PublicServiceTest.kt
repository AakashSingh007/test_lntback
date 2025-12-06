/*
package com.homefirstindia.lnt.service

import com.fasterxml.jackson.databind.ObjectMapper
import com.homefirstindia.captcha.captchaService.CaptchaVerifier
import com.homefirstindia.lnt.dto.CommonRequest
import com.homefirstindia.lnt.dto.UserAuthRequest
import com.homefirstindia.lnt.dto.UserDTO
import com.homefirstindia.lnt.model.Creds
import com.homefirstindia.lnt.model.OtpAuth
import com.homefirstindia.lnt.model.User
import com.homefirstindia.lnt.networking.SalesforceClient
import com.homefirstindia.lnt.repository.BreachedRepository
import com.homefirstindia.lnt.repository.CredentialRepository
import com.homefirstindia.lnt.repository.OtpAuthRepository
import com.homefirstindia.lnt.repository.UserRepository
import com.homefirstindia.lnt.security.AppProperty
import com.homefirstindia.lnt.security.EmailService
import com.homefirstindia.lnt.util.*
import com.homefirstindia.lnt.util.DateTimeUtil.getDateTimeByAddingDays
import io.mockk.*
import io.mockk.impl.annotations.MockK
import io.mockk.junit5.MockKExtension
import jakarta.servlet.http.HttpServletRequest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.authentication.AuthenticationManager
import org.springframework.security.authentication.BadCredentialsException
import org.springframework.security.authentication.DisabledException
import java.time.LocalDateTime.now
import java.time.ZoneId
import java.time.ZonedDateTime
import java.util.*

@ExtendWith(MockKExtension::class)
class PublicServiceTest {

    @MockK lateinit var cryptoUtils: CryptoUtils
    @MockK lateinit var basicUtils: BasicUtils
    @MockK lateinit var dateTimeUtil: DateTimeUtil
    @MockK lateinit var oneResponse: OneResponse
    @MockK lateinit var authenticationManager: AuthenticationManager
    @MockK lateinit var userRepository: UserRepository
    @MockK lateinit var objectMapper: ObjectMapper
    @MockK lateinit var credentialRepository: CredentialRepository
    @MockK lateinit var requestDetails: RequestDetails
    @MockK lateinit var breachedRepository: BreachedRepository
    @MockK lateinit var otpAuthRepository: OtpAuthRepository
    @MockK lateinit var appProperty: AppProperty
    @MockK lateinit var salesforceClient: SalesforceClient
    @MockK lateinit var emailService: EmailService
    @MockK lateinit var localResponse: LocalResponse
    @MockK lateinit var captchaVerifier: CaptchaVerifier
    private lateinit var publicService: PublicService

    private lateinit var eUser: User

    @BeforeEach
    fun setUp() {
        MockKAnnotations.init(this, relaxUnitFun = true)

        // Mock appProperty.salt BEFORE using it in CryptoUtils
        every { appProperty.salt } returns "MOCK_SALT"
        every { appProperty.mamasSpaghetti } returns "MOCK_SALT"

        // Inject mocked appProperty + breachedRepo
        cryptoUtils = spyk(CryptoUtils(appProperty, breachedRepository))

        // Init PublicService with all mocks
        publicService = spyk(
            PublicService(
                cryptoUtils,
                oneResponse,
                authenticationManager,
                userRepository,
                objectMapper,
                credentialRepository,
                requestDetails,
                otpAuthRepository,
                emailService,
                captchaVerifier
            )
        )

        // Setup eUser data
        eUser = User().apply {
            id = UUID.randomUUID().toString()
            emailId = "testuser@example.com"
            password = "securePassword123!"
            fullName = "John Doe"
            vendorId = "VENDOR12345"
            stage = "REGISTERED"
            failedAttempts = 0
            isFirstTimeLogin = true
            lpUpdateDatetime = "2025-06-18T10:00:00"
            loginDateTime = "2025-06-18T10:05:00"
            enable = true
            tokenJwt = "dummy.jwt.token.value"
            refreshToken = "dummyRefreshToken123"
            refreshTokenExpireDatetime = "2025-06-25 00:00:00"
        }

        // Mock LocalResponse
        localResponse = LocalResponse().apply {
            isSuccess = true
            message = "successfully"
        }
    }

    @Test
    fun `when login Successful`(){
        val userAuthRequest = mockk<UserAuthRequest>()
        val httpRequest = mockk<HttpServletRequest>()
        val userDTO = mockk<UserDTO>()
        val responseEntity = mockk<ResponseEntity<String>>()

        every { userAuthRequest.emailId } returns eUser.emailId!!
        every { userAuthRequest.password } returns eUser.password!!
        every { userAuthRequest.isMandatoryInformationPresent() } returns localResponse

        every { userRepository.findByEmailId(any()) } returns Optional.of(eUser)
        every { cryptoUtils.getPassCredential(any()) } returns "encryptedPassword"
        every { cryptoUtils.isBreachedPassword("encryptedPassword") } returns false
        every { cryptoUtils.generateToken(eUser) } returns "JWT_TOKEN"
        every { objectMapper.writeValueAsString(any()) } returns "{}"
        every { objectMapper.readValue("{}", UserDTO::class.java) } returns userDTO
        every { oneResponse.getEncryptedSuccessResponse(any()) } returns responseEntity
        every { requestDetails.addLoginInfo(any(), any(), any()) } returns true

        every { authenticationManager.authenticate(any()) } returns mockk {
            every { isAuthenticated } returns true
        }
        every { userRepository.save(eUser) } returns eUser
        every { cryptoUtils.isBreachedPassword(any()) } returns true


        val result = publicService.login(userAuthRequest, httpRequest)

        assertEquals(responseEntity, result)

        verify {
            oneResponse.getEncryptedSuccessResponse(any())
        }
    }

    @Test
    fun `when input parameters are invalid`() {
        val userAuthRequest = mockk<UserAuthRequest>()
        val httpRequest = mockk<HttpServletRequest>()
        val responseEntity = mockk<ResponseEntity<String>>()

        every { userAuthRequest.emailId } returns eUser.emailId!!
        every { userAuthRequest.password } returns eUser.password!!
        every { userAuthRequest.isMandatoryInformationPresent() } returns localResponse.apply {
            isSuccess = false
        }


        every { oneResponse.getEncryptedFailureResponse(any()) } returns responseEntity

        val result = publicService.login(userAuthRequest, httpRequest)

        assertEquals(responseEntity, result)

        verify {
            oneResponse.getEncryptedFailureResponse(any())
        }
    }

    @Test
    fun `when email is not present in DB`() {
        val userAuthRequest = mockk<UserAuthRequest>()
        val httpRequest = mockk<HttpServletRequest>()
        val responseEntity = mockk<ResponseEntity<String>>()

        every { userAuthRequest.emailId } returns eUser.emailId!!
        every { userAuthRequest.password } returns eUser.password!!
        every { userAuthRequest.isMandatoryInformationPresent() } returns localResponse
        every { userRepository.findByEmailId(any()) } returns Optional.empty()

        every { oneResponse.encryptResourceNotFound(any()) } returns responseEntity

        val result = publicService.login(userAuthRequest, httpRequest)

        assertEquals(responseEntity, result)

        verify {
            oneResponse.encryptResourceNotFound(any())
        }
    }

    @Test
    fun `when password is expired`() {
        val userAuthRequest = mockk<UserAuthRequest>()
        val httpRequest = mockk<HttpServletRequest>()
        val responseEntity = mockk<ResponseEntity<String>>()

        eUser.passwordDateTime = "2025-06-01 00:00:00"

        every { userAuthRequest.emailId } returns eUser.emailId!!
        every { userAuthRequest.password } returns eUser.password!!
        every { userAuthRequest.isMandatoryInformationPresent() } returns localResponse
        every { userRepository.findByEmailId(any()) } returns Optional.of(eUser)

        every { oneResponse.getEncryptedFailureResponse(any()) } returns responseEntity

        val result = publicService.login(userAuthRequest, httpRequest)

        assertEquals(responseEntity, result)

        verify {
            oneResponse.getEncryptedFailureResponse(any())
        }
    }

    @Test
    fun `when login fails`(){
        val userAuthRequest = mockk<UserAuthRequest>()
        val httpRequest = mockk<HttpServletRequest>()
        val userDTO = mockk<UserDTO>()
        val responseEntity = mockk<ResponseEntity<String>>()

        every { userAuthRequest.emailId } returns eUser.emailId!!
        every { userAuthRequest.password } returns eUser.password!!
        every { userAuthRequest.isMandatoryInformationPresent() } returns localResponse

        every { userRepository.findByEmailId(any()) } returns Optional.of(eUser)
        every { cryptoUtils.getPassCredential(any()) } returns "encryptedPassword"
        every { cryptoUtils.isBreachedPassword("encryptedPassword") } returns false
        every { cryptoUtils.generateToken(eUser) } returns "JWT_TOKEN"
        every { objectMapper.writeValueAsString(any()) } returns "{}"
        every { objectMapper.readValue("{}", UserDTO::class.java) } returns userDTO
        every { oneResponse.getEncryptedSuccessResponse(any()) } returns responseEntity
        every { requestDetails.addLoginInfo(any(), any(), any()) } returns true

        every { authenticationManager.authenticate(any()) } returns mockk {
            every { isAuthenticated } returns false
        }
        every { oneResponse.decryptInvalidCredentials(any()) } returns responseEntity


        val result = publicService.login(userAuthRequest, httpRequest)

        assertEquals(responseEntity, result)

        verify {
            oneResponse.decryptInvalidCredentials(any())
        }
    }

    @Test
    fun `should handle BadCredentialsException and update failedAttempts`() {
        val userAuthRequest = mockk<UserAuthRequest>()
        val httpRequest = mockk<HttpServletRequest>()
        val responseEntity = mockk<ResponseEntity<String>>()

        // Mock input
        every { userAuthRequest.emailId } returns eUser.emailId!!
        every { userAuthRequest.password } returns eUser.password!!
        every { userAuthRequest.isMandatoryInformationPresent() } returns LocalResponse().apply {
            isSuccess = true
        }

        // Mock repo & crypto
        every { userRepository.findByEmailId(any()) } returns Optional.of(eUser)
        every { cryptoUtils.getPassCredential(any()) } returns "encryptedPassword"

        every { userRepository.save(any()) } returns eUser

        // Force exception
        every {
            authenticationManager.authenticate(any())
        } throws BadCredentialsException("Invalid credentials")

        // login info + response
        every { requestDetails.addLoginInfo(any(), any(), any()) } returns true
        every { oneResponse.decryptInvalidCredentials(any()) } returns responseEntity

        val result = publicService.login(userAuthRequest, httpRequest)

        assertEquals(responseEntity, result)

        verify {
            userRepository.save(match { it.failedAttempts == 1 }) // assuming it's 0 initially
            requestDetails.addLoginInfo(any(), any(), true)
            oneResponse.decryptInvalidCredentials(any())
        }
    }

    @Test
    fun `should lock account for 30 minutes after 3 failed attempts`() {
        val userAuthRequest = mockk<UserAuthRequest>()
        val httpRequest = mockk<HttpServletRequest>()
        val responseEntity = mockk<ResponseEntity<String>>()
        val user = spyk(User().apply {
            emailId = "user@example.com"
            passwordDateTime = "2030-01-01 00:00:00"
            lockedTillDatetime = null
        })

        // Simulate user already failed 2 times
        eUser.failedAttempts = 3

        every { userAuthRequest.emailId } returns eUser.emailId!!
        every { userAuthRequest.password } returns "wrongPassword"
        every { userAuthRequest.isMandatoryInformationPresent() } returns LocalResponse().apply {
            isSuccess = true
        }

        every { userRepository.findByEmailId(any()) } returns Optional.of(eUser)
        every { user.lockedTillDatetime.isInvalid() } returns false
        every { cryptoUtils.getPassCredential(any()) } returns "encryptedPassword"

        every { userRepository.save(any()) } returns eUser

        // Force BadCredentialsException on authentication
        every {
            authenticationManager.authenticate(any())
        } throws BadCredentialsException("Invalid credentials")

        // Expect login info to be logged
        every { requestDetails.addLoginInfo(any(), any(), any()) } returns true

        val expectedMsg = "Your account is locked due to invalid credentials. " +
                "You can try login again after 30 minutes."

        every {
            oneResponse.decryptInvalidCredentials(expectedMsg)
        } returns responseEntity

        val result = publicService.login(userAuthRequest, httpRequest)

        assertEquals(responseEntity, result)

        verify {
            userRepository.save(match {
                        it.lockedTillDatetime != null
            })
            oneResponse.decryptInvalidCredentials(expectedMsg)
            requestDetails.addLoginInfo(any(), eUser, true)
        }
    }


//    @Test
//    fun `should return account locked response when failedAttempts is 3 within lock time`() {
//        // Given
//        val httpRequest = mockk<HttpServletRequest>()
//        val userAuthRequest = spyk(UserAuthRequest().apply {
//            emailId = eUser.emailId!!
//            password = "wrong-password"
//        })
//
//        every { userAuthRequest.isMandatoryInformationPresent() } returns LocalResponse().apply {
//            isSuccess = true
//        }
//
//        every { userRepository.findByEmailId(eUser.emailId) } returns Optional.of(eUser)
//        every { dateTimeUtil.getDateDifferenceInDays(any(), any()) } returns 5
//        every { dateTimeUtil.getDateDifferenceInMinutes(eUser.lockedTillDatetime!!) } returns 5 // Less than 30
//        every { oneResponse.encryptedOperationFailedResponse(any()) } returns
//                ResponseEntity.status(HttpStatus.LOCKED).body("Account Locked")
//
//        // When
//        val response: ResponseEntity<String> = publicService.login(userAuthRequest, httpRequest)
//
//        // Then
//        assertEquals(HttpStatus.LOCKED, response.statusCode)
//        assertEquals("Account Locked", response.body)
//
//        verify(exactly = 0) { userRepository.save(any()) } // User not saved on locked login
//
//        verify {
//            userAuthRequest.isMandatoryInformationPresent()
//            userRepository.findByEmailId(eUser.emailId)
//            dateTimeUtil.getDateDifferenceInMinutes(eUser.lockedTillDatetime!!)
//            oneResponse.encryptedOperationFailedResponse(any())
//        }
//    }
//
//    // Helpers
//    private fun getTimeMinusMinutes(minutes: Long): String {
//        return ZonedDateTime.now(DateTimeUtil.DateTimeZone.IST.toZoneId())
//            .minusMinutes(minutes)
//            .format(DateTimeUtil.DateTimeFormat.yyyy_MM_dd_HH_mm_ss.getFormatter())
//    }
//
//    private fun getFutureDate(days: Int): String {
//        return ZonedDateTime.now(DateTimeUtil.DateTimeZone.IST.toZoneId())
//            .plusDays(days.toLong())
//            .format(DateTimeUtil.DateTimeFormat.yyyy_MM_dd_HH_mm_ss.getFormatter())
//    }

    @Test
    fun `login - when user is disabled`() {
        // Arrange
        val userAuthRequest = spyk(UserAuthRequest().apply {
            emailId = "user@example.com"
            password = "password123"
        })

        val request = mockk<HttpServletRequest>()
        val user = spyk(User().apply {
            emailId = "user@example.com"
            passwordDateTime = "2030-01-01 00:00:00"
            lockedTillDatetime = null
        })

        val encryptedPassword = "encrypted-password"
        val disabledException = DisabledException("User account is disabled")
        val expectedResponse = mockk<ResponseEntity<String>>()

        every { userAuthRequest.isMandatoryInformationPresent() } returns LocalResponse().apply { isSuccess = true }
        every { userRepository.findByEmailId("user@example.com") } returns Optional.of(user)
        every { dateTimeUtil.getDateDifferenceInDays(any(), user.passwordDateTime) } returns 5
        every { cryptoUtils.getPassCredential("password123") } returns encryptedPassword
        every { authenticationManager.authenticate(any()) } throws disabledException

        every {
            oneResponse.getEncryptedFailureResponse(match {
                it.toString().contains("User is disabled") &&
                        it.toString().contains("\"error\":\"ACCESS_DENIED\"")
            })
        } returns expectedResponse

        // Act
        val result = publicService.login(userAuthRequest, request)

        // Assert
        assertEquals(expectedResponse, result)

        // Verify
        verify {
            userAuthRequest.isMandatoryInformationPresent()
            userRepository.findByEmailId("user@example.com")
            cryptoUtils.getPassCredential("password123")
            authenticationManager.authenticate(any())
            oneResponse.getEncryptedFailureResponse(any())
        }
    }



    @Test
    fun `should add new credential successfully when no duplicate exists`() {
        val credS = spyk(Creds())
        credS.partnerName = "PartnerX"
        credS.credType = "API"
        credS.isEncrypted = true
        credS.memberId = "MEM123"
        credS.password = "pass123"
        credS.username = "user123"
        credS.apiKey = "apikey123"
        // Mock validation pass
        every { credS.mandatoryFieldsCheck() } returns LocalResponse().apply {
            isSuccess = true
        }

        // No existing credential
        every {
            credentialRepository.findByPartnerNameAndCredType("PartnerX", "API")
        } returns null

        // Mock encryption for non-null/NA fields
        every { cryptoUtils.encryptAnyKey(any()) } returns "ENCRYPTED"

        // Save credential
        val savedCred = spyk(credS)
        savedCred.id = "cred123"
        every { credentialRepository.save(any()) } returns savedCred

        // Mock response
        val responseEntity = mockk<ResponseEntity<String>>()
        every {
            oneResponse.getSuccessResponse(any())
        } returns responseEntity

        val result = publicService.addNewCredential(credS)

        assertEquals(responseEntity, result)

        verify {
            credS.mandatoryFieldsCheck()
            credentialRepository.findByPartnerNameAndCredType("PartnerX", "API")
            cryptoUtils.encryptAnyKey("MEM123")
            cryptoUtils.encryptAnyKey("pass123")
            cryptoUtils.encryptAnyKey("user123")
            cryptoUtils.encryptAnyKey("apikey123")
            credentialRepository.save(any())
            oneResponse.getSuccessResponse(withArg {
                assert(it.toString().contains("Credential added successfully!"))
                assert(it.toString().contains("cred123"))
            })
        }
    }

    @Test
    fun `when input parameter is invalid`() {
        val credS = spyk(Creds())
        credS.partnerName = "PartnerX"
        credS.credType = null
        credS.isEncrypted = true

        val invalidResponse = LocalResponse().apply {
            isSuccess = false
            message = "credType must not be null"
        }

        val mockResponse = mockk<ResponseEntity<String>>()

        every { credS.mandatoryFieldsCheck() } returns invalidResponse

        every {
            oneResponse.getSuccessResponse(match { it.toString().contains("credType must not be null") })
        } returns mockResponse

        val result = publicService.addNewCredential(credS)

        assertEquals(mockResponse, result)

        verify {
            credS.mandatoryFieldsCheck()
            oneResponse.getSuccessResponse(match { it.toString().contains("credType must not be null") })
        }
    }

    @Test
    fun `addNewCredential - when credential already exists`() {
        // Arrange
        val cmsCredential = spyk(Creds().apply {
            partnerName = "SomePartner"
            credType = "API"
        })

        val existingCredential = mockk<Creds>()
        val expectedResponse = mockk<ResponseEntity<String>>()

        every { cmsCredential.mandatoryFieldsCheck() } returns LocalResponse().apply { isSuccess = true }
        every {
            credentialRepository.findByPartnerNameAndCredType(
                "SomePartner",
                "API"
            )
        } returns existingCredential
        every { oneResponse.operationFailedResponse(any()) } returns expectedResponse

        // Act
        val result = publicService.addNewCredential(cmsCredential)

        // Assert
        assertEquals(expectedResponse, result)

        // Verify behavior
        verifyOrder {
            cmsCredential.mandatoryFieldsCheck()
            credentialRepository.findByPartnerNameAndCredType("SomePartner", "API")
            oneResponse.operationFailedResponse("Credentials already exists with given partner name and cred type.")
        }
    }


    @Test
    fun `forgotPassword - when email is valid and existing OTP is still valid`() {
        val authRequest = mockk<UserAuthRequest>()
        val user = mockk<User>()
        val otpEntity = mockk<OtpAuth>()
        val responseEntity = mockk<ResponseEntity<String>>()

        every { authRequest.emailId } returns "test@example.com"
        every { basicUtils.isValidEmail("test@example.com") } returns true
        every { userRepository.findByEmailId("test@example.com") } returns Optional.of(user)

        every { user.id } returns 123L.toString()
        every { user.emailId } returns "test@example.com"

        every { otpEntity.validDatetime } returns now().plusMinutes(10).toString()
        every { otpEntity.otp } returns "123456"
        every { otpAuthRepository.findTopByUserIdOrderByUpdateDatetimeDesc(123L.toString()) } returns otpEntity

        every { emailService.sendMailForForgetPassword("test@example.com", "123456") } just Runs

        every {
            oneResponse.getSuccessResponse(match { it.toString().contains("Please enter the OTP") })
        } returns responseEntity

        val result = publicService.forgotPassword(authRequest)

        assertEquals(responseEntity, result)

        verifyOrder {
            BasicUtils.isValidEmail("test@example.com")
            userRepository.findByEmailId("test@example.com")
            otpAuthRepository.findTopByUserIdOrderByUpdateDatetimeDesc(123L.toString())
            emailService.sendMailForForgetPassword("test@example.com", "123456")
            oneResponse.getSuccessResponse(match { it.toString().contains("Please enter the OTP") })        }
    }

    @Test
    fun `forgotPassword - when email is invalid`() {
        val authRequest = mockk<UserAuthRequest>()
        val responseEntity = mockk<ResponseEntity<String>>()

        every { authRequest.emailId } returns "test"

        mockkObject(BasicUtils)
        every { BasicUtils.isValidEmail("test") } returns false

        every { oneResponse.getFailureResponse(match { it.toString().contains("Invalid emailId") }) } returns responseEntity

        val result = publicService.forgotPassword(authRequest)

        assertEquals(responseEntity, result)

        verify {
            BasicUtils.isValidEmail("test")
            oneResponse.getFailureResponse(match { it.toString().contains("Invalid emailId") })
        }

        confirmVerified(oneResponse, BasicUtils)
    }

    @Test
    fun `verifyOtp - when OTP is correct and valid`() {
        val commonRequest = spyk(CommonRequest())
        val user = mockk<User>(relaxed = true)
        val otpAuth = spyk(OtpAuth())
        val responseEntity = mockk<ResponseEntity<String>>()
        val accessToken = "jwt-token"
        val userJson = "{}"

        // Setup test data
        commonRequest.emailId = "test@example.com"
        commonRequest.otp = "123456"

        otpAuth.apply {
            emailId = commonRequest.emailId
            otp = "123456"
            isSuccess = false
        }

        // Mock validations
        every { commonRequest.isMandatoryFields() } returns LocalResponse().apply { isSuccess = true }

        every { userRepository.findByEmailId("test@example.com") } returns Optional.of(user)
        every { otpAuthRepository.findTopByEmailIdOrderByValidDatetimeDesc("test@example.com") } returns otpAuth
        every { otpAuth.isRequestValid() } returns true
        every { otpAuthRepository.save(any()) } returns otpAuth
        every { cryptoUtils.generateToken(user) } returns accessToken
        every { objectMapper.writeValueAsString(user) } returns userJson
        every { oneResponse.getSuccessResponse(any()) } returns responseEntity

        val result = publicService.verifyOtp(commonRequest)

        assertEquals(responseEntity, result)

        verifyOrder {
            commonRequest.isMandatoryFields()
            userRepository.findByEmailId("test@example.com")
            otpAuthRepository.findTopByEmailIdOrderByValidDatetimeDesc("test@example.com")
            otpAuth.isRequestValid()
            otpAuthRepository.save(otpAuth)
            cryptoUtils.generateToken(user)
            objectMapper.writeValueAsString(user)
            oneResponse.getSuccessResponse(any())
        }
    }

    @Test
    fun `verifyOtp - when OTP is invalid or expired`() {
        val commonRequest = spyk(CommonRequest())
        val user = mockk<User>()
        val otpAuth = spyk(OtpAuth())
        val failureResponse = mockk<ResponseEntity<String>>()

        commonRequest.emailId = "test@example.com"
        commonRequest.otp = "wrong-otp"

        otpAuth.apply {
            emailId = commonRequest.emailId
            otp = "correct-otp"
        }

        every { commonRequest.isMandatoryFields() } returns LocalResponse().apply { isSuccess = true }
        every { userRepository.findByEmailId("test@example.com") } returns Optional.of(user)
        every { otpAuthRepository.findTopByEmailIdOrderByValidDatetimeDesc("test@example.com") } returns otpAuth
        every { otpAuth.isRequestValid() } returns false // or keep valid and just mismatch OTP
        every { oneResponse.getFailureResponse(any()) } returns failureResponse

        val result = publicService.verifyOtp(commonRequest)

        assertEquals(failureResponse, result)

        verify {
            oneResponse.getFailureResponse(match { it.toString().contains("OTP is invalid or expired") })
        }
    }

    @Test
    fun `verifyOtp - when mandatory fields are missing`() {
        val commonRequest = mockk<CommonRequest>()
        val failureResponse = mockk<ResponseEntity<String>>()

        every { commonRequest.isMandatoryFields() } returns LocalResponse().apply {
            isSuccess = false
            message = "Email or OTP missing"
        }

        every { oneResponse.invalidData("Email or OTP missing") } returns failureResponse

        val result = publicService.verifyOtp(commonRequest)

        assertEquals(failureResponse, result)

        verify {
            oneResponse.invalidData("Email or OTP missing")
        }
    }

    @Test
    fun `refreshToken - when token is valid`() {
        val responseEntity = mockk<ResponseEntity<String>>()

        val fixedDate = "2026-06-18 00:00:00"

        eUser.refreshTokenExpireDatetime = fixedDate

        every { userRepository.findByRefreshToken(any()) } returns eUser
        every {
            dateTimeUtil.isGreaterThanCurrentTime(
                fixedDate,
                DateTimeUtil.DateTimeFormat.yyyy_MM_dd_HH_mm_ss
            )
        } returns true
        every { cryptoUtils.generateToken(eUser) } returns "jwt"
        every { userRepository.save(eUser) } returns eUser
        every { oneResponse.getSuccessResponse(any()) } returns responseEntity

        val result = publicService.refreshToken("token")

        assertEquals(responseEntity, result)

        verify {
            userRepository.findByRefreshToken("token")
            cryptoUtils.generateToken(eUser)
            userRepository.save(eUser)
            oneResponse.getSuccessResponse(any())
        }
    }

    @Test
    fun `refreshToken - when token not found`() {
        val token = "invalid-token"

        every { userRepository.findByRefreshToken(token) } returns null
        every { oneResponse.accessDeniedResponse } returns mockk()

        val result = publicService.refreshToken(token)

        assertEquals(oneResponse.accessDeniedResponse, result)

        verify {
            userRepository.findByRefreshToken(token)
            oneResponse.accessDeniedResponse
        }
    }

    @Test
    fun `refreshToken - when token is expired`() {
        val expiredToken = "expired-refresh-token"
        val fixedDate = "2025-06-17 00:00:00"  // Expired date string
        val expectedUser = spyk(User().apply {
            refreshToken = expiredToken
            refreshTokenExpireDatetime = fixedDate
        })

        val expectedResponse = mockk<ResponseEntity<String>>(relaxed = true)

        every { userRepository.findByRefreshToken(expiredToken) } returns expectedUser
        every {
            dateTimeUtil.isGreaterThanCurrentTime(
                fixedDate,
                DateTimeUtil.DateTimeFormat.yyyy_MM_dd_HH_mm_ss
            )
        } returns false
        every { oneResponse.accessDeniedResponse } returns expectedResponse

        val result = publicService.refreshToken(expiredToken)

        assertEquals(expectedResponse, result)

        verify {
            userRepository.findByRefreshToken(expiredToken)
            oneResponse.accessDeniedResponse
        }
    }









}*/
