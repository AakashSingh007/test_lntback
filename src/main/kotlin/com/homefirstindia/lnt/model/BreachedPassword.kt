package com.homefirstindia.lnt.model

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.util.*

@Entity
@Table(name = "`BreachedPassword`")
class BreachedPassword {
    @Id
    @Column(updatable = false, nullable = false)
    var id: String = UUID.randomUUID().toString()

    @Column(unique = true)
    var password: String? = null
    var encryptedPassword: String? = null
}