package com.homefirstindia.lnt.dto

import com.fasterxml.jackson.databind.ObjectMapper
import com.homefirstindia.lnt.manager.SfManager
import org.json.JSONArray
import org.json.JSONObject


class LNTAssignment {
    var recordTypeId: String? = null
    var typeOfLoan: String? = null
    var occupancyStatus: Array<String?>? = null
    var builderType: String? = null
    var latitude: String? = null
    var longitude: String? = null
    var propertyRecordType: String? = null
    var propAddressPerDocument: String? = null
    var zone: String? = null
    var microMarket: String? = null
    var usageOfProperty: String? = null
    var plotId: String? = null
    var projectAddress: String? = null
    var projectCity: String? = null
    var projectState: String? = null
    var projectPinCode: String? = null
    var approchRoad: String? = null
    var proposedRoadWidening: String? = null
    var distanceFromCityCentre: String? = null
    var distanceFromNearestRailwayStation: String? = null
    var waterSupply: String? = null
    var electricitySupply: String? = null
    var frontSideRoadWidthInFeet: String? = null
    var explainProposedRoadWideningIfYes: String? = null
    var distanceFromNearestHospital: String? = null
    var distanceFromNearestBusStand: String? = null
    var drainageLineConnection: String? = null
    var propertyTax: String? = null
    var northAsPerDocument: String? = null
    var northAsPerSite: String? = null
    var northAsPerPlan: String? = null
    var southAsPerDocument: String? = null
    var southAsPerPlan: String? = null
    var southAsPerSite: String? = null
    var eastAsPerDocument: String? = null
    var eastAsPerPlan: String? = null
    var eastAsPerSite: String? = null
    var westAsPerDocument: String? = null
    var westAsPerPlan: String? = null
    var westAsPerSite: String? = null
    var boundariesAreMatchingFlat: String? = null
    var boundariesAreMatchingFlatIfNo: String? = null
    var boundariesAreMatchingBuilding: String? = null
    var boundariesAreMatchingBuildingIfNo: String? = null
    var deviationToPlan: String? = null
    var deviationToPlanIfYes: String? = null
    var propertyIsDemarcated: String? = null
    var propertyIsDemarcatedIfYes: String? = null
    var propertyIsEasilyIdentifiable: String? = null
    var propertyIsEasilyIdentifiableIfYes: String? = null
    var isThePropertyWithinMunicipalLimits: String? = null
    var isThePropertyWithinMunicipalLimitsIfYes: String? = null
    var isPropertyOnLease: String? = null
    var demolitionRisk: String? = null
    var sanctionedPlanAvailable: String? = null
    var sanctionedApprovalNo: String? = null
    var sanctionedApprovalDate: String? = null
    var layoutPlanAvailable: String? = null
    var layoutPlanApprovalNo: String? = null
    var layoutPlanApprovalDate: String? = null
    var naPermissionAvailable: String? = null
    var naPermissionApprovalNo: String? = null
    var naPermissionApprovalDate: String? = null
    var reraAvailable: String? = null
    var reraApprovalNo: String? = null
    var reraApprovalDate: String? = null
    var subPlottingPlanAvailable: String? = null
    var subPlottingPlanApprovalNo: String? = null
    var subPlottingPlanApprovalDate: String? = null
    var typeOfStructure: Array<String?>? = null
    var propertyAge: String? = null
    var estimatedStatus: String? = null
    var noOfFloors: String? = null
    var qualityOfConstruction: String? = null
    var noOfUnits: String? = null
    var configuration: String? = null
    var distressValue: String? = null
    var onershipType: String? = null
    var realizableValue: String? = null
    var govtGuidelineValue: String? = null
    var estimatedAmtSharedByCustomer: String? = null
    var estimatedAmtSharedByValuer: String? = null
    var listOfDocuments: String? = null
    var referenceNameAndContact: String? = null
    var futherDocumentationNeeds: String? = null
    var remarks: String? = null
    var lAreaP: String? = null
    var lAreaA: String? = null
    var lRate: String? = null
    var lTotalP: String? = null
    var lTotalA: String? = null
    var areaP_0: String? = null
    var areaA_0: String? = null
    var rate_0: String? = null
    var totalP_0: String? = null
    var totalA_0: String? = null
    var areaP_1: String? = null
    var areaA_1: String? = null
    var rate_1: String? = null
    var totalP_1: String? = null
    var totalA_1: String? = null
    var areaP_2: String? = null
    var areaA_2: String? = null
    var rate_2: String? = null
    var totalP_2: String? = null
    var totalA_2: String? = null
    var areaP_3: String? = null
    var areaA_3: String? = null
    var rate_3: String? = null
    var totalP_3: String? = null
    var totalA_3: String? = null
    var areaP_4: String? = null
    var areaA_4: String? = null
    var rate_4: String? = null
    var totalP_4: String? = null
    var totalA_4: String? = null
    var areaP_5: String? = null
    var areaA_5: String? = null
    var rate_5: String? = null
    var totalP_5: String? = null
    var totalA_5: String? = null
    var totals: String? = null
    var totalBUA: String? = null
    var totalActuals: String? = null
    var totalAreaActuals: String? = null
    var builtAreaAsPerAgreement: String? = null
    var builtAreaAsPerMeasurement: String? = null
    var builtAreaAsPerPlan: String? = null
    var carpetAreaAsPerAgreement: String? = null
    var carpetAreaAsPerMeasurement: String? = null
    var carpetAreaAsPerPlan: String? = null
    var builtUpAreaConsideredArea: String? = null
    var builtUpAreaConsideredRate: String? = null
    var builtUpAreaConsideredTotalValue: String? = null
    var carpetAreaConsideredArea: String? = null
    var carpetAreaConsideredRate: String? = null
    var carpetAreaConsideredTotalValue: String? = null
    var otherChargesConsideredArea: String? = null
    var otherChargesConsideredRate: String? = null
    var otherChargesConsideredTotalValue: String? = null
    var carParkingConsideredArea: String? = null
    var carParkingConsideredRate: String? = null
    var carParkingConsideredTotalValue: String? = null
    var ratePerSquareFeet: String? = null
    var ratePerSquareFeetBasedOnSelection: String? = null
    var fixedCost: String? = null
    var actualFSI: String? = null
    var approvedFSI: String? = null
    var paidFSI: String? = null
    var mixed: String? = null
    var nameOfTheBuilder: String? = null
    var marketTotalValue: String? = null
    var amount: String? = null
    var addCost: String? = null
    var extraCost: String? = null

    var mode: String? = null

    var visitCharges: String? = null

    var northSide: String? = null
    var southSide: String? = null
    var eastSide: String? = null
    var westSide: String? = null
    var diemention: String? = null

    var breadth: String? = null
    var area: String? = null
    var latestMutation: String? = null
    var isTheTitleClear: String? = null
    var encumbrances: String? = null
    var minorInterest: String? = null
    var sarfaesiApplicable: String? = null
    var provisionOfThe1976: String? = null
    var anyCountCaseTillDate: String? = null
    var nonAgriculture: String? = null
    var legalRemarks: String? = null
    var paymentToBeMade: String? = null
    var propertyOwnerName: String? = null
    var currentOwnerOfTheProperty: String? = null
    var propertyAddressAsPerLegal: String? = null

    var dateOfVisit: String? = null
    var dateOfReport: String? = null
    var nameAndContactNumberOfThePersonWho: String? = null
    var visitorContactNumber: String? = null
    var constructionStage: String? = null
    var constructionPercentage: String? = null
    var constructionIsAsPerProvidedPlans: String? = null
    var totalBUAConsideredOnSiteInSqft: String? = null
    var remark: String? = null
    var paceOfConstructionProgressWithDetails: String? = null
    var statusFindingsReport: String? = null
    var ifNegativePleaseSpecifyTheReason: String? = null
    var documentDetails: ArrayList<TitleNDocument>? = null

    fun initTechAssignmentForSF(jsonData: JSONObject?): LNTAssignment {
        if (null != jsonData) {
            if (jsonData.optJSONObject("Property__r") != null) typeOfLoan =
                jsonData.optJSONObject("Property__r").optString("Product_Type__c", "")

            recordTypeId = jsonData.optString("RecordTypeId")

            val occupancyStatusList = jsonData.optString("Occupancy_Status__c", "")
            var size = if (occupancyStatusList.split("[;]".toRegex()).dropLastWhile { it.isEmpty() }
                    .toTypedArray().size > 0) occupancyStatusList.split("[;]".toRegex()).dropLastWhile { it.isEmpty() }
                .toTypedArray().size else 1
            var occupancyList = arrayOfNulls<String>(size)

            if (occupancyStatusList.length > 1) occupancyList =
                occupancyStatusList.split("[;]".toRegex()).dropLastWhile { it.isEmpty() }.toTypedArray()
            else occupancyList[0] = occupancyStatusList

            occupancyStatus = occupancyList

            builderType = jsonData.optString("Builder_Type__c", "")

            latitude = jsonData.optString("Geo_coordinates__Latitude__s", "")
            longitude = jsonData.optString("Geo_coordinates__Longitude__s", "")
            val propRecordType = jsonData.optString("Property_Record_Type__c", "")

            if (propRecordType.contains("Individual")) propertyRecordType = "Individual"
            else propertyRecordType = "Builder"

            propAddressPerDocument = jsonData.optString("Property_Address_as_per_Document__c", "")
            zone = jsonData.optString("Zone__c", "")
            microMarket = jsonData.optString("Micro_Market__c", "")
            usageOfProperty = jsonData.optString("Usage_of_Property__c", "")
            plotId = jsonData.optString("Plot_ID__c", "")
            projectAddress = jsonData.optString("Project_Address__c", "")
            projectCity = jsonData.optString("Project_City__c", "")
            projectState = jsonData.optString("Project_State__c", "")
            projectPinCode = jsonData.optString("Project_Pin_Code__c", "")
            approchRoad = jsonData.optString("Approach_Road__c", "")
            proposedRoadWidening = jsonData.optString("Proposed_Road_Widening__c", "")
            distanceFromCityCentre = jsonData.optString("Distance_From_City_Centre__c", "")
            distanceFromNearestRailwayStation = jsonData.optString("Distance_from_nearest_Railway_Station__c", "")
            waterSupply = jsonData.optString("Water_Supply__c", "")
            electricitySupply = jsonData.optString("Electricity_Supply__c", "")
            frontSideRoadWidthInFeet = jsonData.optString("Front_Side_Road_Width_IN_FEET__c", "")
            explainProposedRoadWideningIfYes = jsonData.optString("Explain_Proposed_Road_Widening_If_Yes__c", "")
            distanceFromNearestHospital = jsonData.optString("Distance_from_nearest_Hospital__c", "")
            distanceFromNearestBusStand = jsonData.optString("Distance_from_nearest_Bus_stand__c", "")
            drainageLineConnection = jsonData.optString("Drainage_Line_Connection__c", "")
            propertyTax = jsonData.optString("Property_Tax__c", "")
            northAsPerDocument = jsonData.optString("North_As_per_document__c", "")
            northAsPerSite = jsonData.optString("North_As_per_site__c", "")
            northAsPerPlan = jsonData.optString("North_As_per_Plan__c", "")
            southAsPerDocument = jsonData.optString("South_As_per_document__c", "")
            southAsPerPlan = jsonData.optString("South_As_per_Plan__c", "")
            southAsPerSite = jsonData.optString("South_As_per_site__c", "")
            eastAsPerDocument = jsonData.optString("East_As_per_document__c", "")
            eastAsPerPlan = jsonData.optString("East_As_per_Plan__c", "")
            eastAsPerSite = jsonData.optString("East_As_per_site__c", "")
            westAsPerDocument = jsonData.optString("West_As_per_document__c", "")
            westAsPerPlan = jsonData.optString("West_As_per_Plan__c", "")
            westAsPerSite = jsonData.optString("West_As_per_site__c", "")
            boundariesAreMatchingFlat = jsonData.optString("Boundaries_are_matching_FLAT__c", "")
            boundariesAreMatchingFlatIfNo = jsonData.optString("Boundaries_Matching_Flat_If_No__c", "")
            boundariesAreMatchingBuilding = jsonData.optString("Boundaries_are_matching_Building__c", "")
            boundariesAreMatchingBuildingIfNo = jsonData.optString("Boundaries_Matching_Building_If_No__c", "")
            deviationToPlan = jsonData.optString("Deviation_to_Plan__c", "")
            deviationToPlanIfYes = jsonData.optString("Deviation_to_Plan_If_Yes__c", "")
            propertyIsDemarcated = jsonData.optString("Property_is_demarcated__c", "")
            propertyIsDemarcatedIfYes = jsonData.optString("Property_is_demarcated_If_Yes__c", "")
            propertyIsEasilyIdentifiable = jsonData.optString("Property_is_easily_identifiable__c", "")
            propertyIsEasilyIdentifiableIfYes = jsonData.optString("Property_is_easily_identifiable_If_Yes__c", "")
            isThePropertyWithinMunicipalLimits = jsonData.optString("Is_the_property_within_Municipal_Limits__c", "")
            isThePropertyWithinMunicipalLimitsIfYes = jsonData.optString(
                "Is_the_property_Municipal_Limits_If_Yes__c",
                ""
            )
            isPropertyOnLease = jsonData.optString("Is_property_on_Lease__c", "")
            demolitionRisk = jsonData.optString("Demolition_Risk__c", "")
            sanctionedPlanAvailable = jsonData.optString("Sanctioned_Plan_Available__c", "")
            sanctionedApprovalNo = jsonData.optString("Sanctioned_Approval_no__c", "")
            sanctionedApprovalDate = jsonData.optString("Sanctioned_Approval_date__c", "")
            layoutPlanAvailable = jsonData.optString("Layout_Plan_Available__c", "")
            layoutPlanApprovalNo = jsonData.optString("Layout_Plan_Approval_no__c", "")
            layoutPlanApprovalDate = jsonData.optString("Layout_Plan_Approval_date__c", "")
            naPermissionAvailable = jsonData.optString("NA_Permission_Available__c", "")
            naPermissionApprovalNo = jsonData.optString("NA_Permission_Approval_no__c", "")
            naPermissionApprovalDate = jsonData.optString("NA_Permission_Approval_date__c", "")
            reraAvailable = jsonData.optString("RERA_Available__c", "")
            reraApprovalNo = jsonData.optString("RERA_Approval_no__c", "")
            reraApprovalDate = jsonData.optString("RERA_Approval_date__c", "")
            subPlottingPlanAvailable = jsonData.optString("Sub_Plotting_Plan_Available__c", "")
            subPlottingPlanApprovalNo = jsonData.optString("Sub_Plotting_Plan_Approval_no__c", "")
            subPlottingPlanApprovalDate = jsonData.optString("Sub_Plotting_Plan_Approval_date__c", "")

            val typeOfStructureRecord = jsonData.optString("Type_of_Structure__c", "")
            size = if (typeOfStructureRecord.split("[;]".toRegex()).dropLastWhile { it.isEmpty() }
                    .toTypedArray().size > 0) typeOfStructureRecord.split("[;]".toRegex())
                .dropLastWhile { it.isEmpty() }.toTypedArray().size else 1
            var typeOfStructureList = arrayOfNulls<String>(size)

            if (typeOfStructureRecord.length > 1) typeOfStructureList =
                typeOfStructureRecord.split("[;]".toRegex()).dropLastWhile { it.isEmpty() }.toTypedArray()
            else typeOfStructureList[0] = typeOfStructureRecord

            typeOfStructure = typeOfStructureList
            propertyAge = jsonData.optString("Property_Age__c", "")
            estimatedStatus = jsonData.optString("Estimated_Status__c", "")
            noOfFloors = jsonData.optString("No_of_Total_Floors__c", "")
            qualityOfConstruction = jsonData.optString("Quality_of_Construction__c", "")
            noOfUnits = jsonData.optString("No_of_Units_Inventory__c", "")
            configuration = jsonData.optString("Configuration__c", "")
            distressValue = jsonData.optString("Distress_Value__c", "")
            onershipType = jsonData.optString("Ownership_type__c", "")
            realizableValue = jsonData.optString("Realizable_Value__c", "")
            govtGuidelineValue = jsonData.optString("Govt_guideline_Value__c", "")
            estimatedAmtSharedByCustomer = jsonData.optString("Estimate_Amount_shared_by_customer__c", "")
            estimatedAmtSharedByValuer = jsonData.optString("Estimate_Amount_recommended__c", "")
            listOfDocuments = jsonData.optString("List_of_Documents__c", "")
            referenceNameAndContact = jsonData.optString("Reference_Name_and_Contact__c", "")
            futherDocumentationNeeds = jsonData.optString("Further_documentation_that_needs__c", "")
            remarks = jsonData.optString("Remarks__c", "")
            lAreaP = jsonData.optString("Land_Area_as_per_doc_Plan_in_sq_ft__c", "")
            lAreaA = jsonData.optString("Land_Area_as_per_doc_Actuals_in_sq_ft__c", "")
            lRate = jsonData.optString("Land_Area_as_per_doc_Rate_per_sq_ft__c", "")
            lTotalP = jsonData.optString("Land_Area_as_per_doc_TV_as_per_plan__c", "")
            lTotalA = jsonData.optString("Land_Area_as_per_doc_TV_as_per_actuals__c", "")
            areaP_0 = jsonData.optString("Ground_Floor_Plan_in_sq_ft__c", "")
            areaA_0 = jsonData.optString("Ground_Floor_Actuals_in_sq_ft__c", "")
            rate_0 = jsonData.optString("Ground_Floor_Rate_per_sq_ft__c", "")
            totalP_0 = jsonData.optString("Ground_Floor_TV_as_per_plan__c", "")
            totalA_0 = jsonData.optString("Ground_Floor_TV_as_per_actuals__c", "")
            areaP_1 = jsonData.optString("First_Floor_Plan_in_sq_ft__c", "")
            areaA_1 = jsonData.optString("First_Floor_Actuals_in_sq_ft__c", "")
            rate_1 = jsonData.optString("First_Floor_Rate_per_sq_ft__c", "")
            totalP_1 = jsonData.optString("First_Floor_TV_as_per_plan__c", "")
            totalA_1 = jsonData.optString("First_Floor_TV_as_per_actuals__c", "")
            areaP_2 = jsonData.optString("Second_Floor_Plan_in_sq_ft__c", "")
            areaA_2 = jsonData.optString("Second_Floor_Actuals_in_sq_ft__c", "")
            rate_2 = jsonData.optString("Second_Floor_Rate_per_sq_ft__c", "")
            totalP_2 = jsonData.optString("Second_Floor_TV_as_per_plan__c", "")
            totalA_2 = jsonData.optString("Second_Floor_TV_as_per_actuals__c", "")
            areaP_3 = jsonData.optString("Third_Floor_Plan_in_sq_ft__c", "")
            areaA_3 = jsonData.optString("Third_Floor_Actuals_in_sq_ft__c", "")
            rate_3 = jsonData.optString("Third_Floor_Rate_per_sq_ft__c", "")
            totalP_3 = jsonData.optString("Third_Floor_TV_as_per_plan__c", "")
            totalA_3 = jsonData.optString("Third_Floor_TV_as_per_actuals__c", "")
            areaP_4 = jsonData.optString("Fourth_Floor_Plan_in_sq_ft__c", "")
            areaA_4 = jsonData.optString("Fourth_Floor_Actuals_in_sq_ft__c", "")
            rate_4 = jsonData.optString("Fourth_Floor_Rate_per_sq_ft__c", "")
            totalP_4 = jsonData.optString("Fourth_Floor_TV_as_per_plan__c", "")
            totalA_4 = jsonData.optString("Fourth_Floor_TV_as_per_actuals__c", "")
            areaP_5 = jsonData.optString("Amenities_Other_Charges_As_Per_Plan__c", "")
            areaA_5 = jsonData.optString("Amenities_Other_Charges_Actuals__c", "")
            rate_5 = jsonData.optString("Amenities_Other_Charges_Rate__c", "")
            totalP_5 = jsonData.optString("Amenities_Other_Charges_Total_Value_Plan__c", "")
            totalA_5 = jsonData.optString("Amenities_Other_Charges_Total_Actuals__c", "")
            totals = jsonData.optString("Total_Value_Plan__c", "")
            totalBUA = jsonData.optString("Total_BUA__c", "")
            totalActuals = jsonData.optString("Total_Value_Actuals__c", "")
            totalAreaActuals = jsonData.optString("Total_Area_Actuals__c", "")
            builtAreaAsPerAgreement = jsonData.optString("Built_up_Area_As_per_Agreement_in_sqft__c", "")
            builtAreaAsPerMeasurement = jsonData.optString("Built_up_Area_As_per_Measurement_in_sqft__c", "")
            builtAreaAsPerPlan = jsonData.optString("Built_up_Area_As_per_Plan_in_sqft__c", "")
            carpetAreaAsPerAgreement = jsonData.optString("Carpet_area_As_per_Agreement_in_sqft__c", "")
            carpetAreaAsPerMeasurement = jsonData.optString("Carpet_area_As_per_Measurement_in_sqft__c", "")
            carpetAreaAsPerPlan = jsonData.optString("Carpet_area_As_per_Plan_in_sqft__c", "")
            builtUpAreaConsideredArea = jsonData.optString("Built_up_area_considered_Area_in_Sft__c", "")
            builtUpAreaConsideredRate = jsonData.optString("Built_up_area_considered_Rate_per_sft__c", "")
            builtUpAreaConsideredTotalValue = jsonData.optString("Built_up_area_considered_Value__c", "")
            carpetAreaConsideredArea = jsonData.optString("Carpet_area_considered_Area_in_Sft__c", "")
            carpetAreaConsideredRate = jsonData.optString("Carpet_area_considered_Rate_per_sft__c", "")
            carpetAreaConsideredTotalValue = jsonData.optString("Carpet_area_considered_Value__c", "")
            otherChargesConsideredArea = jsonData.optString("Other_Charges_Area_in_Sft__c", "")
            otherChargesConsideredRate = jsonData.optString("Other_Charges_Rate_per_sft__c", "")
            otherChargesConsideredTotalValue = jsonData.optString("Other_Charges_Value__c", "")
            carParkingConsideredArea = jsonData.optString("Car_Parking_Area_in_Sft__c", "")
            carParkingConsideredRate = jsonData.optString("Car_Parking_Rate_per_sft__c", "")
            carParkingConsideredTotalValue = jsonData.optString("Car_Parking_Value__c", "")
            ratePerSquareFeet = jsonData.optString("Rate_Per_Square_Feet__c", "")
            ratePerSquareFeetBasedOnSelection = jsonData.optString("Rate_Per_Square_Feet_Based_on_selection__c", "")
            fixedCost = jsonData.optString("Fixed_Cost__c", "")
            actualFSI = jsonData.optString("Actual_FSI__c", "")
            approvedFSI = jsonData.optString("Approved_FSI__c", "")
            paidFSI = jsonData.optString("Paid_FSI__c", "")
            mixed = jsonData.optString("Zone_If_Mixed__c", "")
            nameOfTheBuilder = jsonData.optString("Name_of_the_builder__c", "")
            marketTotalValue = jsonData.optString("Market_Total_Value__c", "")
            amount = jsonData.optString("Fixed_Cost__c", "")
            mode = "Technical"
            addCost = ""
            extraCost = ""
        }

        return this
    }

    @Throws(Exception::class)
    fun initLegalAssignmentForSF(jsonData: JSONObject?, sfManager: SfManager, id: String?): LNTAssignment {
        if (null != jsonData) {
            if (jsonData.optJSONObject("Property__r") != null) typeOfLoan =
                jsonData.optJSONObject("Property__r").optString("Product_Type__c", "")

            propertyOwnerName = jsonData.optString("Property_Owner_Name__c", "")
            currentOwnerOfTheProperty = jsonData.optString("Current_Owner_of_the_Property__c", "")
            propertyAddressAsPerLegal = jsonData.optString("Property_Address_as_per_Document__c", "")
            northSide = jsonData.optString("North_Side__c", "")
            southSide = jsonData.optString("South_Side__c", "")
            eastSide = jsonData.optString("East_Side__c", "")
            westSide = jsonData.optString("West_Side__c", "")
            diemention = jsonData.optString("Length__c", "")
            breadth = jsonData.optString("Dimension__c", "")
            area = jsonData.optString("Area__c", "")
            latestMutation = jsonData.optString("Latest_Mutation__c", "")
            isTheTitleClear = jsonData.optString("Is_the_Title_Clear_valid_and_marketable__c", "")
            encumbrances = jsonData.optString("Is_the_property_free_from_encumb_Litig__c", "")
            minorInterest = jsonData.optString("Minor_Interest__c", "")
            sarfaesiApplicable = jsonData.optString("Sarfaesi_applicable__c", "")
            provisionOfThe1976 = jsonData.optString("Provisions_of_the_ULC_Act_1976__c", "")
            isPropertyOnLease = jsonData.optString("Is_property_on_Lease__c", "")
            zone = jsonData.optString("Reserve_Zone__c", "")
            anyCountCaseTillDate = jsonData.optString("Any_court_case_till_date__c", "")
            nonAgriculture = jsonData.optString("Non_Agriculture_Conversion__c", "")
            fixedCost = jsonData.optString("Fixed_Cost__c", "")
            amount = jsonData.optString("Fixed_Amount__c", "")
            legalRemarks = jsonData.optString("Remarks__c", "")
            paymentToBeMade = jsonData.optString("Payment_To_Be_Made__c", "")
            nameOfTheBuilder = jsonData.optString("Property_Address_as_per_Document__c", "")
            mode = "Legal"
            addCost = ""
            extraCost = ""

            val records = sfManager.getLNTLegalDetailsByIdJsonData(id)


//            documentDetails = records


        }
        return this
    }

    fun initRevisitAssignmentForSF(jsonData: JSONObject?): LNTAssignment {
        if (null != jsonData) {
            dateOfVisit = jsonData.optString("Date_of_Visit__c", "")
            dateOfReport = jsonData.optString("Date_of_Report__c", "")
            nameAndContactNumberOfThePersonWho = jsonData.optString("Name_contact_number_of_the_person_who__c", "")
            visitorContactNumber = jsonData.optString("Visitor_Contact_Number__c", "")
            constructionStage = jsonData.optString("Construction_Stage__c", "")
            constructionPercentage = jsonData.optString("Construction__c", "")
            constructionIsAsPerProvidedPlans = jsonData.optString("Construction_is_as_per_provided_plans__c", "")
            totalBUAConsideredOnSiteInSqft = jsonData.optString("Total_BUA_considered_on_Site_in_Sqft__c", "")
            latitude = jsonData.optString("Latitude__c", "")
            longitude = jsonData.optString("Longitude__c", "")
            remark = jsonData.optString("Remarks__c", "")
            paceOfConstructionProgressWithDetails =
                jsonData.optString("Pace_of_construction_progress_with_detai__c", "")
            statusFindingsReport = jsonData.optString("Status_Findings_Report__c", "")
            ifNegativePleaseSpecifyTheReason = jsonData.optString("If_Negative_Please_specify_the_reason__c", "")
            latitude = jsonData.optString("Latitude__c", "")
            longitude = jsonData.optString("Longitude__c", "")

            fixedCost = jsonData.optString("Fixed_Cost__c", "")
            amount = jsonData.optString("Fixed_Amount__c", "")
            mode = "Revisit"

            val provider = jsonData.optJSONObject("L_T_Service_Provider__r")

            if (provider != null) {
                visitCharges = provider.optString("Re_Visit_Charges__c", null)
            }
        }
        return this
    }
}