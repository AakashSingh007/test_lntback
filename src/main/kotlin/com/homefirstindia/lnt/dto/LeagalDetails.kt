package com.homefirstindia.lnt.dto

import com.homefirstindia.lnt.util.ACTION
import com.homefirstindia.lnt.util.AUTHORIZATION
import com.homefirstindia.lnt.util.Actions
import com.homefirstindia.lnt.util.Errors
import com.homefirstindia.lnt.util.LocalResponse
import com.homefirstindia.lnt.util.NA
import org.json.JSONObject

class LegalDetails() {
    var typeOfLoan: String? = null
    val propertyOwnerName: String? = null
    val currentOwnerOfTheProperty: String? = null
    val propertyAddressAsPerLegal: String? = null
    val northSide: String? = null
    val southSide: String? = null
    val eastSide: String? = null
    val westSide: String? = null
    val dimension: String? = null
    val breadth: String? = null
    val area: String? = null
    val latestMutation: String? = null
    val isTheTitleClear: String? = null
    val encumbrances: String? = null
    val minorInterest: String? = null
    val sarfaesiApplicable: String? = null
    val provisionOfThe1976: String? = null
    val isPropertyOnLease: String? = null
    val expiryDateOfLease: String? = null
    val zone: String? = null
    val anyCountCaseTillDate: String? = null
    val nonAgriculture: String? = null
    val legalRemarks: String? = null
    val paymentToBeMade: String? = null
    val nameOfTheBuilder: String? = null
    val docNo: List<DocumentDetail>? = null

    fun validateData() : LocalResponse {
        val lresponse = LocalResponse()
        lresponse.error = Errors.INVALID_DATA.value
        lresponse.action = Actions.FIX_RETRY.value

        return when{
            !legalRemarks.isNullOrBlank() && !legalRemarks.matches(Regex("^[a-zA-Z0-9 .,]{1,100}"))
                -> lresponse.setMessage("Invalid legal Remark")

            else -> {
                lresponse.isSuccess = true
                lresponse.message = AUTHORIZATION
                lresponse.error = NA
                lresponse.action = NA
                return lresponse
            }
        }
    }

    constructor(sfJson: JSONObject?) : this() {
        if (null == sfJson) return
    }
}

data class DocumentDetail(
    val docNo: String? = null,
    val date: String? = null,
    val description: String? = null,
    val surveyNoExtent: String? = null,
    val landAreaSold: String? = null,
    val original: String? = null,
    val docType: String? = null
)