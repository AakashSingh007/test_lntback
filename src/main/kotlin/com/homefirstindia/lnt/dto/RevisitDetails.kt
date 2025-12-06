package com.homefirstindia.lnt.dto

import com.homefirstindia.lnt.util.AUTHORIZATION
import com.homefirstindia.lnt.util.Actions
import com.homefirstindia.lnt.util.Errors
import com.homefirstindia.lnt.util.LocalResponse
import com.homefirstindia.lnt.util.NA


class RevisitDetails {
    var dateOfVisit: String? = null
    var dateOfReport: String? = null
    var nameAndContactNumberOfThePersonWho: String? = null
    var visitorContactNumber: String? = null
    var constructionStage: String? = null
    var constructionPercentage: String? = null
    var constructionIsAsPerProvidedPlans: String? = null
    var totalBUAConsideredOnSiteInSqft: String? = null
    var latitude: String? = null
    var longitude: String? = null
    var remark: String? = null
    var paceOfConstructionProgressWithDetails: String? = null
    var statusFindingsReport: String? = null
    var ifNegativePleaseSpecifyTheReason: String? = null


    fun validateData() : LocalResponse {
        val rresponse = LocalResponse()
        rresponse.error = Errors.INVALID_DATA.value
        rresponse.action = Actions.FIX_RETRY.value

        return when{
            !remark.isNullOrBlank() && !remark!!.matches(Regex("^[a-zA-Z0-9 .,]{1,100}"))
                -> rresponse.setMessage("Invalid legal Remark")

            else -> {
                rresponse.isSuccess = true
                rresponse.message = AUTHORIZATION
                rresponse.error = NA
                rresponse.action = NA
                return rresponse
            }
        }
    }
}

