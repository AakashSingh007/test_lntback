package com.homefirstindia.lnt.service

import com.fasterxml.jackson.databind.ObjectMapper
import com.homefirst.utilities.utils.CaptchaVerifier
import com.homefirstindia.lnt.dto.CommonRequest
import com.homefirstindia.lnt.dto.UserAuthRequest
import com.homefirstindia.lnt.dto.UserDTO
import com.homefirstindia.lnt.manager.SfManager
import com.homefirstindia.lnt.model.Creds
import com.homefirstindia.lnt.model.OtpAuth
import com.homefirstindia.lnt.model.User
import com.homefirstindia.lnt.repository.CredentialRepository
import com.homefirstindia.lnt.repository.OtpAuthRepository
import com.homefirstindia.lnt.repository.UserRepository
import com.homefirstindia.lnt.security.EmailService
import com.homefirstindia.lnt.util.*
import com.homefirstindia.lnt.util.BasicUtils.getRandomUUID
import com.homefirstindia.lnt.util.DateTimeUtil.getCurrentDateTimeInIST
import com.homefirstindia.lnt.util.DateTimeUtil.getDateTimeByAddingDays
import com.homefirstindia.lnt.util.DateTimeUtil.isGreaterThanCurrentTime
import jakarta.servlet.http.HttpServletRequest
import org.json.JSONArray
import org.json.JSONObject
import org.springframework.http.ResponseEntity
import org.springframework.security.authentication.AuthenticationManager
import org.springframework.security.authentication.BadCredentialsException
import org.springframework.security.authentication.DisabledException
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.stereotype.Service
import java.time.Duration
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.time.ZoneId
import java.util.Date



@Service
class PublicService(
    private val cryptoUtils: CryptoUtils,
    private val oneResponse: OneResponse,
    private val authenticationManager: AuthenticationManager,
    private val userRepository: UserRepository,
    private val objectMapper: ObjectMapper,
    private val sfManager: SfManager,
    private val credentialRepository: CredentialRepository,
    private val requestDetails: RequestDetails,
    private val otpAuthRepository: OtpAuthRepository,
    private val emailService: EmailService,
    private val captchaVerifier: CaptchaVerifier
) {
    private fun log(value: String) = LoggerUtils.log("v1/${this.javaClass.simpleName}.$value")

    fun printToken(): String {
        return "Server is  Live 12"
    }
    val name: String = "fjskd"

    @Throws(Exception::class)
    fun login(userAuthRequest: UserAuthRequest,request: HttpServletRequest): ResponseEntity<String> {

        println("iusaicsah${objectMapper.writeValueAsString(userAuthRequest)}")
        if (userAuthRequest.captcha.isNullOrEmpty()){
            log("login - bot detected")
            return oneResponse.accessDeniedResponse
        }

        if (userAuthRequest.confirmPassword.isNotNullOrNA()){
            if (captchaVerifier.verifyAll(userAuthRequest.captcha!!,userAuthRequest.confirmPassword!!,userAuthRequest.minTabPress) == "bot"){
                log("login - bot detected")
                return oneResponse.accessDeniedResponse
            }
        }


        userAuthRequest.isMandatoryInformationPresent().let {
            if (!it.isSuccess) {
                log("login - Invalid data : ${it.message}")
                return oneResponse.getEncryptedFailureResponse(it.toJson())
            }
        }

        val user = userRepository.findByEmailId(userAuthRequest.emailId).let {

            if (it.isEmpty){
                val msg = "Invalid Credentials"
                log("login - $msg")
                return oneResponse.encryptResourceNotFound(msg)
            }
            it.get()
        }

        if (user.passwordDateTime.isNullOrEmpty()) {
            user.passwordDateTime = getDateTimeByAddingDays(
                PASSWORD_EXPIRE_DAY_COUNT,
                DateTimeUtil.DateTimeFormat.yyyy_MM_dd_HH_mm_ss,
                DateTimeUtil.DateTimeZone.IST
            )
        }

        val daysRemaining = DateTimeUtil.getDateDifferenceInDays(
            getCurrentDateTimeInIST(),
            user.passwordDateTime
        )

        log("daysRemaining: $daysRemaining")

        if (daysRemaining <= 0) {
            log("login - password expired for user id: ${user.id}")
            return oneResponse.getEncryptedFailureResponse(
                LocalResponse()
                    .setMessage("Your Password has expired. Please reset it using 'Forgot Password'.")
                    .setError(Errors.OPERATION_FAILED.value)
                    .setAction(Actions.DO_PASSWORD_RESET.value)
                    .toJson()
            )
        }

        if (!user.lockedTillDatetime.isInvalid()) {

            println("jhjedsb")

            val minuteDifference = DateTimeUtil.getDateDifferenceInMinutes(user.lockedTillDatetime!!)

            log("DEBUG: minuteDifference = $minuteDifference, DEFAULT_LOGIN_ATTEMPT_MINUTES = $DEFAULT_LOGIN_ATTEMPT_MINUTES")

            if (minuteDifference < DEFAULT_LOGIN_ATTEMPT_MINUTES) {

                if (user.failedAttempts >= 3) {

                    log("login - account lock for user id : ${user.id}")

                    return oneResponse.encryptedOperationFailedResponse("Your account is locked due to invalid credentials. " +
                            "You can try login again after $DEFAULT_LOGIN_ATTEMPT_MINUTES minutes.")

                }
            } else
                user.failedAttempts = 0

        }

        val password = cryptoUtils.getPassCredential(userAuthRequest.password)

        try {

            val authResponse = authenticationManager.authenticate(
                UsernamePasswordAuthenticationToken(user.emailId, password)
            )

            if (!authResponse.isAuthenticated) {

                log("login - Invalid Username or Password : ${user.emailId}")

                return oneResponse.decryptInvalidCredentials()

            }

        } catch ( e:BadCredentialsException) {

            user.failedAttempts = user.failedAttempts.inc()
            user.lockedTillDatetime = getCurrentDateTimeInIST()
            userRepository.save(user)

            log("login - Failed : Invalid credentials entered for user id: ${user.id}")

            val msg = if (user.failedAttempts >= 3)
                "Your account is locked due to invalid credentials. " +
                        "You can try login again after $DEFAULT_LOGIN_ATTEMPT_MINUTES minutes."
            else
                "Invalid credentials entered. " +
                        "You have ${4 - user.failedAttempts} attempts remaining to prevent your account " +
                        "from being suspended."

            requestDetails.addLoginInfo(request, user, true)
            return oneResponse.decryptInvalidCredentials(msg)


        } catch (e: DisabledException) {

            log("login - Failed : ${e.message}")
            return oneResponse.getEncryptedFailureResponse(
                LocalResponse()
                    .setMessage("User is disabled.")
                    .setError(Errors.ACCESS_DENIED.value)
                    .setAction(Actions.CONTACT_ADMIN.value)
                    .toJson()
            )

        }

        val token = cryptoUtils.generateToken(user)

        user.tokenJwt = token

        with(getCurrentDateTimeInIST()) {
            user.loginDateTime = this
            user.updateDatetime = this
        }

        user.failedAttempts = 0
        user.refreshToken = cryptoUtils.getSHA512Hash(plainText = getRandomUUID())
        user.refreshTokenExpireDatetime = getDateTimeByAddingDays(
            1,
            DateTimeUtil.DateTimeFormat.yyyy_MM_dd_HH_mm_ss,
            DateTimeUtil.DateTimeZone.IST
        )

        userRepository.save(user)

        val userDetail = objectMapper.readValue(objectMapper.writeValueAsString(user),UserDTO::class.java)

        val responseJson =
            JSONObject()
                .put(TOKEN, token)
                .put(REFRESH_TOKEN, user.refreshToken)
                .put(ACTION, Actions.CONTINUE.value)
                .put(USER, JSONObject(objectMapper.writeValueAsString(userDetail)))

        val securityInfo = JSONArray().apply {

            if (cryptoUtils.isBreachedPassword(password)) {
                put("Your password falls under a common password " +
                        "directory which can be easily guessed!")
            }

            if (daysRemaining <= 10)
                put("Your Password will be Expired in $daysRemaining days")
        }
        requestDetails.addLoginInfo(request, user, true)
        responseJson.put(SECURITY_INFO, securityInfo)

        return oneResponse.getEncryptedSuccessResponse(
            responseJson
        )

    }

    @Throws(Exception::class)
    fun addNewCredential(cmsCredential: Creds) : ResponseEntity<String> {

        cmsCredential.mandatoryFieldsCheck().let {
            if (!it.isSuccess) {
                log("addNewCredential - Error : ${it.message}")
                return oneResponse.getSuccessResponse(it.toJson())
            }
        }

        val eCred = credentialRepository.findByPartnerNameAndCredType(
            cmsCredential.partnerName,
            cmsCredential.credType
        )

        if (null != eCred) {

            val msg = "Credentials already exists with given partner name and cred type."
            log("addNewCredential - $msg")
            return oneResponse.operationFailedResponse(msg)

        }

        cmsCredential.apply {
            createDatetime = getCurrentDateTimeInIST()
            updateDatetime = getCurrentDateTimeInIST()

            if (isEncrypted) {

                if (memberId.isNotNullOrNA())
                    memberId = cryptoUtils.encryptAnyKey(memberId!!)

                if (memberPasscode.isNotNullOrNA())
                    memberPasscode = cryptoUtils.encryptAnyKey(memberPasscode!!)

                if (username.isNotNullOrNA())
                    username = cryptoUtils.encryptAnyKey(username!!)

                if (password.isNotNullOrNA())
                    password = cryptoUtils.encryptAnyKey(password!!)

                if (salt.isNotNullOrNA())
                    salt = cryptoUtils.encryptAnyKey(salt!!)

                if (apiKey.isNotNullOrNA())
                    apiKey = cryptoUtils.encryptAnyKey(apiKey!!)
            }

        }

        val dbHfoCred = credentialRepository.save(cmsCredential)

        return oneResponse.getSuccessResponse(
            JSONObject()
                .put(MESSAGE, "Credential added successfully!")
                .put(ID, dbHfoCred.id)
        )

    }




    @Throws(Exception::class)
    fun forgotPassword(authRequest: UserAuthRequest): ResponseEntity<String> {

         if (authRequest.captcha.isNullOrEmpty()){
            log("login2 - bot detected")
            return oneResponse.accessDeniedResponse
        }

        if (authRequest.confirmPassword.isNotNullOrNA()){
            if (captchaVerifier.verifyAll(authRequest.captcha!!,authRequest.confirmPassword!!,authRequest.minTabPress) == "bot"){
                log("login33 - bot detected")
                return oneResponse.accessDeniedResponse
            }
        }

        val user = userRepository.findByEmailId(authRequest.emailId).let {
            if (it.isEmpty){
                val msg = "If you have entered your correct email, you will receive the OTP"
                log("login - $msg")
                return oneResponse.operationFailedResponse(msg)
            }
            it.get()
        }

        val existingOtp = otpAuthRepository.findTopByUserIdOrderByUpdateDatetimeDesc(user.id!!)
        val MAX_RESEND_ATTEMPTS = 3
        val WAIT_MINUTES = 30

        val otpEntity = existingOtp?.takeIf {
            DateTimeUtil.isGreaterThanCurrentTime(it.validDatetime) && !it.isSuccess
        } ?: generateAndSaveNewOtpEntity(user)


        if (otpEntity.resendCount >= MAX_RESEND_ATTEMPTS) {

            val lastAttempt = otpEntity.updateDatetime
            val now = DateTimeUtil.getCurrentDateTimeInIST()
            val minutesPassed = DateTimeUtil.getDateDifferenceInMinutes(lastAttempt)
            val remaining = WAIT_MINUTES - minutesPassed

            if (remaining > 0) {
                return oneResponse.getFailureResponse(
                    LocalResponse()
                        .setMessage("Resend limit reached. Please try again after $remaining minutes.")
                        .setError(Errors.LIMIT_EXCEEDED.value)
                        .setAction(Actions.WAIT_RETRY.value)
                        .toJson()
                )
            }

            // Cooldown passed — reset counter
            otpEntity.resendCount = 0
        }


        otpEntity.resendCount += 1
        otpEntity.updateDatetime = DateTimeUtil.getCurrentDateTimeInIST()
        otpAuthRepository.save(otpEntity)


        val status = emailService.sendMailForForgetPassword(user.emailId!!, otpEntity.otp)

        if (!status) {
            return oneResponse.getFailureResponse(
                LocalResponse()
                    .setMessage("If your email is correct, you will recieve the OTP")
                    .toJson()
            )
        }

        return oneResponse.getSuccessResponse(
            LocalResponse()
                .setMessage("Please enter the OTP you received on your email")
                .toJson()
        )
    }

    @Throws(Exception::class)
    private fun generateAndSaveNewOtpEntity(user: User): OtpAuth {
        val otp = BasicUtils.generateNewOTP()
        val validDatetime = DateTimeUtil.getDateTimeAddingMinutes(
            OTP_VALIDITY_MINUTES.toLong(),
            DateTimeFormatter.ofPattern(DateTimeUtil.DateTimeFormat.yyyy_MM_dd_HH_mm_ss.value),
            DateTimeUtil.DateTimeZone.IST
        )

        return OtpAuth().apply {
            userId = user.id
            emailId = user.emailId
            this.otp = otp
            this.validDatetime = validDatetime
            this.resendCount = 0
            this.isSuccess = false
            this.updateDatetime = getCurrentDateTimeInIST()
        }.also {
            otpAuthRepository.save(it)
        }
    }

//    @Throws(Exception::class)
//    fun verifyOtp(commonRequest: CommonRequest): ResponseEntity<String> {
//
//        commonRequest.isMandatoryFields().let {
//            if (!it.isSuccess) {
//                log("verifyOtp - ${it.message}")
//                return oneResponse.invalidData(it.message)
//            }
//        }
//
//        val user = userRepository.findByEmailId(commonRequest.emailId).get()
//
//        val otpAuth = otpAuthRepository.findTopByEmailIdOrderByValidDatetimeDesc(commonRequest.emailId!!)
//
//        return if (otpAuth != null && otpAuth.otp == commonRequest.otp && otpAuth.isRequestValid()) {
//
//            otpAuth.isSuccess = true
//            otpAuthRepository.save(otpAuth)
//
//            log("verifyOtp - OTP Verified Successfully - ${otpAuth.emailId}")
//
//            val accessToken = cryptoUtils.generateToken(user)
//
//            val responseJson = JSONObject()
//                .put(TOKEN, accessToken)
//                .put(REFRESH_TOKEN, user.refreshToken)
//                .put(ACTION, Actions.RESET_PASSWORD.value)
//                .put(USER, JSONObject(objectMapper.writeValueAsString(user)))
//
//            return oneResponse.getSuccessResponse(responseJson)
//
//        } else {
//
//            oneResponse.getFailureResponse(
//                LocalResponse().apply {
//                    message = "OTP is invalid or expired."
//                    action = Actions.GO_BACK.value
//                    isSuccess = false
//                    error = Errors.OPERATION_FAILED.value
//                }.toJson()
//            )
//        }
//    }

    @Throws(Exception::class)
    fun verifyOtp(commonRequest: CommonRequest): ResponseEntity<String> {
        val user = userRepository.findByEmailId(commonRequest.emailId).orElse(null)
            ?: return oneResponse.operationFailedResponse("Invalid OTP")

        val otpAuth = otpAuthRepository.findTopByEmailIdOrderByValidDatetimeDesc(commonRequest.emailId!!)
            ?: return oneResponse.operationFailedResponse("Invalid OTP")

        val MAX_ATTEMPTS = 3
        val LOCK_MINUTES = 30

        // 🔒 Check if account is locked
        otpAuth.lockedTill?.let { lockedTill ->
            if (DateTimeUtil.isGreaterThanCurrentTime(lockedTill)) {
                val remaining = DateTimeUtil.getDateDifferenceInMinutes(lockedTill)
                return oneResponse.getFailureResponse(
                    LocalResponse()
                        .setMessage("Too many wrong OTPs. Try again after $remaining minutes.")
                        .setError(Errors.LIMIT_EXCEEDED.value)
                        .setAction(Actions.WAIT_RETRY.value)
                        .toJson()
                )
            }
        }

        // ❌ Wrong OTP
        if (otpAuth.otp != commonRequest.otp || !otpAuth.isRequestValid()) {
            otpAuth.failedAttempts = (otpAuth.failedAttempts ?: 0) + 1

            if (otpAuth.failedAttempts!! >= MAX_ATTEMPTS) {
                // Lock the account
                otpAuth.lockedTill = LocalDateTime.parse(
                    DateTimeUtil.getDateTimeAddingMinutes(LOCK_MINUTES.toLong()),
                    DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
                )
                otpAuthRepository.save(otpAuth)
                return oneResponse.getFailureResponse(
                    LocalResponse()
                        .setMessage("You have entered wrong OTP too many times. Locked for $LOCK_MINUTES minutes.")
                        .setError(Errors.LIMIT_EXCEEDED.value)
                        .setAction(Actions.WAIT_RETRY.value)
                        .toJson()
                )
            }

            otpAuthRepository.save(otpAuth)
            return oneResponse.getFailureResponse(
                LocalResponse()
                    .setMessage("Invalid OTP. You have ${MAX_ATTEMPTS - otpAuth.failedAttempts!!} attempts left.")
                    .setError(Errors.OPERATION_FAILED.value)
                    .setAction(Actions.FIX_RETRY.value)
                    .toJson()
            )
        }

        // ✅ Correct OTP
        otpAuth.isSuccess = true
        otpAuth.failedAttempts = 0
        otpAuth.lockedTill = null
        otpAuthRepository.save(otpAuth)

        val token = cryptoUtils.generateToken(user)
        val responseJson = JSONObject()
            .put(TOKEN, token)
            .put(REFRESH_TOKEN, user.refreshToken)
            .put(ACTION, Actions.RESET_PASSWORD.value)
            .put(USER, JSONObject(objectMapper.writeValueAsString(user)))

        return oneResponse.getSuccessResponse(responseJson)
    }




    @Throws(Exception::class)
    fun refreshToken(
        refreshToken: String,
    ): ResponseEntity<String> {

        val user = userRepository.findByRefreshToken(refreshToken)
        user ?: return oneResponse.accessDeniedResponse

        if (!isGreaterThanCurrentTime(user.refreshTokenExpireDatetime)) {

            val msg = "Refresh token expired."
            log("refreshToken - $msg")
            return oneResponse.accessDeniedResponse

        }

        user.apply {
            this.refreshToken = cryptoUtils.getSHA512Hash(plainText = getRandomUUID())
            refreshTokenExpireDatetime = getDateTimeByAddingDays(
                1,
                DateTimeUtil.DateTimeFormat.yyyy_MM_dd_HH_mm_ss,
                DateTimeUtil.DateTimeZone.IST
            )
            updateDatetime = getCurrentDateTimeInIST()
        }

        userRepository.save(user)

        return oneResponse.getSuccessResponse(
            JSONObject()
                .put(TOKEN, cryptoUtils.generateToken(user))
                .put(REFRESH_TOKEN, user.refreshToken)
        )

    }



}