package com.homefirstindia.lnt.service

import com.fasterxml.jackson.databind.ObjectMapper
import com.homefirstindia.lnt.dto.UserAuthRequest
import com.homefirstindia.lnt.manager.SfManager
import com.homefirstindia.lnt.model.User
import com.homefirstindia.lnt.repository.UserRepository
import com.homefirstindia.lnt.security.EmailService
import com.homefirstindia.lnt.util.*
import com.homefirstindia.lnt.util.BasicUtils.isNullOrNA
import com.homefirstindia.lnt.util.BasicUtils.isValidEmail
import com.homefirstindia.lnt.util.DateTimeUtil.getCurrentDateTimeInIST
import jakarta.mail.MessagingException
import org.json.JSONObject
import org.springframework.http.ResponseEntity
import org.springframework.stereotype.Service

@Service
class SFService(
    private val sfManager: SfManager,
    private val objectMapper: ObjectMapper,
    private val userRepository: UserRepository,
    private val emailService: EmailService,
    private val oneResponse: OneResponse,
    private val cryptoUtils: CryptoUtils
) {

    private fun log(value: String) = LoggerUtils.log("v1/${this.javaClass.simpleName}.$value")

    @Throws(Exception::class)
    fun register(requestBody: JSONObject): ResponseEntity<String> {

        val nUser = objectMapper.readValue(requestBody.toString(), User::class.java)

        // Validate email and vendor ID
        if (nUser == null || !isValidEmail(nUser.emailId!!) || isNullOrNA(nUser.vendorId)) {
            log("register - Invalid vendor's username or Id: ${nUser.emailId}")
            return oneResponse.getFailureResponse(
                LocalResponse()
                    .setMessage("Invalid emailId or vendorId.")
                    .setError(Errors.INVALID_DATA.value)
                    .setAction(Actions.FIX_RETRY.value)
                    .toJson()
            )
        }

        // Check if user already exists
        val eUser = userRepository.findByEmailIdAndVendorId(nUser.emailId, nUser.vendorId)

        if (null != eUser) {
            return if (eUser.isFirstTimeLogin) {
                updatePasswordAndSendEmail(eUser)
                oneResponse.getSuccessResponse(
                    LocalResponse()
                        .setStatus(true)
                        .setMessage("Registration successful. Please check your email for login credentials.")
                        .toJson()
                )
            } else {
                log("register - Vendor with email id: ${eUser.emailId} already exists and onboarded. Cancelling..")
                oneResponse.getSuccessResponse(
                    LocalResponse()
                        .setMessage("User already registered and onboarded.")
                        .toJson()
                )
            }
        }

        // Find vendor in Salesforce
        val sfUser = sfManager.findVenderByEmailAndVendorId(nUser.emailId, nUser.vendorId)

        if (null == sfUser) {
            log("register - No vendor found on SF for vendorId: ${nUser.vendorId} | emailId: ${nUser.emailId}")
            return oneResponse.getFailureResponse(
                LocalResponse()
                    .setMessage("Registration failed. Please contact administrator.")
                    .setError(Errors.RESOURCE_NOT_FOUND.value)
                    .setAction(Actions.CANCEL.value)
                    .toJson()
            )
        }

        // Validate vendor stage
        val vendorStage = VendorStage.get(sfUser.stage!!)
        if (null == vendorStage || vendorStage == VendorStage.APPROVED_CANCELLED || vendorStage == VendorStage.DECLINED) {

            log("register - Vendor stage is declined for vendor id: ${nUser.vendorId}")

            return oneResponse.getFailureResponse(
                LocalResponse()
                    .setMessage("Registration failed. Vendor is not in valid stage for registration.")
                    .setError(Errors.FORBIDDEN.value)
                    .setAction(Actions.CANCEL.value)
                    .toJson()
            )}

        // Set stage and proceed with registration
        nUser.stage = vendorStage.value
        updatePasswordAndSendEmail(nUser)

        return oneResponse.getSuccessResponse(
            JSONObject()
                .put(MESSAGE, "Vendor registered successfully!")
                .put(ID, nUser.id)
        )
    }

    @Throws(MessagingException::class)
    fun updatePasswordAndSendEmail(user: User) {
        val password = BasicUtils.getRandomPassword(8)
        user.apply {
            this.password = cryptoUtils.bEncrypt(password)
            createDatetime = getCurrentDateTimeInIST()
            updateDatetime = getCurrentDateTimeInIST()
        }
        userRepository.save(user)
        emailService.sendEmailWithAttachment(user, password)
    }


}

