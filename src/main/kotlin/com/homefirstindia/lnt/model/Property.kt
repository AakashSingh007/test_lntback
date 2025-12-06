package com.homefirstindia.lnt.model

import com.homefirstindia.lnt.util.*
import org.json.JSONObject

class Property {
    var lntAssigmentId: String? = null
    var propertyCode: String? = null
    var propertyName: String? = null
    var plotId: String? = null
    var applicationName: String? = null
    var loanCode: String? = null
    var createdDate: String? = null
    var submissionDate: String? = null
    var recordTypeShown: String? = null
    var timeTaken: String? = null
    var builderName: String? = null
    var projectAddress: String? = null
    var contactNumber: String? = null
    var opportunityName: String? = null

    @Throws(Exception::class)
    fun initForSF(data: JSONObject?): Property {
        if (null != data) {
            builderName = data.optString("Builder_Name_Formula__c", NA)
            projectAddress = data.optString("Property_Project_Address__c", NA)
            applicationName = data.optString("Opportunity_Name__c", NA)
            contactNumber = data.optString("Applicant_mobile__c", NA)
            lntAssigmentId = data.optString("Id", NA)
            propertyCode = data.optString("Property_code__c", NA)
            propertyName = data.optString("Property_Name__c", NA)
            plotId = data.optString("Project_Plot_ID__c", NA)
            loanCode = data.optString("CL_Contract_LAI__c", NA)

            val createdDate =
                DateTimeUtil.getStringFromDateTimeString(
                    data.optString("CreatedDate", NA), DateTimeUtil.DateTimeFormat.yyyy_MM_dd_T_HH_mm_ss_SSSZ.value,
                    DateTimeUtil.DateTimeFormat.yyyy_MM_dd_HH_mm_ss.value
                );

            this.createdDate = createdDate as String?
            submissionDate = data.optString("Submission_Date__c", NA)

            val recordType = data.optString("RecordTypeId", NA)

            recordTypeShown = when(recordType) {
                LNT_RECORD_TYPE_LEGAL_PROD_LEGAL,
                LNT_RECORD_TYPE_LEGAL_Full_COPY_LEGAL -> "Legal"

                LNT_RECORD_TYPE_LEGAL_PROD_TECHNICAL,
                LNT_RECORD_TYPE_LEGAL_FULL_COPY_TECHNICAL -> "Tech"

                LNT_RECORD_TYPE_LEGAL_PROD_REVISIT,
                LNT_RECORD_TYPE_LEGAL_FULLY_COPY_REVISIT -> "revisit"

                else -> "Assignment"
            }


            if (data.optString("Status__c", NA).equals(EnPropertyStatus.IN_PROGRESS.key, ignoreCase = true)) {
                timeTaken = DateTimeUtil.getStringFromDateTimeString(
                    createdDate,
                    DateTimeUtil.DateTimeFormat.yyyy_MM_dd_HH_mm_ss.value, DateTimeUtil.DateTimeFormat.yyyy_MM_dd.value
                );

            }
        }

        return this
    }

    fun sfParse(json: JSONObject?): Property {
        if(json != null){
            contactNumber = json.optString("Applicant_mobile__c",NA)
            propertyCode = json.optString("Property_code__c",NA)
            plotId = json.optString("Project_Plot_ID__c",NA)
            opportunityName = json.optString("Opportunity_Name__c",NA)
            loanCode = json.optString("CL_Contract_LAI__c",NA)
            builderName = json.optString("Builder_Name_Formula__c",NA)
            propertyName = json.optString("Property_Name__c",NA)
            projectAddress = json.optString("Property_Project_Address__c",NA)
        }
        return this
    }
}