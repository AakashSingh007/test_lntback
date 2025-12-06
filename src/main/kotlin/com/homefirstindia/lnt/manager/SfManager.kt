package com.homefirstindia.lnt.manager

import com.fasterxml.jackson.databind.ObjectMapper
import com.homefirstindia.lnt.dto.GeneralDetails
import com.homefirstindia.lnt.dto.TitleNDocument
import com.homefirstindia.lnt.model.User
import com.homefirstindia.lnt.networking.SalesforceClient
import com.homefirstindia.lnt.util.*
import com.homefirstindia.lnt.util.LoggerUtils.log
import org.json.JSONArray
import org.json.JSONObject
import org.springframework.data.domain.Pageable
import org.springframework.scheduling.annotation.EnableAsync
import org.springframework.stereotype.Component
import java.io.File
import java.util.*
import kotlin.collections.ArrayList

@EnableAsync
@Component
class SfManager(
    private val salesforceClient: SalesforceClient,
) {

    val msg = "Failed to fetch records from Salesforce for query"

    @Throws(Exception::class)
    fun patchSFData(requestObject: JSONObject, uri: String): JSONObject? {
        return salesforceClient.patch(requestObject, uri)
    }

    @Throws(Exception::class)
    fun postSFData(requestObject: JSONObject, uri: String): JSONObject? {
        return salesforceClient.post(requestObject, uri)
    }
    @Throws(Exception::class)
    fun getPropertyListByType(user: User,type: String, pageable: Pageable): JSONObject? {
        val propertyStatus = EnPropertyStatus.getByStatus(type)
        val vendorId = user.vendorId
        val query =
            """
            SELECT id, Status__c, Property_code__c, Property_Name__c,
                   Builder_Name_Formula__c, Property_Project_Address__c,
                   Project_Plot_ID__c, Opportunity_Name__c, CL_Contract_LAI__c,
                   Applicant_mobile__c, CreatedDate, Submission_Date__c, RecordTypeId
            FROM L_T_Assignment__c
            WHERE L_T_Service_provider__c = '$vendorId'
              AND ${propertyStatus.let { "Status__c = '$it'" }}
            ORDER BY CreatedDate DESC
            LIMIT ${pageable.pageSize}
            OFFSET ${pageable.offset}
        """.trimIndent()


        println("Executing query:\n$query")

        val recordsResponse = salesforceClient.getSfData(query)
            ?: throw IllegalStateException(msg)

        return recordsResponse
    }

    @Throws(Exception::class)
    fun getPropertyCountByType(user: User,type: String): JSONObject? {
        val propertyStatus = EnPropertyStatus.getByStatus(type)
        val vendorId = user.vendorId
        val query =
            """
            SELECT Count(id)
            FROM L_T_Assignment__c
            WHERE L_T_Service_provider__c = '$vendorId'
              AND (${propertyStatus.let { "Status__c = '$it'" }})
        """.trimIndent()


        println("Executing query:\n$query")

        val recordsResponse = salesforceClient.getSfData(query)
            ?: throw IllegalStateException(msg)


        return recordsResponse
    }

    fun getPropertyDetail(assignmentId: String, vendorId: String): JSONObject? {

        val query =
            """
            SELECT Property_code__c, Property_Name__c, Builder_Name_Formula__c,
                   Property_Project_Address__c, Project_Plot_ID__c, Opportunity_Name__c,
                   CL_Contract_LAI__c, Applicant_mobile__c
            FROM L_T_Assignment__c
            WHERE Id = '$assignmentId' 
            AND L_T_Service_Provider__c = '$vendorId'
        """.trimIndent()

        val recordsResponse = salesforceClient.getSfData(query)
            ?: throw IllegalStateException("Failed to fetch records from Salesforce for query: $query")


        return recordsResponse
    }

    fun getPendingCountNOutstandingAmt(vendorId: String, startDateTime: String): JSONObject {

        val query = """
        SELECT Fixed_Cost__c 
        FROM L_T_Assignment__c 
        WHERE L_T_Service_provider__c = '$vendorId'
        AND Submission_date__c >= $startDateTime
        AND Status__c = '${EnPropertyStatus.ARCHIVE.key}'
    """.trimIndent()

        val sfResponse = salesforceClient.getSfData(query)
            ?: throw IllegalStateException(msg)


        return sfResponse
    }

    fun pendinPaymentDetails(user: User,pageable: Pageable): JSONObject? {

        val query = """
            SELECT Opportunity_Name__c, Property_code__c, Submission_Date__c, Fixed_Cost__c, Id 
            FROM L_T_Assignment__c 
            WHERE Status__c = '${EnPropertyStatus.ARCHIVE.key}'
            AND L_T_Service_provider__c IN (
                 SELECT L_T_Service_Provider__c 
                 FROM L_T_Billing__c 
                 WHERE Transaction_Id__c IS NULL 
                 AND Bill_End_Date__c IS NOT NULL
                 AND L_T_Service_Provider__c = '${user.vendorId}'
            )
            LIMIT ${pageable.pageSize}
            OFFSET ${pageable.offset}
        """.trimIndent()

        val sfResponse = salesforceClient.getSfData(query)

        return sfResponse


    }

    @Throws(Exception::class)
    fun getPendingBillCount(user: User): JSONObject? {
        val query = """
        SELECT COUNT() 
        FROM L_T_Assignment__c 
        WHERE Status__c = '${EnPropertyStatus.ARCHIVE.key}'
        AND L_T_Service_provider__c IN (
             SELECT L_T_Service_Provider__c 
             FROM L_T_Billing__c 
             WHERE Transaction_Id__C IS NULL 
             AND Bill_End_Date__c IS NOT NULL
             AND L_T_Service_Provider__c = '${user.vendorId}'
        )
    """.trimIndent()


        println("Executing query:\n$query")

        val recordsResponse = salesforceClient.getSfData(query)
            ?: throw IllegalStateException(msg)


        return recordsResponse
    }

    fun getPendingBillDetails(vendorId: String,pageable: Pageable): JSONObject? {

        val query = """
            SELECT Bill_Start_Date__c FROM L_T_Billing__c where 
            Bill_Start_Date__c !=null and Transaction_Id__c !=null 
            and L_T_Service_Provider__c='${vendorId}'
             LIMIT ${pageable.pageSize}
            OFFSET ${pageable.offset}
        """.trimIndent()

        val sfResponse = salesforceClient.getSfData(query)

        return sfResponse
    }

    @Throws(Exception::class)
    fun getPendingPaymentCount(vendorId: String): JSONObject? {
        val query = """
            SELECT COUNT(Bill_Start_Date__c) FROM L_T_Billing__c where 
            Bill_Start_Date__c !=null and Transaction_Id__c !=null 
            and L_T_Service_Provider__c='${vendorId}'
        """.trimIndent()


        println("Executing query:\n$query")

        val recordsResponse = salesforceClient.getSfData(query)
            ?: throw IllegalStateException(msg)

        return recordsResponse
    }

    fun getOpportunityName(vendorId: String): JSONObject? {

        val query = """
            SELECT Opportunity_Name__c,Property_code__c,Submission_Date__c,
            Fixed_Cost__c,Id FROM L_T_Assignment__c 
            where L_T_Service_provider__c ='$vendorId' and Status__c = '${EnPropertyStatus.ARCHIVE.key}'
        """.trimIndent()

        val sfResponse = salesforceClient.getSfData(query)

        return if (sfResponse.isNullOrEmpty){
            JSONObject()
        }else{
            sfResponse
        }
    }

    fun countProperties(vendorId: String): JSONObject? {

        val query = """
            SELECT count() FROM L_T_Assignment__c where L_T_Service_provider__c = '$vendorId'
        """.trimIndent()

        val sfResponse = salesforceClient.getSfData(query)

        val statuses = listOf(PENDING_CONDITION, INPROGRESS_CONDITION, ARCHIVE_CONDITION)
        val counts = statuses.map { status -> fetchPropertyCountByStatus(query, status) }

        val pending = counts[0]
        val inProgress = counts[1]
        val archive = counts[2]

        val data = JSONObject()
        data.put("pending", pending)
        data.put("completed", archive)
        data.put("inprogress", inProgress)

        return if (sfResponse.isNullOrEmpty){
            JSONObject()
        }else{
            data
        }
    }

    @Throws(Exception::class)
    private fun fetchPropertyCountByStatus(topQuery: String?, dynamicQuery: String?): Int {

        val query = buildString {
            append(topQuery)
            append(dynamicQuery)
        }


        val json = salesforceClient.getSfData(query)

        return if (!json.isNullOrEmpty)  json!!.optInt("totalSize")
        else 0
    }

    @Throws(Exception::class)
    fun getDocumentByAssignmentId(id: String): ArrayList<TitleNDocument> {
        val titleNDocs: ArrayList<TitleNDocument> = ArrayList<TitleNDocument>()
        val sql = "SELECT Id, Name FROM L_T_Documents__c where Legal__c ='$id'"
        val sfJson = salesforceClient.getSfData(sql)
        if (sfJson.isSFDataPresent()) {
            val records = sfJson!!.getJSONArray("records")
            for (i in 0 until records.length()) {
                titleNDocs.add(TitleNDocument().initForSF(records.getJSONObject(i)))
            }
        }
        return titleNDocs
    }

    @Throws(Exception::class)
    fun updateLntAssignmentDetail(updateLntAssignment: JSONObject?, uri: String?): JSONObject? {
        return salesforceClient.patch(updateLntAssignment!!, uri!!)
    }

    @Throws(java.lang.Exception::class)
    fun getLNTLegalDetailsByIdJsonData(id: String?): JSONArray {

        val query = """
            SELECT Name,Description__c,Survey_No_Extent__c,Land_area_sold_transferred_in_sq_ft__c,Type_Of_Documents__c,
            Doc_to_be_collected__c,Date__c FROM L_T_Documents__c where Legal__c ='$id'
        """.trimIndent()

        val responseObject = salesforceClient.getSfData(query)
        return responseObject!!.getJSONArray("records")
    }

    fun getLegalAndTechnicalDetailById(lntAssignmentId: String,vendorId: String): JSONObject? {

        val query =
        """SELECT Property__r.Product_Type__c,RecordTypeId,Property_Record_Type__c,Property_Owner_Name__c,
        Current_Owner_of_the_Property__c,Property_Address_as_per_Document__c,North_Side__c,South_Side__c,
        East_Side__c,West_Side__c,Dimension__c,Area__c,Latest_Mutation__c,
        Is_the_Title_Clear_valid_and_marketable__c,Is_the_property_free_from_encumb_Litig__c,
        Minor_Interest__c,Sarfaesi_applicable__c,Provisions_of_the_ULC_Act_1976__c,
        Reserve_Zone__c,Any_court_case_till_date__c,
        Non_Agriculture_Conversion__c,Length__c,Payment_To_Be_Made__c,Zone__c,
        Occupancy_Status__c,Micro_Market__c,Usage_of_Property__c,Plot_ID__c,Project_Address__c,
        Project_City__c,Project_State__c,Project_Pin_Code__c,Approach_Road__c,
        Proposed_Road_Widening__c,Distance_From_City_Centre__c,
        Distance_from_nearest_Railway_Station__c,Water_Supply__c,Electricity_Supply__c,
        Front_Side_Road_Width_IN_FEET__c,Explain_Proposed_Road_Widening_If_Yes__c,
        Distance_from_nearest_Hospital__c,Distance_from_nearest_Bus_stand__c,
        Drainage_Line_Connection__c,Property_Tax__c,North_As_per_document__c,
        North_As_per_site__c,North_As_per_Plan__c,South_As_per_document__c,
        South_As_per_Plan__c,South_As_per_site__c,East_As_per_document__c,
        East_As_per_Plan__c,East_As_per_site__c,West_As_per_document__c,West_As_per_Plan__c,
        West_As_per_site__c,Boundaries_are_matching_FLAT__c,Boundaries_Matching_Flat_If_No__c,
        Boundaries_are_matching_Building__c,Boundaries_Matching_Building_If_No__c,Deviation_to_Plan__c,
        Deviation_to_Plan_If_Yes__c,Property_is_demarcated__c,Property_is_demarcated_If_Yes__c,
        Property_is_easily_identifiable__c,Property_is_easily_identifiable_If_Yes__c,
        Is_the_property_within_Municipal_Limits__c,Is_property_on_Lease__c,Demolition_Risk__c,
        Sanctioned_Plan_Available__c,Sanctioned_Approval_no__c,Sanctioned_Approval_date__c,
        Layout_Plan_Available__c,Layout_Plan_Approval_no__c,Layout_Plan_Approval_date__c,
        NA_Permission_Available__c,NA_Permission_Approval_no__c,NA_Permission_Approval_date__c,
        RERA_Available__c,RERA_Approval_no__c,RERA_Approval_date__c,
        Sub_Plotting_Plan_Available__c,Sub_Plotting_Plan_Approval_no__c,Sub_Plotting_Plan_Approval_date__c,
        Type_of_Structure__c,Property_Age__c,Estimated_Status__c,No_of_Total_Floors__c,
        Quality_of_Construction__c,No_of_Units__c,Configuration__c,
        Distress_Value__c,Ownership_type__c,Realizable_Value__c,Govt_guideline_Value__c,
        Estimate_Amount_shared_by_customer__c,Estimate_Amount_recommended__c,List_of_Documents__c,
        Reference_Name_and_Contact__c,Further_documentation_that_needs__c,
        Land_Area_as_per_doc_Plan_in_sq_ft__c,Land_Area_as_per_doc_Actuals_in_sq_ft__c,
        Land_Area_as_per_doc_Rate_per_sq_ft__c,Land_Area_as_per_doc_TV_as_per_plan__c,
        Land_Area_as_per_doc_TV_as_per_actuals__c,Ground_Floor_Plan_in_sq_ft__c,Ground_Floor_Actuals_in_sq_ft__c,
        Ground_Floor_Rate_per_sq_ft__c,Ground_Floor_TV_as_per_plan__c,
        Ground_Floor_TV_as_per_actuals__c,First_Floor_Plan_in_sq_ft__c,First_Floor_Actuals_in_sq_ft__c,
        First_Floor_Rate_per_sq_ft__c,First_Floor_TV_as_per_plan__c,First_Floor_TV_as_per_actuals__c,
        Second_Floor_Plan_in_sq_ft__c,Second_Floor_Actuals_in_sq_ft__c,
        Second_Floor_Rate_per_sq_ft__c,Second_Floor_TV_as_per_plan__c,Second_Floor_TV_as_per_actuals__c,
        Third_Floor_Plan_in_sq_ft__c,Third_Floor_Actuals_in_sq_ft__c,Third_Floor_Rate_per_sq_ft__c,Third_Floor_TV_as_per_plan__c
        ,Third_Floor_TV_as_per_actuals__c,Fourth_Floor_Plan_in_sq_ft__c,
        Fourth_Floor_Actuals_in_sq_ft__c,Fourth_Floor_Rate_per_sq_ft__c,
        Fourth_Floor_TV_as_per_plan__c,
        Fourth_Floor_TV_as_per_actuals__c,Total_Area_Actuals__c,
        Total_BUA__c,Total_Value_Actuals__c,Total_Value_Plan__c,
        Built_up_Area_As_per_Agreement_in_sqft__c,
        Built_up_Area_As_per_Measurement_in_sqft__c,
        Built_up_Area_As_per_Plan_in_sqft__c,
        Carpet_area_As_per_Agreement_in_sqft__c,
        Carpet_area_As_per_Measurement_in_sqft__c,
        Carpet_area_As_per_Plan_in_sqft__c,Built_up_area_considered_Area_in_Sft__c,
        Built_up_area_considered_Rate_per_sft__c,Built_up_area_considered_Value__c,
        Carpet_area_considered_Area_in_Sft__c,Carpet_area_considered_Rate_per_sft__c,
        Carpet_area_considered_Value__c,Other_Charges_Area_in_Sft__c,Other_Charges_Rate_per_sft__c,
        Other_Charges_Value__c,Car_Parking_Area_in_Sft__c,Car_Parking_Rate_per_sft__c,
        Car_Parking_Value__c,Rate_Per_Square_Feet__c,Rate_Per_Square_Feet_Based_on_selection__c,
        Geo_coordinates__Latitude__s,Geo_coordinates__Longitude__s,
        Amenities_Other_Charges_As_Per_Plan__c,Amenities_Other_Charges_Actuals__c,
        Amenities_Other_Charges_Rate__c,Amenities_Other_Charges_Total_Value_Plan__c,
        Amenities_Other_Charges_Total_Actuals__c,Fixed_Cost__c,Builder_Type__c,
        No_of_Units_Inventory__c,Is_the_property_Municipal_Limits_If_Yes__c,Actual_FSI__c,
        Approved_FSI__c,Paid_FSI__c,Zone_If_Mixed__c,Market_Total_Value__c,Name_of_the_builder__c,
        Date_of_Visit__c,Date_of_Report__c,Name_contact_number_of_the_person_who__c, Visitor_Contact_Number__c, Construction_Stage__c,
        Construction__c,Construction_is_as_per_provided_plans__c,Total_BUA_considered_on_Site_in_Sqft__c,
        Latitude__c,Longitude__c,Remarks__c,Pace_of_construction_progress_with_detai__c,
        Status_Findings_Report__c, If_Negative_Please_specify_the_reason__c, L_T_Service_Provider__r.Re_Visit_Charges__c
        from L_T_Assignment__c where id ='$lntAssignmentId' and L_T_Service_Provider__c ='$vendorId'"""
        
        val sfJson = salesforceClient.getSfData(query)

        if (sfJson.isSFDataPresent()) return sfJson!!.getJSONArray("records")
            .getJSONObject(0)

        return null
    }

    @Throws(Exception::class)
    fun updateGeneralDetails(lntAssignmentId: String?, generalDetails: GeneralDetails): JSONObject? {
        log("updateGeneralDetails - Updating GeneralDetails Assignment Id : $lntAssignmentId")

        val uri = SalesforceClient.EnSFObjects.LEGAL_N_TECHNICAL.value + lntAssignmentId
        log("SalesforceManager.updateGeneralDetails - Object update ${SalesforceClient.EnSFObjects.LEGAL_N_TECHNICAL.value}")

        val occupancyValue = generalDetails.occupancyStatus
            ?.takeIf { it.isNotEmpty() }
            ?.joinToString(separator = ";")
            .orEmpty()

        val updateLntAssignment = JSONObject().apply {
            put("Property_Address_as_per_Document__c", generalDetails.propAddressPerDocument)
            put("Zone__c", generalDetails.zone)
            put("Micro_Market__c", generalDetails.microMarket)
            put("Usage_of_Property__c", generalDetails.usageOfProperty)
            put("Plot_ID__c", generalDetails.plotId)
            put("Project_Address__c", generalDetails.projectAddress)
            put("Project_City__c", generalDetails.projectCity)
            put("Project_State__c", generalDetails.projectState)
            put("Project_Pin_Code__c", generalDetails.projectPinCode)
            put("Geo_coordinates__Latitude__s", generalDetails.latitude)
            put("Geo_coordinates__Longitude__s", generalDetails.longitude)
            put("Zone_If_Mixed__c", generalDetails.mixed)
            if (occupancyValue.isNotEmpty()) {
                put("Occupancy_Status__c", occupancyValue)
            }
            put("Name_of_the_builder__c", generalDetails.nameOfTheBuilder)
            put("Status__c", "In-progress")
        }

        log("updatePropertyDetails - Updated General Details - Data : $updateLntAssignment")

        return  salesforceClient.patch(updateLntAssignment, uri)

    }

    @Throws(java.lang.Exception::class)
    fun getLegalNTechnicalStatus(id: String): JSONObject? {
        val sqlData =
            "SELECT Status__c, RecordTypeId, L_T_Service_Provider__r.Re_Visit_Charges__c FROM L_T_Assignment__c where Id ='$id'"

        val jsonRecord = salesforceClient.getSfData(sqlData)

        return if ( jsonRecord.isNullOrEmpty && !jsonRecord!!.getJSONArray("records").isEmpty)
            jsonRecord.getJSONArray("records").getJSONObject(0)
        else
            JSONObject()
    }

    @Throws(Exception::class)
    fun uploadContentDocumentOnSF(fileBase64: String, fileName: String, parentId: String): LocalResponse {

        try {

            val files = File(fileBase64)

            val jsonObject = JSONObject().apply {
                put("Title", fileName)
                put("PathOnClient", fileName)
                put("VersionData", fileBase64)
            }

            if (!files.delete()) {
                log("Failed to delete file: " + files.absolutePath)
            }

            val sfResponse = salesforceClient.post(jsonObject, SalesforceClient.EnSFObjects.CONTENT_VERSION.value)

            if (!sfResponse.optBoolean("success")) {
                log("uploadContentDocumentOnSF - Error: ${ObjectMapper().writeValueAsString(sfResponse)}")
                return LocalResponse().apply {
                    this.isSuccess = false
                    this.message = "Failed to upload ContentVersion"
                }
            }

            val contentVersionId = JSONObject(sfResponse.optString("body",NA)).optString("id", NA)
            val query = "SELECT ContentDocumentId FROM ContentVersion WHERE Id = '$contentVersionId'"
            val getSfDocumentIdResponse = salesforceClient.getSfData(query)

            if (!getSfDocumentIdResponse.isSFDataPresent()){
                return LocalResponse().apply {
                    this.isSuccess = false
                    this.message = "Failed to retrieve ContentDocumentId"
                }
            }

            val contentDocumentId = getSfDocumentIdResponse?.getJSONArray("records")
                ?.getJSONObject(0)?.optString("ContentDocumentId")

            val jsonObjectLinkedId = JSONObject().apply {
                put("ContentDocumentId", contentDocumentId)
                put("LinkedEntityId", parentId)
                put("ShareType", "V")
            }

            val sfFinalContentDocResponse = salesforceClient.post(jsonObjectLinkedId, SalesforceClient.EnSFObjects.CONTENT_DOCUMENT_LINK.value)

            if (!sfFinalContentDocResponse.optBoolean("success"))
                log("uploadContentDocumentOnSF - Error: ${ObjectMapper().writeValueAsString(sfFinalContentDocResponse)}")

            return LocalResponse().apply {
                isSuccess = sfFinalContentDocResponse.optBoolean("success")
                message = if (sfFinalContentDocResponse.optBoolean("success")) "File uploaded" else "Failed to upload"
            }

        } catch (e: Exception) {
            log("uploadContentDocumentOnSF - Exception: ${e.message}")
            return LocalResponse().apply {
                this.isSuccess = false
                this.message = "Exception occurred: ${e.message}"
            }
        }
    }

    @Throws(Exception::class)
    fun findVenderByEmailAndVendorId(emailId: String?, vendorId: String?): User? {

        val query = """select Id, Stage__c, Vendor_Code__c, Vendor_Approved_for_Empanlement__c, Contact_Person_Email__c, CreatedDate
                       from L_T_Service_Provider__c where Id = '$vendorId' and Contact_Person_Email__c = '$emailId'"""

        println("Executing query:\n$query")

        val recordsResponse = salesforceClient.getSfData(query)

        if (!recordsResponse.isSFDataPresent()) {
            log("findVenderByEmailAndVendorId - No vendor found for emailId: $emailId, vendorId: $vendorId")
            return null
        }

        val recordsArray = recordsResponse?.getJSONArray("records")

        if (recordsArray != null) {
            if (recordsArray.length() == 0) {
                log("findVenderByEmailAndVendorId - No records found in response")
                return null
            }
        }

        val vendorRecord = recordsArray?.getJSONObject(0)

        // Map Salesforce record to User object
        return User().apply {
            this.vendorId = vendorRecord!!.optString("Id")
            this.emailId = vendorRecord.optString("Email__c")
            this.stage = vendorRecord.optString("Stage__c")
//            this.name = vendorRecord.optString("Name")
        }
    }

    @Throws(Exception::class)
    fun getFixedCount(vendorId: String): LocalResponse {
        try {
            val query =
                """ 
                SELECT Fixed_Cost__c FROM L_T_Assignment__c WHERE L_T_Service_provider__c = '$vendorId'        
            """.trimIndent()

            val sfResponse = salesforceClient.getSfData(query)

            return LocalResponse().apply {
                this.isSuccess = sfResponse != null
                this.message = sfResponse?.toString() ?: "Failed to retrieve fixed cost"
            }
        } catch (e: Exception) {
            log("getFixedCount - Exception: ${e.message}")
            return LocalResponse().apply {
                this.isSuccess = false
                this.message = "Exception occurred: ${e.message}"
            }
        }
    }

    @Throws(Exception::class)
    fun getArchiveFixedCount(vendorId: String, startDateTime: String): LocalResponse {
        try {
            val query =
                """ 
                SELECT Fixed_Cost__c FROM L_T_Assignment__c WHERE L_T_Service_provider__c = '$vendorId' 
                       AND Submission_date__c >= $startDateTime AND Status__c = '${EnPropertyStatus.ARCHIVE.key}'
            """.trimIndent()

            val sfResponse = salesforceClient.getSfData(query)

            return LocalResponse().apply {
                this.isSuccess = sfResponse != null
                this.message = sfResponse?.toString() ?: "Failed to retrieve archive fixed cost"
            }
        } catch (e: Exception) {
            log("getArchiveFixedCount - Exception: ${e.message}")
            return LocalResponse().apply {
                this.isSuccess = false
                this.message = "Exception occurred: ${e.message}"
            }
        }
    }

    @Throws(Exception::class)
    fun getTotalAmount(vendorId: String): LocalResponse {
        try {
            val query =
                """ 
                SELECT Total_Amount__c FROM L_T_Billing__c WHERE Transaction_Id__c = null
                       AND L_T_Service_provider__c = '$vendorId' 
            """.trimIndent()

            val sfResponse = salesforceClient.getSfData(query)

            return LocalResponse().apply {
                this.isSuccess = sfResponse != null
                this.message = sfResponse?.toString() ?: "Failed to get total amount"
            }
        } catch (e: Exception) {
            log("getTotalAmount - Exception: ${e.message}")
            return LocalResponse().apply {
                this.isSuccess = false
                this.message = "Exception occurred: ${e.message}"
            }
        }
    }

    @Throws(Exception::class)
    fun getFilesLinkedToRecordOnSF(parentId: String): JSONArray? {
        try {
            // Step 1: Query all ContentDocumentLinks related to the given parent record
            val query = """
            SELECT ContentDocumentId, ContentDocument.Title,ContentDocument.CreatedDate
            FROM ContentDocumentLink
            WHERE LinkedEntityId = '$parentId'
        """.trimIndent()

            val response = salesforceClient.getSfData(query)

            if (!response.isSFDataPresent()) {
                return null
            }

            // Step 2: Parse the results
            val records = response!!.getJSONArray("records")
            val fileList = mutableListOf<JSONObject>()

            for (i in 0 until records.length()) {
                val record = records.getJSONObject(i)
                val doc = record.getJSONObject("ContentDocument")

                var createdDate : String? = null
                val uploadedDateTime = doc?.optString("CreatedDate",NA)
                if (uploadedDateTime.isNotNullOrNA()){
                     createdDate = DateTimeUtil.getStringFromDateTimeString(
                        uploadedDateTime!!, DateTimeUtil.DateTimeFormat.yyyy_MM_dd_T_HH_mm_ss_SSSZ.value,
                        DateTimeUtil.DateTimeFormat.yyyy_MM_dd_HH_mm_ss.value
                    )
                }

                val fileInfo = JSONObject().apply {
                    put("title", doc.optString("Title"))
                    put("createdDate", createdDate)
                }
                fileList.add(fileInfo)
            }

            // Step 3: Return parsed list
            return JSONArray(fileList)

        } catch (e: Exception) {
            log("getFilesLinkedToRecordOnSF - Exception: ${e.message}")
            return null
        }
    }



}
