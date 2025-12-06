package com.homefirstindia.lnt.model.forms

data class LegalReport (

    val customerName: String,
    val propCode: String,
    val propertyAddress: String,

    // Boundaries
    val boundaryEast: String,
    val boundaryWest: String,
    val boundaryNorth: String,
    val boundarySouth: String,

    // Part II: Documents Submitted
    val submittedDocs: List<SubmittedDocItem>,

    // Title Flow Summary
    val titleFlowSummary: List<TitleFlowItem>,

    // Detailed flow text
    val detailedTitleFlow: String,

    // Evidence of title
    val evidenceOfTitle: String,

    // Part V - Other Provisions
    val provisionULC: String,
    val minorInterest: String,
    val tenancyRegulations: String,
    val convertedLand: String,
    val taxesPaid: String,
    val originalDocs13yrs: String,
    val docsToCreateCharge: String,
    val ownersRightToTransfer: String,
    val canMortgage: String,
    val apartmentTitleIndependent: String,
    val transferViaPOA: String,
    val poaAuthority: String,
    val poaRegistered: String,
    val leaseStatus: String,
    val leaseTenure: String,
    val jointFamily: String,
    val reservations: String,
    val sarfaesi: String,
    val adivasiLand: String,
    val searchReport: String,
    val searchReportDetails: String,
    val advocateName: String,
    val ecObtained: String,
    val ecDetails: String,
    val ecAppliedBy: String,
    val encumbranceDetails: String,

    val builderType: String,
    val rocSearchReport: String,
    val rocReportSubmitted: String,
    val bankNameCharge: String,
    val nocStatus: String,
    val naConversion: String,
    val otherDetails: String,

    val remarks: String,
    val certificateText: String,
    val necText: String,

    // Annexures
    val annexure1: List<AnnexureItem>,
    val annexure2: List<AnnexureItem>
)

data class SubmittedDocItem(
    val index: Int,
    val description: String,
    val copyType: String
)

data class TitleFlowItem(
    val index: Int,
    val date: String,
    val executedBy: String,
    val inNameOf: String,
    val details: String,
    val landExtent: String
)

data class AnnexureItem(
    val index: Int,
    val description: String,
    val copyType: String
)
