package com.homefirstindia.lnt.service

import com.fasterxml.jackson.databind.ObjectMapper
import com.homefirstindia.lnt.dto.*
import com.homefirstindia.lnt.helpers.LegalServiceHelper
import com.homefirstindia.lnt.manager.SfManager
import com.homefirstindia.lnt.model.Property
import com.homefirstindia.lnt.networking.SalesforceClient
import com.homefirstindia.lnt.security.ContextProvider
import com.homefirstindia.lnt.util.*
import org.json.JSONArray
import org.json.JSONObject
import org.springframework.data.domain.Pageable
import org.springframework.http.ResponseEntity
import org.springframework.stereotype.Service
import org.springframework.web.multipart.MultipartFile
import java.util.*

@Service
class LegalServices(
    private val contextProvider: ContextProvider,
    private val oneResponse: OneResponse,
    private val sfManager: SfManager,
    private val paginationUtils: PaginationUtils,
    private val legalServiceHelper: LegalServiceHelper,
    private val clamAVService: ClamAVService,
) {

    private fun log(value: String) = LoggerUtils.log("v1/${this.javaClass.simpleName}.$value")

    private val idErrorMsg = "invalid Assignment id"

    @Throws(Exception::class)
    fun getPropertyListByType(
        pageable: Pageable,
        status: String = "Archive",
    ): ResponseEntity<String> {

        val user = contextProvider.getLoggedInUser() ?:
        return oneResponse.accessDeniedResponse

        println("jbboodsuv$status")
        return runCatching {

            val properties = sfManager.getPropertyListByType(user, status, pageable) ?:
                return@runCatching oneResponse.getSuccessResponse(JSONObject())

            val propertiesCount = sfManager.getPropertyCountByType(user,status)

            val sfObject = properties
            val recordsArray = sfObject.optJSONArray("records")
            val totalCount = propertiesCount!!.optJSONArray("records").optJSONObject(0).optInt("expr0")
            val totalElements = totalCount

            val propertyList: ArrayList<Property> = arrayListOf()

            for (i in 0 until recordsArray.length()) {
                propertyList.add(Property().initForSF(recordsArray.optJSONObject(i)))
            }

            oneResponse.getSuccessResponse(
                paginationUtils.createPaginationObject(
                    pageable,
                    totalElements,
                    propertyList
                )
            )
        }.getOrElse { ex ->
            log("Failed to fetch properties: ${ex.localizedMessage}")
            oneResponse.getFailureResponse(JSONObject().put(MESSAGE, "Failed to fetch properties"))
        }
    }


    @Throws(Exception::class)
    fun getPropertyDetail(id: String?): ResponseEntity<String> {

        val aUser = contextProvider.getLoggedInUser() ?:
        return oneResponse.accessDeniedResponse


        if (id.isNullOrEmpty()) {
            log("Invalid ID provided for assignment.")
            return oneResponse.invalidData("Select valid assignment")
        }

        return runCatching {
            val propertyJson = sfManager.getPropertyDetail(id, aUser.vendorId!!)
                ?: return@runCatching oneResponse.resourceNotFound("Record not found")

            val recordsArray = propertyJson.optJSONArray("records")

            if (recordsArray.isNullOrEmpty) {
                return oneResponse.resourceNotFound("No record found for selected assignment")
            }

            val property = Property().sfParse(recordsArray.optJSONObject(0))

            val propertiesJson = JSONObject().put(MESSAGE, JSONObject(property))
            oneResponse.getSuccessResponse(propertiesJson)

        }.getOrElse { ex ->
            log("Failed to fetch property details for assignment ID: $id. Error: ${ex.localizedMessage}")
            oneResponse.getFailureResponse(JSONObject().put(MESSAGE, "Failed to fetch property details for assignment ID"))
        }
    }

    @Throws(Exception::class)
    fun pendingCountNOutstandingAmt(): ResponseEntity<String> {
        val user = contextProvider.getLoggedInUser()
            ?: return oneResponse.accessDeniedResponse

        val startDate = DateTimeUtil.ReportTimeRange.LAST_MONTH_DATE.getStartDatetime()
            ?: return oneResponse.invalidData("Invalid start date").also { log("pendingCountNOutstandingAmt - Invalid date") }

        var pendingCount = 0
        var pendingTotal = 0.0

        return runCatching {

            val sfResponse = sfManager.getPendingCountNOutstandingAmt(user.vendorId!!,startDate)
            val sfObject = JSONObject(sfResponse)
            val records = sfObject.optJSONArray("records")

            if (records.isNullOrEmpty) {
                return oneResponse.getSuccessResponse( JSONObject().apply {
                    put("pendingBills", pendingCount)
                    put("outstandingAmt", pendingTotal)
                })
            }

            for (i in 0 until records.length()) {
                records.getJSONObject(i).apply {
                    pendingCount++
                    pendingTotal += optDouble("Fixed_Cost__c", 0.0)
                }
            }

            oneResponse.getSuccessResponse( JSONObject().apply {
                put("pendingBills", pendingCount)
                put("outstandingAmt", pendingTotal)
            })

        }.getOrElse { ex ->
            log("pendingCountNOutstandingAmt - Failed to calculate pending count and outstanding amount: ${ex.message}")
            oneResponse.getFailureResponse(JSONObject().put(MESSAGE, "Failed to fetch property details"))
        }
    }

    @Throws(Exception::class)
    fun getPendingPaymentDetails(pageable: Pageable): ResponseEntity<String> {

        val user = contextProvider.getLoggedInUser()
            ?: return oneResponse.accessDeniedResponse

        val responseObject = sfManager.pendinPaymentDetails(user, pageable)
            ?: return oneResponse.resourceNotFound("Failed to fetch records from Salesforce")

        val records = responseObject.optJSONArray("records")

        val pendingCounts = sfManager.getPendingBillCount(user)

        val recordCount = pendingCounts!!.optJSONArray("records").optJSONObject(0).optInt("expr0")

        return runCatching {

            val monthWiseList = mutableListOf<MonthWise>()

            for (i in 0 until records.length()) {
                val record = records.getJSONObject(i)

                val paymentDetail = PendingPaymentDetail(
                    name = record.optString("Opportunity_Name__c", ""),
                    propertyCode = record.optString("Property_code__c", ""),
                    submissionDate = record.optString("Submission_Date__c", ""),
                    fixedCost = record.optDouble("Fixed_Cost__c", 0.0),
                    assignmentId = record.optString("Id", "")
                )

                val month = paymentDetail.submissionDate.split("-").getOrNull(1)?.toIntOrNull() ?: 0
                val monthName = if (month in 1..12) DateTimeUtil.getMonthName(month - 1) else "Unknown"

                if (monthWiseList.isNotEmpty()) {

                    val existingMonthWiseIndex = monthWiseList.indexOfFirst { it.monthName == monthName }

                    if (existingMonthWiseIndex != -1) {

                        monthWiseList[existingMonthWiseIndex].pending.add(paymentDetail)
                    } else {

                        monthWiseList.add(MonthWise(monthName, arrayListOf(paymentDetail)))
                    }
                } else {

                    monthWiseList.add(MonthWise(monthName, arrayListOf(paymentDetail)))
                }

            }

            val totalElements = recordCount
            val responseList = paginationUtils.createPaginationObject(pageable, totalElements, monthWiseList)

            oneResponse.getSuccessResponse(responseList)

        }.getOrElse { ex ->
            log("getPendingPaymentDetails - Failed to fetch pending payment List: ${ex.message}")
            oneResponse.getFailureResponse(JSONObject().put(MESSAGE, "Failed to fetch pending payment list"))
        }
    }

    @Throws(Exception::class)
    fun getBillingCount(): ResponseEntity<String> {

        val user = contextProvider.getLoggedInUser() ?: return oneResponse.accessDeniedResponse

        println("ghjwck${ObjectMapper().writeValueAsString(user)}")
        val vendorId = user.vendorId!!
        val data = JSONObject()

        var totalCount = 0
        var totalAmount = 0.0
        var pendingCount = 0
        var pendingTotal = 0.0
        var paymentCount: Int
        var paymentAmount = 0.0

        val fixedCountRes = sfManager.getFixedCount(vendorId)
        if (!fixedCountRes.isSuccess){
            return oneResponse.getFailureResponse(JSONObject().put(MESSAGE, "getBillingCount : Failed to retrieve fixed cost"))
        }

        val fixedCountMsg = JSONObject(fixedCountRes.message)
        val fixedCountRecords = fixedCountMsg.optJSONArray("records", JSONArray())

        for (i in 0 until fixedCountRecords.length()){
            val record = fixedCountRecords.getJSONObject(i)
            totalCount++
            totalAmount += record.optDouble("Fixed_Cost__c", 0.0)
        }

        data.put("totalBills", totalCount)
        data.put("totalAmount", "₹ $totalAmount")

        val startDate = DateTimeUtil.ReportTimeRange.LAST_7_DAYS.getStartDatetime()
        val archiveFixedCount = sfManager.getArchiveFixedCount(vendorId, startDate.toString())
        if (!archiveFixedCount.isSuccess){
            return oneResponse.getFailureResponse(JSONObject().put(MESSAGE, "getBillingCount : Failed to retrieve archive fixed cost"))
        }

        val archiveFixedCountMsg = JSONObject(archiveFixedCount.message)
        val archiveFixedCountRecords = archiveFixedCountMsg.optJSONArray("records", JSONArray())

        for (i in 0 until archiveFixedCountRecords.length()){
            val record = archiveFixedCountRecords.getJSONObject(i)
            pendingCount++
            pendingTotal += record.optDouble("Fixed_Cost__c", 0.0)
        }

        if (pendingTotal == 0.0) pendingCount = 0

        data.put("pendingBills", pendingCount)
        data.put("pendingBillAmount", pendingTotal)

        paymentCount = pendingCount

        val totalAmountRes = sfManager.getTotalAmount(vendorId)
        if (!totalAmountRes.isSuccess){
            return oneResponse.getFailureResponse(JSONObject().put(MESSAGE, "getBillingCount : Failed to get total amount"))
        }

        val totalAmountMsg = JSONObject(totalAmountRes.message)
        val totalAmountRecords = totalAmountMsg.optJSONArray("records", JSONArray())

        for (i in 0 until totalAmountRecords.length()){
            val record = totalAmountRecords.getJSONObject(i)
            paymentAmount += record.optDouble("Total_Amount__c", 0.0)
        }

        if (paymentAmount == 0.0) paymentCount = 0

        data.put("pendingPayment", paymentCount)
        data.put("pendingPaymentAmt", "₹ $paymentAmount")

        return oneResponse.getSuccessResponse(data)

    }


    @Throws(Exception::class)
    fun getPendingBillDetails(pageable: Pageable): ResponseEntity<String>{

        val user = contextProvider.getLoggedInUser()
            ?: return oneResponse.accessDeniedResponse


        return runCatching {

            val sfResponse = sfManager.getPendingBillDetails(user.vendorId!!, pageable)
                ?: return@runCatching oneResponse.resourceNotFound("No records found")

            val sfCount = sfManager.getPendingPaymentCount(user.vendorId!!)

            val totalCount = sfCount!!.optJSONArray("records").optJSONObject(0).optInt("expr0")
            val recordsArray: JSONArray = sfResponse.getJSONArray("records")
            var transactionDate: String

            if (recordsArray.length() <= 0) transactionDate = ""
            else transactionDate = recordsArray.getJSONObject(0).optString("Bill_Start_Date__c", "")

            val sfOpportunityResponse = sfManager.getOpportunityName(user.vendorId!!)

            val records = if (sfOpportunityResponse.isNullOrEmpty){
                JSONArray()
            }else{
                sfOpportunityResponse?.getJSONArray("records")
            }

            if (records.isNullOrEmpty) {
                return@runCatching oneResponse.resourceNotFound("No records found")
            }

            val resultantObj = legalServiceHelper.getPendingBillsDetailsData(records!!, transactionDate)

            val responseObj = paginationUtils.createPaginationObject(pageable,totalCount,resultantObj)

            oneResponse.getSuccessResponse(responseObj)

        }.getOrElse { ex ->
            log("getPendingBillDetails - Failed to fetch pending bills list: ${ex.message}")
            oneResponse.getFailureResponse(JSONObject().put(MESSAGE, "Failed to fetch pending bill list"))
        }

    }

    @Throws(Exception::class)
    fun countProperties(): ResponseEntity<String>? {

        println("jnejce")
        val user = contextProvider.getLoggedInUser()
            ?: return oneResponse.accessDeniedResponse

       return runCatching {

            val jsonResult = sfManager.countProperties(user.vendorId!!)

            oneResponse.getSuccessResponse(jsonResult!!)

        }.getOrElse { ex ->

           log("countProperties - Failed to fetch pending bills list: ${ex.message}")
           oneResponse.getFailureResponse(JSONObject().put(MESSAGE, "Failed to fetch pending bill list"))

        }

    }

    @Throws(Exception::class)
    fun updateLegalDetails(lntAssignmentId: String, legalDetails: LegalDetails): ResponseEntity<String> {

        contextProvider.getLoggedInUser()
            ?: return oneResponse.accessDeniedResponse

        var updateLntAssignmentJson: JSONObject
        var json = JSONObject()
        val updateLntAssignment = JSONObject()

        val uri: String = SalesforceClient.EnSFObjects.LEGAL_N_TECHNICAL.value + lntAssignmentId
        legalDetails.validateData().let{
            if (!it.isSuccess){
                val msg= "Invalid data: ${it.message}"
                log("updateLegalDetails - $msg")
                return oneResponse.invalidData(msg)
            }
        }


        updateLntAssignment.put("Property_Owner_Name__c", legalDetails.propertyOwnerName)
        updateLntAssignment.put("Current_Owner_of_the_Property__c", DateTimeUtil.getCurrentDateTimeInIST())
        updateLntAssignment.put("Property_Address_as_per_Document__c", legalDetails.propertyAddressAsPerLegal)
        updateLntAssignment.put("North_Side__c", legalDetails.northSide)
        updateLntAssignment.put("South_Side__c", legalDetails.southSide)
        updateLntAssignment.put("East_Side__c", legalDetails.eastSide)
        updateLntAssignment.put("West_Side__c", legalDetails.westSide)
        updateLntAssignment.put("Length__c", legalDetails.dimension)
        updateLntAssignment.put("Dimension__c", legalDetails.breadth)
        updateLntAssignment.put("Area__c", legalDetails.area)
        updateLntAssignment.put("Latest_Mutation__c", legalDetails.latestMutation)
        updateLntAssignment.put("Is_the_Title_Clear_valid_and_marketable__c", legalDetails.isTheTitleClear)
        updateLntAssignment.put("Is_the_property_free_from_encumb_Litig__c", legalDetails.encumbrances)
        updateLntAssignment.put("Minor_Interest__c", legalDetails.minorInterest)
        updateLntAssignment.put("Sarfaesi_applicable__c", legalDetails.sarfaesiApplicable)
        updateLntAssignment.put("Provisions_of_the_ULC_Act_1976__c", legalDetails.provisionOfThe1976)
        updateLntAssignment.put("Is_property_on_Lease__c", legalDetails.isPropertyOnLease)
        updateLntAssignment.put("Reserve_Zone__c", legalDetails.zone)
        updateLntAssignment.put("Any_court_case_till_date__c", legalDetails.anyCountCaseTillDate)
        updateLntAssignment.put("Payment_To_Be_Made__c", legalDetails.paymentToBeMade)
        updateLntAssignment.put("Non_Agriculture_Conversion__c", legalDetails.nonAgriculture)
        updateLntAssignment.put("Remarks__c", legalDetails.legalRemarks)
        updateLntAssignment.put("Property_Address_as_per_Document__c", legalDetails.nameOfTheBuilder)
        updateLntAssignment.put("Status__c", "In-progress")

        log("LegalDetails Data for Update Legal Details : $updateLntAssignment")
        updateLntAssignmentJson = sfManager.updateLntAssignmentDetail(updateLntAssignment, uri)!!

        if (updateLntAssignmentJson.optBoolean("success", false)) json.put(
            "message",
            "Legal And Technical Assignment Update"
        ) else {
            log("updateLegalDetails - Failed to update Legal Assignment : $lntAssignmentId")
            json.put("message", "Legal And Technical Assignment Failed to Update")

            return oneResponse.getFailureResponse(json)
        }

        val sfDocIds = sfManager.getDocumentByAssignmentId(lntAssignmentId)

        for (i in 0 until legalDetails.docNo?.size!!) {
            val docNo = legalDetails.docNo[i]
            val currentSfDoc = sfDocIds.firstOrNull { it.docNo == docNo.docNo }

            if (currentSfDoc != null) {
                val currentUri: String = SalesforceClient.EnSFObjects.DOCUMENTS.value + currentSfDoc.sfId
                log("updateLegalDetails - document No - $i")
                val updateDocAssignment: JSONObject = legalServiceHelper.prepareLegalDocument(
                    i, lntAssignmentId,
                    legalDetails
                )
                log("updateLegalDetails - put data : $updateDocAssignment")
                json = sfManager.patchSFData(updateDocAssignment, currentUri)!!
                json.put("LegalAndTech", updateLntAssignmentJson)
            } else {
                val currentUri: String = SalesforceClient.EnSFObjects.DOCUMENTS.value
                val updateDocAssi: JSONObject = legalServiceHelper.prepareLegalDocument(i, lntAssignmentId, legalDetails)
                log("updateLegalDetails - Post data : $updateDocAssi")
                json = sfManager.postSFData(updateDocAssi, currentUri)!!
                json.put("LegalAndTech", updateLntAssignmentJson)
            }
            if (!json.optBoolean("success")) {
                log(
                    "updateLegalDetails - Failed to update Legal Assignment Documents lntAssigment Id : "
                            + lntAssignmentId
                )
                return oneResponse.getFailureResponse(JSONObject().put(MESSAGE, "Failed to Update Legal Documents"))
            }
        }
        return oneResponse.getSuccessResponse(json)
    }

    @Throws(Exception::class)
    fun updateRevisitDetails(lntAssignmentId: String?, revisitDetails: RevisitDetails?): ResponseEntity<String> {

        contextProvider.getLoggedInUser()
            ?: return oneResponse.accessDeniedResponse

        var json: JSONObject?
        val uri: String = SalesforceClient.EnSFObjects.LEGAL_N_TECHNICAL.value + lntAssignmentId
        var updateLntAssignment = JSONObject()

        revisitDetails?.validateData().let{
            it?.isSuccess?.let { it1 ->
                if (!it1){
                    val msg= "Invalid data: ${it.message}"
                    log("updateRevisitDetails - $msg")
                    return oneResponse.invalidData(msg)
                }
            }
        }
        log("revisitDetails - Data : $revisitDetails")




        revisitDetails?.dateOfReport =
            if (revisitDetails.dateOfReport.isInvalid()) null else revisitDetails.dateOfReport

        revisitDetails?.dateOfVisit =
            if (revisitDetails.dateOfVisit.isInvalid()) null else revisitDetails.dateOfVisit

        updateLntAssignment = legalServiceHelper.getUpdateRevisitDetailsData(updateLntAssignment, revisitDetails!!)

        log("updateRevisitDetails - Data : $updateLntAssignment")
        json = sfManager.patchSFData(updateLntAssignment, uri)

        return if (json!!.optBoolean("success"))
            oneResponse.getSuccessResponse(json)
        else {
            log("updateRevisitDetails - Failed to update RevisitDetail lntAssignment Id : $lntAssignmentId")
            oneResponse.getFailureResponse(JSONObject().put(MESSAGE, "Failed to update RevisitDetail"))

        }
    }

    fun getFormDetails(lntAssignmentId: String?): ResponseEntity<String> {

        val user = contextProvider.getLoggedInUser()
            ?: return oneResponse.accessDeniedResponse

        if (lntAssignmentId.isInvalid()){
            val msg = idErrorMsg
            log("getFormDetails - $msg")
            return oneResponse.invalidData(msg)
        }

        return runCatching {

            val lntLegalTechRecord = sfManager.getLegalAndTechnicalDetailById(lntAssignmentId!!, user.vendorId ?: "")
                ?: return oneResponse.resourceNotFound("Assignment not available")

            val recTypeId = lntLegalTechRecord.optString("RecordTypeId", "")

            //below given hard coded Ids are record type ids for legal, technical and revisit assignment because the record
            //types are fixed in salesforce

            println("hviiuki$recTypeId")
            val assignment = when (recTypeId) {
                LNT_RECORD_TYPE_LEGAL_Full_COPY_LEGAL, LNT_RECORD_TYPE_LEGAL_PROD_LEGAL ->{
                    println("wkbcibieitcamehere$recTypeId")
                    LNTAssignment().initLegalAssignmentForSF(lntLegalTechRecord, sfManager, lntAssignmentId)


                }


                LNT_RECORD_TYPE_LEGAL_FULL_COPY_TECHNICAL, LNT_RECORD_TYPE_LEGAL_PROD_TECHNICAL ->
                    LNTAssignment().initTechAssignmentForSF(lntLegalTechRecord)

                LNT_RECORD_TYPE_LEGAL_PROD_REVISIT, LNT_RECORD_TYPE_LEGAL_FULLY_COPY_REVISIT ->
                    LNTAssignment().initRevisitAssignmentForSF(lntLegalTechRecord)

                else -> return oneResponse.resourceNotFound("Assignment not available")
            }

            oneResponse.getSuccessResponse(
                JSONObject().put(MESSAGE, JSONObject(assignment))
            )

        }.getOrElse {

            oneResponse.getFailureResponse(JSONObject().put(MESSAGE,"Something went wrong: ${it.message}"))
        }
    }

    fun updateGeneralDetails(id: String?,generalDetails: GeneralDetails): ResponseEntity<String>{
        contextProvider.getLoggedInUser()
            ?: return oneResponse.accessDeniedResponse

        if (id.isInvalid()){
            val msg = idErrorMsg
            log("getFormDetails - $msg")
            return oneResponse.invalidData(msg)
        }

        return runCatching {

            val jsonResponse = sfManager.updateGeneralDetails(id,generalDetails).let {
                if (it.isNullOrEmpty){
                    val msg = "Failed while updating form on SF"
                    log("updateGeneralDetails - $msg")
                    return oneResponse.getFailureResponse(JSONObject().put(MESSAGE,msg))
                }
                it
            }

            if (jsonResponse!!.optBoolean("success"))
                oneResponse.getSuccessResponse(jsonResponse)
            else {
                log("updateGeneralDetails - Failed to update updateGeneralDetails lntAssignment Id : $id")
                return oneResponse.getFailureResponse(
                    LocalResponse()
                        .setMessage("Failed to update updateGeneralDetails ").setError(Errors.FAILED.value)
                        .setAction(Actions.DO_VERIFICATION.value).setStatus(false).toJson()
                )
            }
        }.getOrElse {
            oneResponse.getFailureResponse(JSONObject().put(MESSAGE,"Something went wrong: ${it.message}"))
        }

    }

    fun  updateLocalityDetails(lntAssignmentId: String?, localityDetails: LocalityDetails): ResponseEntity<String>? {

        contextProvider.getLoggedInUser()
            ?: return oneResponse.accessDeniedResponse

        if (lntAssignmentId.isInvalid()){
            val msg = idErrorMsg
            log("getFormDetails - $msg")
            return oneResponse.invalidData(msg)
        }

        return runCatching {
            LoggerUtils.log("updateLocalDetails - Updating localityDetails Assignment Id : $lntAssignmentId")

            val uri = SalesforceClient.EnSFObjects.LEGAL_N_TECHNICAL.value + lntAssignmentId

            val updateJson = JSONObject()

            val updateLntAssignment = legalServiceHelper.leggetUpdateLocalityDetailsData(updateJson, localityDetails)

            log("updateLocalityDetails - Data : $updateLntAssignment")

           val json = sfManager.patchSFData(updateLntAssignment, uri)
            if (json!!.optBoolean("success")){
                 oneResponse.getSuccessResponse(json)
            }
            else {
                log("updateLocalityDetails - Failed to update updateLocalityDetails lntAssignment Id : $lntAssignmentId")
                oneResponse.getFailureResponse(
                    LocalResponse()
                        .setMessage("Failed to update updateLocalityDetails ").setError(Errors.FAILED.value)
                        .setAction(Actions.DO_VERIFICATION.value).setStatus(false).toJson()
                )
            }
        }.getOrElse {
            oneResponse.getFailureResponse(
                LocalResponse()
                    .setMessage("Failed to update updateLocalityDetails ").setError(Errors.FAILED.value)
                    .setAction(Actions.DO_VERIFICATION.value).setStatus(false).toJson()
            )
        }
    }

    fun updatePropertyDetails(id: String?,propertyDetails: PropertyDetails): ResponseEntity<String>?{

        contextProvider.getLoggedInUser()
            ?: return oneResponse.accessDeniedResponse

        if (id.isInvalid()){
            val msg = idErrorMsg
            log("getFormDetails - $msg")
            return oneResponse.invalidData(msg)
        }

        log("updatePropertyDetails - update PropertyDetail lntAssignment Id : $id")

       return runCatching {

            val uri = "${SalesforceClient.EnSFObjects.LEGAL_N_TECHNICAL.value}$id"

            val updateLntAssignmentId = JSONObject()

            val updateLntAssignment = legalServiceHelper.getUpdatePropertyDetailsData(updateLntAssignmentId, propertyDetails)

            log("updatePropertyDetails - Data : $updateLntAssignment")

            val json = sfManager.patchSFData(updateLntAssignment, uri)!!

            if (json.optBoolean("success")) {
                oneResponse.getSuccessResponse(json)
            } else {

                log("updatePropertyDetails - Failed to update PropertyDetail lntAssignment Id : $id")

                oneResponse.getFailureResponse(
                    LocalResponse()
                        .setMessage("Failed to update update PropertyDetail ").setError(Errors.FAILED.value)
                        .setAction(Actions.DO_VERIFICATION.value).setStatus(false).toJson()
                )
            }

        }.getOrElse {
           log("updatePropertyDetails - Failed to update PropertyDetail lntAssignment Id : $id")

           oneResponse.getFailureResponse(
               LocalResponse()
                   .setMessage("Failed to update update PropertyDetail ").setError(Errors.FAILED.value)
                   .setAction(Actions.DO_VERIFICATION.value).setStatus(false).toJson()
           )
        }

    }

    fun updateStructuralDetails(id: String?,structuralDetails: StructuralDetails): ResponseEntity<String>? {

        contextProvider.getLoggedInUser()
            ?: return oneResponse.accessDeniedResponse

        if (id.isInvalid()){
            val msg = idErrorMsg
            log("getFormDetails - $msg")
            return oneResponse.invalidData(msg)
        }

        return runCatching {

            val uri = "${SalesforceClient.EnSFObjects.LEGAL_N_TECHNICAL.value}$id"

            var updateLntAssignment = JSONObject()

           updateLntAssignment = legalServiceHelper.getUpdateStructuralDetailsData(updateLntAssignment, structuralDetails)

            log("updateStructuralDetails - Data : $updateLntAssignment")

            val json = sfManager.patchSFData(updateLntAssignment, uri)!!

            if (json.optBoolean("success")) oneResponse.getSuccessResponse(json)
            else {

                log("updateStructuralDetails - Failed to update StructuralDetail lntAssignment Id : $id")

                 oneResponse.getFailureResponse(
                    LocalResponse().setMessage("Failed to update StructuralDetail ").setError(Errors.FAILED.value)
                        .setAction(Actions.DO_VERIFICATION.value).setStatus(false).toJson()
                )
            }
        }.getOrElse {

            log("updateStructuralDetails - Failed to update StructuralDetail lntAssignment Id : $id")

            oneResponse.getFailureResponse(
                LocalResponse().setMessage("Failed to update StructuralDetail ").setError(Errors.FAILED.value)
                    .setAction(Actions.DO_VERIFICATION.value).setStatus(false).toJson()
            )
        }
    }

    fun updateBillingDetails(id: String?,billingDetails: BillingDetails): Any {

        contextProvider.getLoggedInUser()
            ?: return oneResponse.accessDeniedResponse

        if (id.isInvalid()){
            val msg = idErrorMsg
            log("getFormDetails - $msg")
            return oneResponse.invalidData(msg)
        }

        return runCatching {

            val billingDetailJson = JSONObject()

            val uri = "${SalesforceClient.EnSFObjects.LEGAL_N_TECHNICAL.value}${id}"

            if (billingDetails.fixedCost!!.isNotEmpty()){
                billingDetailJson.put("Fixed_Cost__c", billingDetails.fixedCost)
                billingDetailJson.put("Status__c", "Archive")
            }

            val jsonObject = sfManager.getLegalNTechnicalStatus(id!!)

            val status = jsonObject!!.optString("Status__c")
            val recordTypeId = jsonObject.optString("RecordTypeId")

            if (recordTypeId.equals(
                    "012C4000000hjQ5IAI",
                    ignoreCase = true
                ) || recordTypeId.equals("012No0000000RLBIA2", ignoreCase = true)
            ) {
                val provider = jsonObject.optJSONObject("L_T_Service_Provider__r")

                var visitCharges = 0.0

                val charges = provider.optNumber("Re_Visit_Charges__c", 0.0)

                if (!Objects.equals(charges, 0.0)) {
                    visitCharges = charges.toDouble()
                }

                if (!Objects.equals(charges, 0.0) && billingDetails.fixedCost!!.toInt() > visitCharges) {
                    return oneResponse.getFailureResponse(
                        LocalResponse().setMessage("You have exceeded the maximum allowable billing amount of $visitCharges. Please review your submission and adjust accordingly.")
                            .setError(Errors.FAILED.value).setAction(Actions.CANCEL.value).setStatus(false).toJson()
                    )
                }
            }

            log("updateBillingDetails - Data   :$billingDetails")

            val json = sfManager.patchSFData(billingDetailJson, uri)

            if (json != null &&
                json.optBoolean("success") &&
               ( json.optString("statusCode") == "204" ||
                json.optString("statusCode") == "200")) {
                json!!.put("message", "Billing Amount Updated")
                oneResponse.getSuccessResponse(json)
            } else {
                log(
                    "updateBillingDetails - Failed to  update BillingDetail Invaid id  or status empty lntAssignmentId : "
                            + id
                )
                oneResponse.getFailureResponse(
                    LocalResponse().setMessage("Failed to  update BillingDetail Invaid id  or status empty ")
                        .setError(Errors.FAILED.value).setAction(Actions.CANCEL.value).setStatus(false).toJson()
                )
            }
        }
    }

    fun uploadAttachmentOnSf(
        lntAssignmentId: String?,
        files: ArrayList<MultipartFile>,
    ): ResponseEntity<String>? {

        contextProvider.getLoggedInUser()
            ?: return oneResponse.accessDeniedResponse

        if (lntAssignmentId.isInvalid()) {
            val msg = "Invalid Assignment ID"
            log("uploadAttachmentOnSf - $msg")
            return oneResponse.invalidData(msg)
        }

        if (files.isEmpty()) {
            val msg = "No files provided"
            log("uploadAttachmentOnSf - $msg")
            return oneResponse.invalidData(msg)
        }

        val maxSizeBytes = 10 * 1024 * 1024
        val errorMessages = mutableListOf<String>()

        for (file in files) {

            val fileBytes = file.bytes
            val clean = clamAVService.scan(fileBytes)

//            if (!clean) {
//                val msg = "Malicious file detected: ${file.originalFilename}"
//                errorMessages.add(msg)
//
//                log("uploadAttachmentOnSf - Failed to upload some files reasons :- $errorMessages")
//                oneResponse.getFailureResponse( JSONObject().put(MESSAGE,"Failed to upload files"))
//            }

            if (file.size > maxSizeBytes || !arrayListOf(
                    FileTypesExtensions.PNG.contentType,
                    FileTypesExtensions.JPEG.contentType,
                    FileTypesExtensions.JPG.contentType,
                    FileTypesExtensions.PDF.contentType,
                ).contains(file.contentType))
            {
                val msg = "File '${file.originalFilename}' exceeds the 10MB size limit or incorrect file format. "
                log("uploadAttachmentOnSf - $msg")
                errorMessages.add(msg)
                continue
            }

            val base64Encoded = Base64.getEncoder().encodeToString(fileBytes)
            val fileName = file.originalFilename!!.replace("\\s+".toRegex(), "_")

            val response = try {
                sfManager.uploadContentDocumentOnSF(base64Encoded, fileName, lntAssignmentId!!)
            } catch (ex: Exception) {
                val errorMsg = "Exception during upload: ${ex.message}"
                log("uploadAttachmentOnSf - $errorMsg")
                errorMessages.add(errorMsg)
                return null
            }

            if (response!!.isSuccess) {
                log("uploadAttachmentOnSf - Success: ${response.message}")
            } else {
                val errorMsg = " SF upload failed: ${response.message}"
                log("uploadAttachmentOnSf - $errorMsg")
                errorMessages.add(fileName)
            }
        }
        val files = sfManager.getFilesLinkedToRecordOnSF(lntAssignmentId!!)

        return if (errorMessages.isEmpty()) {
            oneResponse.getSuccessResponse(JSONObject().put(MESSAGE,"All files uploaded successfully."))
        } else {
            log("uploadAttachmentOnSf - Failed to upload some files reasons :- $errorMessages")
            oneResponse.getFailureResponse( JSONObject().put(MESSAGE,"Failed to upload files"))
        }
    }

    fun fetchFileList(lntAssignmentId: String?): ResponseEntity<String> {

        contextProvider.getLoggedInUser()
            ?: return oneResponse.accessDeniedResponse

        if (lntAssignmentId.isInvalid()) {
            val msg = "Invalid Assignment ID"
            log("uploadAttachmentOnSf - $msg")
            return oneResponse.invalidData(msg)
        }

        val files = sfManager.getFilesLinkedToRecordOnSF(lntAssignmentId!!)

        return oneResponse.getSuccessResponse(JSONObject().put("file",files))

    }

}

