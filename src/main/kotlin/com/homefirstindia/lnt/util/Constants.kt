package com.homefirstindia.lnt.util



const val BASE_URL = "https://legalntech.homefirstindia.com" // TODO: Use this Production
const val STATUS = "status"
const val MESSAGE = "message"
const val SUCCESS = "success"
const val ERROR = "error"
const val FAILURE = "failure"
const val DEFAULT_ERROR_MESSAGE = "Something went wrong.Please try again!"
const val LNT_RECORD_TYPE_LEGAL_Full_COPY_LEGAL = "0122j000000PEjuAAG"
const val LNT_RECORD_TYPE_LEGAL_PROD_LEGAL = "0122j000000PEjuAAG"
const val LNT_RECORD_TYPE_LEGAL_FULL_COPY_TECHNICAL = "0122j000000PEjtAAG"
const val LNT_RECORD_TYPE_LEGAL_PROD_TECHNICAL = "0122j000000PEjtAAG"
const val LNT_RECORD_TYPE_LEGAL_FULLY_COPY_REVISIT = "012Bi000000IJyfIAG"
const val LNT_RECORD_TYPE_LEGAL_PROD_REVISIT = "012No0000000RLBIA2"
const val LNT_RECORD_TYPE_LEGAL = "0122j000000PEjtAAG"

const val reCaptchaVerifyUrl = "https://challenges.cloudflare.com/turnstile/v0/siteverify"

const val LNT_RECORD_TYPE_TECH = "0122j000000PEjuAAG"
const val LNT_RECORD_TYPE_RE_VISIT = "012Bi000000IJyfIAG"

const val ACTION = "action"
const val TOKEN = "token"
const val OTP_VALIDITY_MINUTES = 10
const val USER = "user"
const val REFRESH_TOKEN = "refreshToken"
const val NA = "na"
//const val REFRESH_TOKEN = "refreshToken"
const val ENCRYPT_DECRYPT_REQUEST_KEY = "data"
const val PASSWORD_EXPIRE_DAY_COUNT = 60
const val DEFAULT_LOGIN_ATTEMPT_MINUTES = 30
const val SECURITY_INFO = "securityInfo"
const val CONTENT_TYPE = "Content-Type"
const val ID = "id"
const val AUTHORIZED = "AUTHORIZED"
const val AUTHORIZATION = "Authorization"

const val VAULT_TOKEN_HEADER = "X-Vault-Token"
const val ROLE_ID = "role_id"
const val SECRET_ID = "secret_id"
const val ENV_VAULT_URL = "vault.vault-url"
const val ENV_VAULT_LOGIN_BASE = "vault.login-base"
const val ENV_VAULT_SECRET_BASE = "vault.secret-base"
const val ENV_ROLE_ID = "vault.role-id"
const val ENV_SECRET_ID = "vault.secret-id"
const val VAULT_TOKEN = "vault.token"
const val PRIMARY_DB = "Primary_DB"
const val SECONDARY_DB = "Secondary_DB"
const val NEWLNT = "newlnt"


const val CONTENT_TYPE_APPLICATION_JSON = "application/json"
const val CONTENT_TYPE_APPLICATION_FORM_URLENCODED = "application/x-www-form-urlencoded"


const val PENDING_CONDITION = " and (Status__c = null or Status__c = 'Pending')"
const val INPROGRESS_CONDITION = " and Status__c ='In-progress'"
const val ARCHIVE_CONDITION = " and Status__c ='Archive'"

enum class Actions(val value: String) {
    CANCEL("CANCEL"),
    RETRY("RETRY"),
    AUTHENTICATE_AGAIN("AUTHENTICATE_AGAIN"),
    DO_PASSWORD_RESET("DO_PASSWORD_RESET"),
    CONTINUE("CONTINUE"),
    FIX_RETRY("FIX_RETRY"),
    RESET_PASSWORD("RESET_PASSWORD"),
    GO_BACK("GO_BACK"),
    CONTACT_ADMIN("contact admin"),
    DO_VERIFICATION("DO_VERIFICATION"),
    DO_LOGIN("DO_LOGIN"),
    WAIT_RETRY("WAIT_RETRY")

}

enum class Errors(val value: String) {
    UNAUTHORIZED_ACCESS("UNAUTHORIZED_ACCESS"),
    INVALID_CREDENTIALS("INVALID_CREDENTIALS"),
    RESOURCE_NOT_FOUND("RESOURCE_NOT_FOUND"),
    ACCESS_DENIED("ACCESS_DENIED"),
    DUPLICATE_RECORD("DUPLICATE_RECORD"),
    OPERATION_FAILED("OPERATION_FAILED"),
    INVALID_DATA("INVALID_DATA"),
    NO_RECORD_FOUND("NO_RECORD_FOUND"),
    FAILED("FAILED"),
    FORBIDDEN("FORBIDDEN"),
    LIMIT_EXCEEDED("LIMIT_EXCEEDED")

}

enum class EnPropertyStatus(val key: String, val value: String){

    PENDING("PENDING","pending"),
    IN_PROGRESS("In-progress","In-progress"),
    ARCHIVE("Archive","Archive");

    companion object {
        fun getByStatus(key: String): String {
            for (item: EnPropertyStatus in entries) {
                if ((item.key == key)) return item.value
            }
            return "Invalid property status."
        }
    }
}

enum class VendorStage(val value: String) {
    DECLINED("Stage 0 - Declined"), PROSPECTIVE_VENDOR("Stage 1 - Prospective Vendor"),
    SUBMITTED_FOR_VENDOR_APPROVAL("Stage 2 - Submitted for Vendor Approval"),
    VENDOR_APPROVAL_CLARIFICATION("Stage 3 - Vendor Approval Clarification"),
    APPROVED_VENDOR_FOR_IMPLEMENT("Stage 4 - Approved Vendor for Implement"),
    APPROVED_CANCELLED("Stage 5 - Approved Cancelled");

    companion object {
        fun get(value: String): VendorStage? {
            for (current in entries) {
                if (current.value == value) return current
            }
            return null
        }
    }
}