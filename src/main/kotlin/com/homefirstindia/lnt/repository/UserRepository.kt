package com.homefirstindia.lnt.repository

import com.homefirstindia.lnt.model.Creds
import com.homefirstindia.lnt.model.User
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import java.util.Optional

@Repository
interface UserRepository : JpaRepository<User, String> {

    fun findByEmailId(email: String?): Optional<User>

    @Query("from User as u where u.refreshToken = :refreshToken ")
    fun findByRefreshToken(refreshToken: String?): User?

    fun findByEmailIdAndVendorId(emailId: String?, vendorId: String?): User?
}

@Repository
interface CredentialRepository: JpaRepository<Creds, String> {

    @Query(" from Creds where partnerName = :partnerName and credType = :credType and isValid = true ")
    fun findByPartnerNameAndCredType(partnerName: String?, credType: String?): Creds?

}