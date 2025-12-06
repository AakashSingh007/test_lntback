package com.homefirstindia.lnt.controller

import com.homefirstindia.lnt.dto.BillingDetails
import com.homefirstindia.lnt.dto.GeneralDetails
import com.homefirstindia.lnt.dto.LegalDetails
import com.homefirstindia.lnt.dto.LocalityDetails
import com.homefirstindia.lnt.dto.PropertyDetails
import com.homefirstindia.lnt.dto.RevisitDetails
import com.homefirstindia.lnt.dto.StructuralDetails
import com.homefirstindia.lnt.service.LegalServices
import com.homefirstindia.lnt.util.LoggerUtils
import com.homefirstindia.lnt.util.OneResponse
import org.springframework.data.domain.Pageable
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import org.springframework.web.multipart.MultipartFile

@RestController
@RequestMapping("/v1/lnt")
class LegalController(
    private val legalServices: LegalServices,
    private val oneResponse: OneResponse
) {


    private fun log(value: String) = LoggerUtils.log("v1/${this.javaClass.simpleName}.$value")
    private fun logMethod(value: String) = LoggerUtils.logMethodCall("/public/v1/$value")

    @GetMapping(
        "/properties/{type}",
        produces = [MediaType.APPLICATION_JSON_VALUE]
    )
    fun lcGetPropertiesByStatus(@PathVariable("type") type: String,  pageable: Pageable): ResponseEntity<String> {

        logMethod("lcGetPropertiesByStatus")

        return try {

            legalServices.getPropertyListByType(pageable,type)
        }catch (e: Exception){
            log("error while fetching list:$e")
            return oneResponse.defaultFailureResponse
        }

    }

    @GetMapping(
        "/property/{id}",
        produces = [MediaType.APPLICATION_JSON_VALUE],
    )
    fun lcGetPropertyDetail(@PathVariable id: String?): ResponseEntity<*> {
        logMethod("getPropertyDetail")

        return try {
            legalServices.getPropertyDetail(id)
        } catch (e: java.lang.Exception) {
            LoggerUtils.log("lcGetPropertyDetail - Error while getting getPropertyDetail: $e")
            e.printStackTrace()
            oneResponse.defaultFailureResponse
        }
    }

    @GetMapping(
        "/pendingBillsCounts",
        produces = [MediaType.APPLICATION_JSON_VALUE]
    )
    fun lcGetCountsForBills(): ResponseEntity<String>{
        return try {
            return legalServices.pendingCountNOutstandingAmt()
        }catch (e: Exception){
            log("error: $e")
            oneResponse.defaultFailureResponse
        }
    }

    @GetMapping(
        "/pendingPaymentDetails",
        produces = [MediaType.APPLICATION_JSON_VALUE]
    )
    fun lcGetPendingPaymentDetails(pageable: Pageable): ResponseEntity<String>{
        return try {
            return legalServices.getPendingPaymentDetails(pageable)
        }catch (e: Exception){
            log("error: $e")
            oneResponse.defaultFailureResponse
        }
    }

    @GetMapping(
        "/pendingBillDetails",
        produces = [MediaType.APPLICATION_JSON_VALUE]
    )
    fun lcGetPendingBillDetails(pageable: Pageable): ResponseEntity<String>{
        return try {
            return legalServices.getPendingBillDetails(pageable)
        }catch (e: Exception){
            log("error: $e")
            oneResponse.defaultFailureResponse
        }
    }

    @GetMapping(
        "/counts",
        produces = [MediaType.APPLICATION_JSON_VALUE]
    )
    fun lcGetAssignmentCounts(): ResponseEntity<String>? {
        return try {
            return legalServices.countProperties()
        }catch (e: Exception){
            log("error: $e")
            oneResponse.defaultFailureResponse
        }
    }

    @GetMapping(
        "/getBillingCount",
        produces = [MediaType.APPLICATION_JSON_VALUE]
    )
    fun getBillingCount(): ResponseEntity<String>? {
        return try {
            return legalServices.getBillingCount()
        }catch (e: Exception){
            log("error: $e")
            oneResponse.defaultFailureResponse
        }
    }

    @PostMapping(
        "/legalDetails/{id}",
        consumes = [MediaType.APPLICATION_JSON_VALUE],
        produces = [MediaType.APPLICATION_JSON_VALUE]
    )
    fun lcUpdateLegalDetails(
            @PathVariable id: String,
            @RequestBody legalDetails: LegalDetails
    ): ResponseEntity<String> {
        logMethod("lcUpdateLegalDetails")
        return try {
            return legalServices.updateLegalDetails(id, legalDetails)
        } catch (e: Exception) {
            log("updateLegalDetails - Error while Updating legal Details: $e")
            e.printStackTrace()
            oneResponse.defaultFailureResponse
        }

    }

    @PostMapping(
        "/revisitDetails/{id}",
        consumes = [MediaType.APPLICATION_JSON_VALUE],
        produces = [MediaType.APPLICATION_JSON_VALUE]
    )
    fun lcUpdateRevisitDetail(
        @PathVariable id: String?,
        @RequestBody revisitDetails: RevisitDetails?
    ): ResponseEntity<*> {
        logMethod("lcUpdateRevisitDetail")
        return try {
            return legalServices.updateRevisitDetails(id, revisitDetails)
        } catch (e: Exception) {
            LoggerUtils.log("lcUpdateRevisitDetail - Error while updating RevisitDetails: $e")
            e.printStackTrace()
            oneResponse.defaultFailureResponse
        }
    }

    @GetMapping(
        "/getFormDetails/{id}",
        produces = [MediaType.APPLICATION_JSON_VALUE]
    )
    fun lcGetFormDetails(
        @PathVariable("id") id: String?
    ): ResponseEntity<String>{

        logMethod("lcGetFormDetails")

        return try {
            return legalServices.getFormDetails(id)
        }catch (e: Exception){
            LoggerUtils.log("lcGetFormDetails - Error while Fetching Form Detail: $e")
            e.printStackTrace()
            oneResponse.defaultFailureResponse
        }
    }

    @PostMapping(
        "/UpdateGeneralDetails/{id}",
        consumes = [MediaType.APPLICATION_JSON_VALUE],
        produces = [MediaType.APPLICATION_JSON_VALUE]
    )
    fun lcUpdateGeneralDetails(
        @PathVariable("id") id: String?,
        @RequestBody generalDetails: GeneralDetails
    ): ResponseEntity<String>{

        logMethod("lcupdateGeneralDetails")

        return try {
            return legalServices.updateGeneralDetails(id,generalDetails)
        }catch (e: Exception){
            LoggerUtils.log("lcGetFormDetails - Error while Fetching Form Detail: $e")
            e.printStackTrace()
            oneResponse.defaultFailureResponse
        }
    }

    @PostMapping(
        "/UpdateLocalityDetails/{id}",
        consumes = [MediaType.APPLICATION_JSON_VALUE],
        produces = [MediaType.APPLICATION_JSON_VALUE]
    )
    fun lcUpdateLocalityDetails(
        @PathVariable("id") id: String?,
        @RequestBody localityDetails: LocalityDetails
    ): ResponseEntity<String>? {

        logMethod("lcupdatelocalityDetails")

        return try {
            return legalServices.updateLocalityDetails(id,localityDetails)
        }catch (e: Exception){
            LoggerUtils.log("lcGetFormDetails - Error while Fetching Form Detail: $e")
            e.printStackTrace()
            oneResponse.defaultFailureResponse
        }
    }

    @PostMapping(
        "/UpdatePropertyDetails/{id}",
        consumes = [MediaType.APPLICATION_JSON_VALUE],
        produces = [MediaType.APPLICATION_JSON_VALUE]
    )
    fun lcUpdatePropertyDetails(
        @PathVariable("id") id: String?,
        @RequestBody propertyDetails: PropertyDetails
    ): ResponseEntity<String>? {

        logMethod("lcUpdatePropertyDetails")

        return try {
            return legalServices.updatePropertyDetails(id,propertyDetails)
        }catch (e: Exception){
            LoggerUtils.log("lcGetFormDetails - Error while Fetching Form Detail: $e")
            e.printStackTrace()
            oneResponse.defaultFailureResponse
        }
    }

    @PostMapping(
        "/updateStructuralDetails/{id}",
        consumes = [MediaType.APPLICATION_JSON_VALUE],
        produces = [MediaType.APPLICATION_JSON_VALUE]
    )
    fun lcUpdateStructuralDetails(
        @PathVariable("id") id: String?,
        @RequestBody structuralDetails: StructuralDetails
    ): ResponseEntity<String>? {

        logMethod("lcUpdatePropertyDetails")

        return try {
            return legalServices.updateStructuralDetails(id, structuralDetails)
        } catch (e: Exception) {
            LoggerUtils.log("lcGetFormDetails - Error while Fetching Form Detail: $e")
            e.printStackTrace()
            oneResponse.defaultFailureResponse
        }
    }

    @PostMapping(
        "/UpdateBillingDetails/{id}",
        consumes = [MediaType.APPLICATION_JSON_VALUE],
        produces = [MediaType.APPLICATION_JSON_VALUE]
    )fun lcUpdateBillingDetails(
        @PathVariable("id") id: String?,
        @RequestBody billingDetails: BillingDetails,
    ): Any{

        logMethod("lcUpdateBillingDetails")

        return try {
            return legalServices.updateBillingDetails(id, billingDetails)
        } catch (e: Exception) {
            LoggerUtils.log("lcGetFormDetails - Error while Fetching Form Detail: $e")
            e.printStackTrace()
            oneResponse.defaultFailureResponse
        }
    }

    @PostMapping(
        "/fileUpload/{id}",
        consumes = [MediaType.MULTIPART_FORM_DATA_VALUE],
        produces = [MediaType.APPLICATION_JSON_VALUE]
    )
    fun lcUploadAttachmentFile(
        @PathVariable("id") id: String?,
        @RequestParam("files") files: ArrayList<MultipartFile>
    ): ResponseEntity<String>? {

        logMethod("lcUploadAttachmentFile")

        return try {
            legalServices.uploadAttachmentOnSf(id, files)
        } catch (e: Exception) {
            LoggerUtils.log("lcUploadAttachmentFile - Error while uploading files: ${e.message}")
            e.printStackTrace()
            oneResponse.defaultFailureResponse
        }
    }

    @GetMapping(
        "/fetchFileList/{id}",
        produces = [MediaType.APPLICATION_JSON_VALUE]
    )
    fun lcFetchFileList(
        @PathVariable("id") id: String?,
    ): ResponseEntity<String>? {

        logMethod("lcUploadAttachmentFile")

        return try {
            legalServices.fetchFileList(id)
        } catch (e: Exception) {
            LoggerUtils.log("lcUploadAttachmentFile - Error while uploading files: ${e.message}")
            e.printStackTrace()
            oneResponse.defaultFailureResponse
        }
    }
}