package com.homefirstindia.lnt.repository

import com.homefirstindia.lnt.model.UserLoginInfo
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import java.util.*

@Repository
interface UserLoginInfoRepository : JpaRepository<UserLoginInfo, String> {

    @Query(
        value = """
            SELECT * FROM UserLoginInfo 
            WHERE userId = :userId 
              AND success = true 
            ORDER BY loginDatetime DESC 
            LIMIT 1 OFFSET 1
        """,
        nativeQuery = true
    )
    fun findLastLoginInfoByUserId(userId: String): Optional<UserLoginInfo>
}
