package com.homefirstindia.lnt.controller

import com.fasterxml.jackson.databind.ObjectMapper
import com.homefirstindia.lnt.dto.CommonRequest
import com.homefirstindia.lnt.dto.UserAuthRequest
import com.homefirstindia.lnt.model.Creds
import com.homefirstindia.lnt.model.forms.LegalReport
import com.homefirstindia.lnt.service.LegalServices
import com.homefirstindia.lnt.service.PdfService
import com.homefirstindia.lnt.service.PublicService
import com.homefirstindia.lnt.util.CryptoUtils
import com.homefirstindia.lnt.util.LoggerUtils
import com.homefirstindia.lnt.util.OneResponse
import com.homefirstindia.lnt.util.REFRESH_TOKEN
import jakarta.servlet.http.HttpServletRequest
import org.apache.commons.codec.digest.HmacUtils.hmacSha256
import org.json.JSONObject
import org.springframework.data.domain.Pageable
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.security.crypto.keygen.KeyGenerators.secureRandom
import org.springframework.web.bind.annotation.*
import java.io.File
import java.math.BigInteger
import java.security.SecureRandom
import java.time.Instant
import java.util.Base64
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec

@RestController
@RequestMapping("/public/v1")
class PublicController(
    private val publicService: PublicService,
    private val oneResponse: OneResponse,
    private val objectMapper: ObjectMapper,
    private val cryptoUtils: CryptoUtils,
    private val pdfService: PdfService,
) {

    private fun log(value: String) = LoggerUtils.log("v1/${this.javaClass.simpleName}.$value")
    private fun logMethod(value: String) = LoggerUtils.logMethodCall("/public/v1/$value")

    @GetMapping(
        "/Test",
        produces = [MediaType.APPLICATION_JSON_VALUE]
    )
    fun pcRefreshToken(
    ): String {
      return publicService.printToken()

    }

    @PostMapping("/generate")
    fun generate(@RequestBody req: LegalReport): ResponseEntity<ByteArray> {

        val data = mapOf(
            "customerName" to req.customerName,
            "propCode" to req.propCode,
            "propertyAddress" to req.propertyAddress,
            "boundaryEast" to req.boundaryEast,
            "boundaryWest" to req.boundaryWest,
            "boundaryNorth" to req.boundaryNorth,
            "boundarySouth" to req.boundarySouth,
            "submittedDocs" to req.submittedDocs,
            "titleFlowSummary" to req.titleFlowSummary,
            "detailedTitleFlow" to req.detailedTitleFlow,
            "evidenceOfTitle" to req.evidenceOfTitle,
            "provisionULC" to req.provisionULC,
            "minorInterest" to req.minorInterest,
            "tenancyRegulations" to req.tenancyRegulations,
            "convertedLand" to req.convertedLand,
            "taxesPaid" to req.taxesPaid,
            "originalDocs13yrs" to req.originalDocs13yrs,
            "docsToCreateCharge" to req.docsToCreateCharge,
            "ownersRightToTransfer" to req.ownersRightToTransfer,
            "canMortgage" to req.canMortgage,
            "apartmentTitleIndependent" to req.apartmentTitleIndependent,
            "transferViaPOA" to req.transferViaPOA,
            "poaAuthority" to req.poaAuthority,
            "poaRegistered" to req.poaRegistered,
            "leaseStatus" to req.leaseStatus,
            "leaseTenure" to req.leaseTenure,
            "jointFamily" to req.jointFamily,
            "reservations" to req.reservations,
            "sarfaesi" to req.sarfaesi,
            "adivasiLand" to req.adivasiLand,
            "searchReport" to req.searchReport,
            "searchReportDetails" to req.searchReportDetails,
            "advocateName" to req.advocateName,
            "ecObtained" to req.ecObtained,
            "ecDetails" to req.ecDetails,
            "ecAppliedBy" to req.ecAppliedBy,
            "encumbranceDetails" to req.encumbranceDetails,
            "builderType" to req.builderType,
            "rocSearchReport" to req.rocSearchReport,
            "rocReportSubmitted" to req.rocReportSubmitted,
            "bankNameCharge" to req.bankNameCharge,
            "nocStatus" to req.nocStatus,
            "naConversion" to req.naConversion,
            "otherDetails" to req.otherDetails,
            "remarks" to req.remarks,
            "certificateText" to req.certificateText,
            "necText" to req.necText,
            "annexure1" to req.annexure1,
            "annexure2" to req.annexure2
        )

        val pdfBytes = pdfService.generatePdf(
            templateName = "forms/legal.html",
            data = data
        )
        val dir = File("C:/Dungeon/Projects/Backends/lnt-backend-v2/tmp")
        if (!dir.exists()) {
            dir.mkdirs()   // ⭐ this creates the folder tree
        }

        val file = File(dir, "legal.pdf")
        file.writeBytes(pdfBytes)

        return ResponseEntity.ok()
            .contentType(MediaType.APPLICATION_PDF)
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=legal_scrutiny_report.pdf")
            .body(pdfBytes)
    }

    @PostMapping(
        "/login",
        produces = [MediaType.APPLICATION_JSON_VALUE],
        consumes = [MediaType.APPLICATION_JSON_VALUE]
    )
    fun pcLogin(@RequestBody encryptedRequest: String, request: HttpServletRequest): ResponseEntity<String>? {

        logMethod("pcLogin")

        return try {
            val userAuthRequest = objectMapper.readValue(
                cryptoUtils.decryptRequest(encryptedRequest), UserAuthRequest::class.java)
            publicService.login(userAuthRequest,request)
        } catch (e: Exception){
            log("pcLogin - Error : ${e.message}")
            e.printStackTrace()
            oneResponse.defaultFailureResponse
        }
    }

    @PostMapping(
        "/forgotPassword",
        produces = [MediaType.APPLICATION_JSON_VALUE],
        consumes = [MediaType.APPLICATION_JSON_VALUE]
    )
    fun pcForgotPassword(@RequestBody authRequest: UserAuthRequest): ResponseEntity<String>? {

        logMethod("pcForgotPassword")

        return try {
            publicService.forgotPassword(authRequest)
        } catch (e: Exception){
            log("pcForgotPassword - Error : ${e.message}")
            e.printStackTrace()
            oneResponse.defaultFailureResponse
        }
    }

//    @PostMapping(
//        "/Creds.add",
//        produces = [MediaType.APPLICATION_JSON_VALUE],
//        consumes = [MediaType.APPLICATION_JSON_VALUE]
//    )
//    fun acAddCredentials(
//        @RequestBody hfoCredential: Creds,
//    ) : ResponseEntity<String>{
//
//        logMethod("acAddCredentials")
//        LoggerUtils.logBody(objectMapper.writeValueAsString(hfoCredential))
//
//        return try {
//
//            publicService.addNewCredential(hfoCredential)
//
//        } catch (e: Exception) {
//            log("acAddCredentials - Error : ${e.message}")
//            e.printStackTrace()
//            oneResponse.defaultFailureResponse
//        }
//    }

    @PostMapping(
        "/VerifyOTP",
        produces = [MediaType.APPLICATION_JSON_VALUE],
        consumes = [MediaType.APPLICATION_JSON_VALUE]
    )
    fun pcVerifyOTP(@RequestBody commonRequest: CommonRequest): ResponseEntity<String>? {

        logMethod("pcVerifyOTP")

        return try {
            publicService.verifyOtp(commonRequest)
        } catch (e: Exception){
            log("pcVerifyOTP - Error : ${e.message}")
            e.printStackTrace()
            oneResponse.defaultFailureResponse
        }
    }

    @GetMapping(
        "/refreshToken",
        produces = [MediaType.APPLICATION_JSON_VALUE]
    )
    fun pcRefreshToken(
        @RequestHeader(REFRESH_TOKEN) refreshToken: String
    ): ResponseEntity<String> {

        logMethod("refreshToken")

        return try {
            publicService.refreshToken(refreshToken)
        } catch (e: Exception) {
            log("pcRefreshToken - Error : ${e.message}")
            e.printStackTrace()
            oneResponse.defaultFailureResponse
        }

    }
}