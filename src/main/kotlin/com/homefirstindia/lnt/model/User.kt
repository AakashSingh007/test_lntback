package com.homefirstindia.lnt.model

import com.homefirstindia.lnt.util.DateTimeUtil
import jakarta.persistence.*
import org.hibernate.annotations.ColumnDefault
import org.json.JSONObject
import java.util.*

@Entity
@Table(name = "`User`")
class User {

    @Id
    @Column(updatable = false, nullable = false)
    var id: String? = UUID.randomUUID().toString()


    @Column(unique = true)
    var emailId: String? = null

    var password: String? = null
    var fullName: String? = null

    var roles: String = "ROLE_USER"

    @Column(unique = true)
    var vendorId: String? = null

    var stage: String? = null

    @ColumnDefault("0")
    var failedAttempts: Int = 0

    @ColumnDefault("1")
    var isFirstTimeLogin: Boolean = true

    @Column(columnDefinition = "DATETIME")
    var lpUpdateDatetime: String? = null

    @Column(columnDefinition = "DATETIME")
    var lockedTillDatetime: String? = null

    @Column(columnDefinition = "DATETIME", updatable = false, nullable = false)
    var createDatetime: String? = DateTimeUtil.getCurrentDateTimeInIST()

    @Column(columnDefinition = "DATETIME")
    var updateDatetime: String? = DateTimeUtil.getCurrentDateTimeInIST()

    @Column(columnDefinition = "DATETIME")
    var passwordDateTime: String? = null

    @Transient
    var loginDateTime: String? = null

    var enable: Boolean? = null

    @Column(length = 1024)
    var tokenJwt: String? = null

    var refreshToken: String = ""

    var refreshTokenExpireDatetime: String = ""


    fun initForSF(json: JSONObject?): User {
        if (null != json) {
            vendorId = json.optString("Id")
            fullName = json.optString("Vendor_Name__c")
            emailId = json.optString("Contact_Person_Email__c")
            stage = json.optString("Stage__c")
        }
        return this
    }

    // Call this method only before sending the response back to client
    fun hideInfo(): User {
        password = null
        createDatetime = null
        updateDatetime = null

        return this
    }


}
