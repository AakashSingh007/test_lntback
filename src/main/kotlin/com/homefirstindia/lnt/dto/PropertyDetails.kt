package com.homefirstindia.lnt.dto

class PropertyDetails {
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
    var boundariesAreMatchingBuilding: String? = null
    var deviationToPlan: String? = null

    var propertyIsDemarcated: String? = null
    var propertyIsEasilyIdentifiable: String? = null
    var isThePropertyWithinMunicipalLimits: String? = null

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

    var deviationToPlanIfYes: String? = null
    var boundariesAreMatchingFlatIfNo: String? = null
    var boundariesAreMatchingBuildingIfNo: String? = null

    var isThePropertyWithinMunicipalLimitsIfYes: String? = null
    var propertyIsDemarcatedIfYes: String? = null
    var propertyIsEasilyIdentifiableIfYes: String? = null
}

class StructuralDetails {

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

    var actualFSI: String? = null
    var approvedFSI: String? = null
    var paidFSI: String? = null

    var marketTotalValue: String? = null

}

class BillingDetails {
    var lntAssignmentId: String? = null
    var lntAssignmentType: String? = null
    var addCost: String? = null
    var extraCost: String? = null
    var fixedCost: String? = null
    var revisitCharges: String? = null
}