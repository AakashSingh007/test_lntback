package com.homefirstindia.lnt.repository

import com.homefirstindia.lnt.model.BreachedPassword
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository

@Repository
interface BreachedRepository : JpaRepository<BreachedPassword, String> {


    @Query("SELECT b.password FROM BreachedPassword b")
    fun findEncryptedPasswords(): List<String>
}