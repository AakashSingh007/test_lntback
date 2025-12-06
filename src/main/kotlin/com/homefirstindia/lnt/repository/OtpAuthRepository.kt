package com.homefirstindia.lnt.repository

import com.homefirstindia.lnt.model.OtpAuth
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface OtpAuthRepository : JpaRepository<OtpAuth, String> {

    fun findTopByUserIdOrderByUpdateDatetimeDesc(userId: String): OtpAuth?

    fun findTopByEmailIdOrderByValidDatetimeDesc(emailId: String): OtpAuth?

}