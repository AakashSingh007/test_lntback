package com.homefirstindia.lnt.helpers

import com.homefirstindia.lnt.dto.*
import com.homefirstindia.lnt.util.DateTimeUtil
import com.homefirstindia.lnt.util.EnPropertyStatus
import com.homefirstindia.lnt.util.LoggerUtils
import com.homefirstindia.lnt.util.isInvalid
import org.json.JSONArray
import org.json.JSONObject
import org.springframework.stereotype.Component
import java.text.ParseException
import java.time.LocalDate
import java.time.OffsetDateTime
import java.time.format.DateTimeFormatter
import kotlin.reflect.full.memberProperties


@Component
class LegalServiceHelper {

    fun getPendingBillsDetailsData(records: JSONArray, transactionDate: String): List<PendingBillDetail> {
        val resultList = mutableListOf<PendingBillDetail>()

        for (i in 0 until records.length()) {
            val record = records.getJSONObject(i)

            val billDetail = mapToPendingBillDetail(record)

            billDetail?.let {
                val yM = extractYearMonth(it.submissionDate)
                val setMonthYear = extractYearMonth(transactionDate)

                if (setMonthYear != yM) {
                    resultList.add(it)
                }
            }
        }

        return resultList
    }


    private fun mapToPendingBillDetail(record: JSONObject): PendingBillDetail? {
        val opportunityName = record.optString("Opportunity_Name__c", "")
        val propertyCode = record.optString("Property_code__c", "")
        val submissionDate = record.optString("Submission_Date__c", "")
        val fixedCost = record.optDouble("Fixed_Cost__c", 0.0)
        val assignmentId = record.optString("Id", "")


        return if (submissionDate.isNotEmpty()) {
            PendingBillDetail(
                opportunityName = opportunityName,
                propertyCode = propertyCode,
                submissionDate = submissionDate,
                fixedCost = fixedCost,
                assignmentId = assignmentId
            )
        } else {
            null
        }
    }


    private fun extractYearMonth(date: String): String {
        return date.split("-").takeIf { it.size >= 2 }?.let {
            "${it[0]}-${it[1]}"
        } ?: ""
    }


    @Throws(ParseException::class)
    fun prepareLegalDocument(i: Int, lntAssignmentId: String?, legalDetails: LegalDetails): JSONObject {
        val updateDocAssignment = JSONObject()
        updateDocAssignment.put("Name", legalDetails.docNo?.get(i)?.docNo)
        updateDocAssignment.put("Description__c", legalDetails.docNo?.get(i)?.description)
        updateDocAssignment.put("Survey_No_Extent__c", legalDetails.docNo?.get(i)?.surveyNoExtent)
        updateDocAssignment.put("Land_area_sold_transferred_in_sq_ft__c", legalDetails.docNo?.get(i)?.landAreaSold)
        updateDocAssignment.put("Type_Of_Documents__c", legalDetails.docNo?.get(i)?.original)
        updateDocAssignment.put("Doc_to_be_collected__c", legalDetails.docNo?.get(i)?.docType)
        if (!legalDetails.docNo?.get(i)?.date.isInvalid()) {
            var date: String? = legalDetails.docNo?.get(i)?.date

            // Parse the ISO 8601 string with UTC 'Z'
            val odt = OffsetDateTime.parse(date)

            // Format into your desired pattern
            val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSSXXX")
            date = odt.format(formatter)

            updateDocAssignment.put("Date__c", date)
        }
        return updateDocAssignment.put("Legal__c", lntAssignmentId)
    }

    fun getUpdateRevisitDetailsData(
        updateLntAssignment: JSONObject,
        revisitDetails: RevisitDetails,
    ): JSONObject {
        updateLntAssignment.put("Date_of_Visit__c", revisitDetails.dateOfVisit)
        updateLntAssignment.put("Date_of_Report__c", revisitDetails.dateOfReport)
        updateLntAssignment.put(
            "Name_contact_number_of_the_person_who__c",
            revisitDetails.nameAndContactNumberOfThePersonWho
        )
        updateLntAssignment.put("Visitor_Contact_Number__c", revisitDetails.visitorContactNumber)
        updateLntAssignment.put("Construction_Stage__c", revisitDetails.constructionStage)
        updateLntAssignment.put("Construction__c", revisitDetails.constructionPercentage)
        updateLntAssignment.put(
            "Construction_is_as_per_provided_plans__c",
            revisitDetails.constructionIsAsPerProvidedPlans
        )
        updateLntAssignment.put(
            "Total_BUA_considered_on_Site_in_Sqft__c",
            revisitDetails.totalBUAConsideredOnSiteInSqft
        )
        updateLntAssignment.put("Latitude__c", revisitDetails.latitude)
        updateLntAssignment.put("Longitude__c", revisitDetails.longitude)
        updateLntAssignment.put("Remarks__c", revisitDetails.remark)
        updateLntAssignment.put(
            "Pace_of_construction_progress_with_detai__c",
            revisitDetails.paceOfConstructionProgressWithDetails
        )
        updateLntAssignment.put("Status_Findings_Report__c", revisitDetails.statusFindingsReport)
        updateLntAssignment.put(
            "If_Negative_Please_specify_the_reason__c",
            revisitDetails.ifNegativePleaseSpecifyTheReason
        )
        updateLntAssignment.put("Status__c", EnPropertyStatus.IN_PROGRESS.key)

        return updateLntAssignment
    }

    fun leggetUpdateLocalityDetailsData(
        updateLntAssignment: JSONObject,
        localityDetails: LocalityDetails
    ): JSONObject {
        with(localityDetails) {
            val fieldMappings = mapOf(
                "Approach_Road__c" to approchRoad,
                "Distance_From_City_Centre__c" to distanceFromCityCentre,
                "Distance_from_nearest_Railway_Station__c" to distanceFromNearestRailwayStation,
                "Water_Supply__c" to waterSupply,
                "Electricity_Supply__c" to electricitySupply,
                "Front_Side_Road_Width_IN_FEET__c" to frontSideRoadWidthInFeet,
                "Distance_from_nearest_Hospital__c" to distanceFromNearestHospital,
                "Distance_from_nearest_Bus_stand__c" to distanceFromNearestBusStand,
                "Drainage_Line_Connection__c" to drainageLineConnection,
                "Property_Tax__c" to propertyTax,
                "Proposed_Road_Widening__c" to proposedRoadWidening,
                "Explain_Proposed_Road_Widening_If_Yes__c" to explainProposedRoadWideningIfYes
            )

            fieldMappings.forEach { (key, value) ->
                updateLntAssignment.put(key, value)
            }

            updateLntAssignment.put("Status__c", EnPropertyStatus.IN_PROGRESS.key)
        }

        return updateLntAssignment
    }

    fun getUpdatePropertyDetailsData(
        updateLntAssignment: JSONObject,
        propertyDetails: PropertyDetails
    ): JSONObject {

        LoggerUtils.log("getUpdatePropertyDetailsData")

        updateLntAssignment.apply {
            put("North_As_per_document__c", propertyDetails.northAsPerDocument)
            put("North_As_per_site__c", propertyDetails.northAsPerSite)
            put("North_As_per_Plan__c", propertyDetails.northAsPerPlan)

            put("South_As_per_document__c", propertyDetails.southAsPerDocument)
            put("South_As_per_site__c", propertyDetails.southAsPerSite)
            put("South_As_per_Plan__c", propertyDetails.southAsPerPlan)

            put("East_As_per_document__c", propertyDetails.eastAsPerDocument)
            put("East_As_per_site__c", propertyDetails.eastAsPerSite)
            put("East_As_per_Plan__c", propertyDetails.eastAsPerPlan)

            put("West_As_per_document__c", propertyDetails.westAsPerDocument)
            put("West_As_per_site__c", propertyDetails.westAsPerSite)
            put("West_As_per_Plan__c", propertyDetails.westAsPerPlan)
        }

        updateLntAssignment.putConditionalWithFallback(
            "Boundaries_are_matching_FLAT__c", propertyDetails.boundariesAreMatchingFlat,
            "Boundaries_Matching_Flat_If_No__c", propertyDetails.boundariesAreMatchingFlatIfNo, "Yes"
        )

        updateLntAssignment.putConditionalWithFallback(
            "Boundaries_are_matching_Building__c", propertyDetails.boundariesAreMatchingBuilding,
            "Boundaries_Matching_Building_If_No__c", propertyDetails.boundariesAreMatchingBuildingIfNo, "Yes"
        )

        updateLntAssignment.putConditionalWithFallback(
            "Deviation_to_Plan__c", propertyDetails.deviationToPlan,
            "Deviation_to_Plan_If_Yes__c", propertyDetails.deviationToPlanIfYes, "No"
        )

        updateLntAssignment.putConditionalWithFallback(
            "Property_is_demarcated__c", propertyDetails.propertyIsDemarcated,
            "Property_is_demarcated_If_Yes__c", propertyDetails.propertyIsDemarcatedIfYes, "No"
        )

        updateLntAssignment.putConditionalWithFallback(
            "Is_the_property_within_Municipal_Limits__c", propertyDetails.isThePropertyWithinMunicipalLimits,
            "Is_the_property_Municipal_Limits_If_Yes__c", propertyDetails.isThePropertyWithinMunicipalLimitsIfYes, "No"
        )

        updateLntAssignment.put("Demolition_Risk__c", propertyDetails.demolitionRisk)
        updateLntAssignment.put("Sanctioned_Plan_Available__c", propertyDetails.sanctionedPlanAvailable)
        updateLntAssignment.put("Sanctioned_Approval_no__c", propertyDetails.sanctionedApprovalNo)
        updateLntAssignment.putIfNotEmpty("Sanctioned_Approval_date__c", propertyDetails.sanctionedApprovalDate)

        updateLntAssignment.put("Layout_Plan_Available__c", propertyDetails.layoutPlanAvailable)
        updateLntAssignment.put("Layout_Plan_Approval_no__c", propertyDetails.layoutPlanApprovalNo)
        updateLntAssignment.putIfNotEmpty("Layout_Plan_Approval_date__c", propertyDetails.layoutPlanApprovalDate)

        updateLntAssignment.put("NA_Permission_Available__c", propertyDetails.naPermissionAvailable)
        updateLntAssignment.put("NA_Permission_Approval_no__c", propertyDetails.naPermissionApprovalNo)
        updateLntAssignment.putIfNotEmpty("NA_Permission_Approval_date__c", propertyDetails.naPermissionApprovalDate)

        updateLntAssignment.put("RERA_Available__c", propertyDetails.reraAvailable)
        updateLntAssignment.put("RERA_Approval_no__c", propertyDetails.reraApprovalNo)
        updateLntAssignment.putIfNotEmpty("RERA_Approval_date__c", propertyDetails.reraApprovalDate)

        updateLntAssignment.put("Sub_Plotting_Plan_Available__c", propertyDetails.subPlottingPlanAvailable)
        updateLntAssignment.put("Sub_Plotting_Plan_Approval_no__c", propertyDetails.subPlottingPlanApprovalNo)
        updateLntAssignment.putIfNotEmpty("Sub_Plotting_Plan_Approval_date__c", propertyDetails.subPlottingPlanApprovalDate)

        updateLntAssignment.putConditionalWithFallback(
            "Property_is_easily_identifiable__c", propertyDetails.propertyIsEasilyIdentifiable,
            "Property_is_easily_identifiable_If_Yes__c", propertyDetails.propertyIsEasilyIdentifiableIfYes, "No"
        )

        updateLntAssignment.put("Status__c", "In-progress")

        LoggerUtils.log("UpdatePropertyDetailsData - $updateLntAssignment")
        return updateLntAssignment
    }

    fun getUpdateStructuralDetailsData(
        updateLntAssignment: JSONObject,
        structuralDetails: StructuralDetails
    ): JSONObject {
        val typeOfStructure = structuralDetails.typeOfStructure?.joinToString(";") ?: ""

        return updateLntAssignment.apply {
            put("Type_of_Structure__c", typeOfStructure)
            put("Property_Age__c", structuralDetails.propertyAge)
            put("Estimated_Status__c", structuralDetails.estimatedStatus)
            put("No_of_Total_Floors__c", structuralDetails.noOfFloors)
            put("Quality_of_Construction__c", structuralDetails.qualityOfConstruction)
            put("No_of_Units_Inventory__c", structuralDetails.noOfUnits)
            put("Configuration__c", structuralDetails.configuration)
            put("Distress_Value__c", structuralDetails.distressValue)
            put("Ownership_type__c", structuralDetails.onershipType)
            put("Realizable_Value__c", structuralDetails.realizableValue)
            put("Govt_guideline_Value__c", structuralDetails.govtGuidelineValue)
            put("Estimate_Amount_shared_by_customer__c", structuralDetails.estimatedAmtSharedByCustomer)
            put("Estimate_Amount_recommended__c", structuralDetails.estimatedAmtSharedByValuer)
            put("List_of_Documents__c", structuralDetails.listOfDocuments)
            put("Reference_Name_and_Contact__c", structuralDetails.referenceNameAndContact)
            put("Further_documentation_that_needs__c", structuralDetails.futherDocumentationNeeds)
            put("Remarks__c", structuralDetails.remarks)

            put("Land_Area_as_per_doc_Plan_in_sq_ft__c", structuralDetails.lAreaP)
            put("Land_Area_as_per_doc_Actuals_in_sq_ft__c", structuralDetails.lAreaA)
            put("Land_Area_as_per_doc_Rate_per_sq_ft__c", structuralDetails.lRate)
            put("Land_Area_as_per_doc_TV_as_per_plan__c", structuralDetails.lTotalP)
            put("Land_Area_as_per_doc_TV_as_per_actuals__c", structuralDetails.lTotalA)

            for (i in 0..4) {
                val prefix = when (i) {
                    0 -> "Ground"
                    1 -> "First"
                    2 -> "Second"
                    3 -> "Third"
                    4 -> "Fourth"
                    else -> ""
                }

                updateLntAssignment.put("${prefix}_Floor_Plan_in_sq_ft__c", getPropertyValue(structuralDetails, "areaP_$i"))
                updateLntAssignment.put("${prefix}_Floor_Actuals_in_sq_ft__c", getPropertyValue(structuralDetails, "areaA_$i"))
                updateLntAssignment.put("${prefix}_Floor_Rate_per_sq_ft__c", getPropertyValue(structuralDetails, "rate_$i"))
                updateLntAssignment.put("${prefix}_Floor_TV_as_per_plan__c", getPropertyValue(structuralDetails, "totalP_$i"))
                updateLntAssignment.put("${prefix}_Floor_TV_as_per_actuals__c", getPropertyValue(structuralDetails, "totalA_$i"))
            }

            put("Amenities_Other_Charges_As_Per_Plan__c", structuralDetails.areaP_5)
            put("Amenities_Other_Charges_Actuals__c", structuralDetails.areaA_5)
            put("Amenities_Other_Charges_Rate__c", structuralDetails.rate_5)
            put("Amenities_Other_Charges_Total_Value_Plan__c", structuralDetails.totalP_5)
            put("Amenities_Other_Charges_Total_Actuals__c", structuralDetails.totalA_5)

            put("Total_BUA__c", structuralDetails.totalBUA)
            put("Total_Area_Actuals__c", structuralDetails.totalAreaActuals)
            put("Total_Value_Plan__c", structuralDetails.totals)
            put("Total_Value_Actuals__c", structuralDetails.totalActuals)

            put("Built_up_Area_As_per_Agreement_in_sqft__c", structuralDetails.builtAreaAsPerAgreement)
            put("Built_up_Area_As_per_Measurement_in_sqft__c", structuralDetails.builtAreaAsPerMeasurement)
            put("Built_up_Area_As_per_Plan_in_sqft__c", structuralDetails.builtAreaAsPerPlan)
            put("Carpet_area_As_per_Agreement_in_sqft__c", structuralDetails.carpetAreaAsPerAgreement)
            put("Carpet_area_As_per_Measurement_in_sqft__c", structuralDetails.carpetAreaAsPerMeasurement)
            put("Carpet_area_As_per_Plan_in_sqft__c", structuralDetails.carpetAreaAsPerPlan)

            put("Built_up_area_considered_Area_in_Sft__c", structuralDetails.builtUpAreaConsideredArea)
            put("Built_up_area_considered_Rate_per_sft__c", structuralDetails.builtUpAreaConsideredRate)
            put("Built_up_area_considered_Value__c", structuralDetails.builtUpAreaConsideredTotalValue)
            put("Carpet_area_considered_Area_in_Sft__c", structuralDetails.carpetAreaConsideredArea)
            put("Carpet_area_considered_Rate_per_sft__c", structuralDetails.carpetAreaConsideredRate)
            put("Carpet_area_considered_Value__c", structuralDetails.carpetAreaConsideredTotalValue)

            put("Other_Charges_Area_in_Sft__c", structuralDetails.otherChargesConsideredArea)
            put("Other_Charges_Rate_per_sft__c", structuralDetails.otherChargesConsideredRate)
            put("Other_Charges_Value__c", structuralDetails.otherChargesConsideredTotalValue)

            put("Car_Parking_Area_in_Sft__c", structuralDetails.carParkingConsideredArea)
            put("Car_Parking_Rate_per_sft__c", structuralDetails.carParkingConsideredRate)
            put("Car_Parking_Value__c", structuralDetails.carParkingConsideredTotalValue)

            put("Rate_Per_Square_Feet__c", structuralDetails.ratePerSquareFeet)
            put("Rate_Per_Square_Feet_Based_on_selection__c", structuralDetails.ratePerSquareFeetBasedOnSelection)
            put("Actual_FSI__c", structuralDetails.actualFSI)
            put("Approved_FSI__c", structuralDetails.approvedFSI)
            put("Paid_FSI__c", structuralDetails.paidFSI)

            put("Market_Total_Value__c", structuralDetails.marketTotalValue)
            put("Status__c", "In-progress")
        }.also {
            LoggerUtils.log("Structure Details Data : $it")
        }
    }



    private fun JSONObject.putIfNotEmpty(key: String, value: String?) {
        if (!value.isNullOrBlank()) {
            this.put(key, value)
        }
    }

    private fun JSONObject.putConditionalWithFallback(
        key: String,
        value: String?,
        fallbackKey: String,
        fallbackValue: String?,
        positiveMatch: String
    ) {
        this.put(key, value)
        if (!value.equals(positiveMatch, ignoreCase = true)) {
            this.put(fallbackKey, fallbackValue)
        }
    }

    fun getPropertyValue(dto: Any, propertyName: String): Any? {
        return dto::class.memberProperties
            .firstOrNull { it.name == propertyName }
            ?.getter
            ?.call(dto)
    }

}