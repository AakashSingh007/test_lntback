package com.homefirstindia.lnt.model

import com.homefirstindia.lnt.util.DateTimeUtil
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table
import org.hibernate.annotations.ColumnDefault
import java.io.Serializable
import java.util.UUID


@Entity
@Table(name = "`UserLoginInfo`")
class UserLoginInfo : Serializable {
    @Id
    @Column(updatable = false, nullable = false)
    var id: String? = UUID.randomUUID().toString()

    var userId: String? = null
    var emailId: String? = null
    var ipAddress: String? = null
    var deviceId: String? = null
    var deviceName: String? = null
    var deviceModel: String? = null
    var browser: String? = null
    var os: String? = null

    @ColumnDefault("0")
    var success: Boolean = false

    @Column(columnDefinition = "DATETIME", updatable = false, nullable = false)
    var loginDatetime: String = DateTimeUtil.getCurrentDateTimeInIST()

    companion object {
        private const val serialVersionUID = 97141079964092296L
    }
}