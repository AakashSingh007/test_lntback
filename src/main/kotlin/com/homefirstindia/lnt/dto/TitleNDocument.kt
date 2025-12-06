package com.homefirstindia.lnt.dto

import org.json.JSONObject

class TitleNDocument {
    var sfId: String? = null
    var docNo: String? = null
    var date: String? = null
    var discreption: String? = null
    var surveyNoExtent: String? = null
    var landAreaSold: String? = null
    var original: String? = null
    var docType: String? = null
    fun initForSF(json: JSONObject): TitleNDocument {
        sfId = json.optString("Id", null)
        docNo = json.optString("Name", null)
        date = json.optString("Date__c", null)
        discreption = json.optString("Description__c", null)
        surveyNoExtent = json.optString("Survey_No_Extent__c", null)
        landAreaSold = json.optString("Land_area_sold_transferred_in_sq_ft__c", null)
        original = json.optString("Type_Of_Documents__c", null)
        docType = json.optString("Doc_to_be_collected__c", null)
        return this
    }


}
