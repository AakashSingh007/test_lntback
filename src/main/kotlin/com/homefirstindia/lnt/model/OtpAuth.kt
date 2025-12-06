package com.homefirstindia.lnt.model

import com.homefirstindia.lnt.util.DateTimeUtil
import com.homefirstindia.lnt.util.LoggerUtils
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table
import org.hibernate.annotations.ColumnDefault
import java.time.LocalDateTime
import java.util.*


@Entity
@Table(name = "`OtpAuth`")
class OtpAuth {

    @Id
    @Column(nullable = false, updatable = false)
    var id: String? = UUID.randomUUID().toString()
    var userId: String? = null
    var emailId: String? = null
    var mobileNumber: String? = null
    var resendCount: Int = 0

    @Column(nullable = false)
    var otp: String? = null

    @Column(name = "failedAttempts")
    var failedAttempts: Int? = 0

    @Column(name = "lockedTill")
    var lockedTill: LocalDateTime? = null

    @ColumnDefault("0")
    var isSuccess: Boolean = false

    @Column(columnDefinition = "DATETIME", updatable = false, nullable = false)
    var createDatetime: String = DateTimeUtil.getCurrentDateTimeInIST()

    @Column(columnDefinition = "DATETIME")
    var updateDatetime: String = DateTimeUtil.getCurrentDateTimeInIST()

    @Column(columnDefinition = "DATETIME", updatable = false, nullable = false)
    var validDatetime: String? = null

    fun isRequestValid(): Boolean {
        val currentDateTime = DateTimeUtil.getDateFromString(DateTimeUtil.getCurrentDateTimeInIST(), DateTimeUtil.DateTimeFormat.yyyy_MM_dd_HH_mm_ss.value)

        LoggerUtils.log("OtpAuth.isRequestValid - checking OTP validity")

        val validDateTime = DateTimeUtil.getDateFromString(validDatetime!!, DateTimeUtil.DateTimeFormat.yyyy_MM_dd_HH_mm_ss.value)
        return !isSuccess && currentDateTime!!.before(validDateTime)
    }


}