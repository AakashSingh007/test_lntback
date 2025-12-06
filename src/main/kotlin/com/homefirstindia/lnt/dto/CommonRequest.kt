package com.homefirstindia.lnt.dto

import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import com.homefirstindia.lnt.util.*

class CommonRequest {

    var otp: String? = null
    var emailId: String? = null

    fun isMandatoryFields(): LocalResponse {

        val localResponse = LocalResponse()
            .setAction(Actions.FIX_RETRY.value)
            .setError(Errors.INVALID_DATA.value)

        return when {
            !emailId.isValidEmail() -> localResponse.apply { message = "Invalid email." }
            otp.isInvalid() -> localResponse.apply { message = "Invalid otp" }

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

@JsonIgnoreProperties(ignoreUnknown = true)
class UserDTO{

    var id: String? = null
    var emailId: String? = null
    var fullName: String? = null
    var vendorId: String? = null
    var stage: String? = null
    var refreshToken: String = ""
}

data class PendingBillDetail(
    val opportunityName: String,
    val propertyCode: String,
    val submissionDate: String,
    val fixedCost: Double,
    val assignmentId: String? = null,
    val startDate: String? = null,
    val endDate: String? = null
)

data class PendingPaymentDetail(
    val name: String,
    val propertyCode: String,
    val submissionDate: String,
    val fixedCost: Double,
    val assignmentId: String
)

data class MonthWise(
    val monthName: String,
    val pending: ArrayList<PendingPaymentDetail> = ArrayList()
)

data class CaptchaMeta(
    val timestamp: Long,
    val timeTakenMs: Long,
    val mouseMoves: Int,
    val scrolls: Int
)