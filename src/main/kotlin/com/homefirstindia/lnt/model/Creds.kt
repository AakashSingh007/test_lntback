package com.homefirstindia.lnt.model

import com.homefirstindia.lnt.util.*
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table
import org.hibernate.annotations.ColumnDefault
import java.util.*


@Entity
@Table(name = "Creds")
class Creds {

    @Id
    @Column(updatable = false, nullable = false)
    var id: String? = UUID.randomUUID().toString()

    @Column(nullable = false)
    var partnerName: String? = null

    var credType: String? = null
    var username: String? = null
    var password: String? = null
    var memberId: String? = null
    var memberPasscode: String? = null
    var salt: String? = null
    var apiKey: String? = null
    var apiUrl: String? = null

    @ColumnDefault("1")
    var isValid: Boolean = false

    @ColumnDefault("0")
    var isEncrypted: Boolean = false

    @Column(columnDefinition = "DATETIME", updatable = false, nullable = false)
    var createDatetime: String = DateTimeUtil.getCurrentDateTimeInIST()

    @Column(columnDefinition = "DATETIME", nullable = false)
    var updateDatetime: String? = null

    fun mandatoryFieldsCheck(): LocalResponse {

        val localResponse = LocalResponse()
            .setError(Errors.INVALID_DATA.value)
            .setAction(Actions.FIX_RETRY.value)

        when {
            credType.isInvalid() -> localResponse.message = "Invalid credType"
            partnerName.isInvalid() -> localResponse.message = "Invalid partnerName"
            else -> {
                localResponse.apply {
                    message = NA
                    error = NA
                    action = NA
                    isSuccess = true

                }
            }
        }

        return localResponse
    }
}