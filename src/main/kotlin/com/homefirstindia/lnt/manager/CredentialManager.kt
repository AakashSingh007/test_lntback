package com.homefirstindia.lnt.manager

import com.homefirstindia.lnt.model.Creds
import com.homefirstindia.lnt.repository.CredentialRepository
import jakarta.persistence.EntityManager
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.core.env.Environment
import org.springframework.stereotype.Component


enum class EnCredType(val value: String) {
    PRODUCTION("PRODUCTION"),
//    PRODUCTION("PROD"),
    FULL_COPY("full_Copy")
}

enum class EnPartnerName(val value: String) {
    SALESFORCE("SalesforceFull"),
    GOOGLE_DNR("Google_DNR"),

}

@Component
class CredentialManager(
    val env: Environment,
    @Autowired private val entityManager: EntityManager,
    @Autowired private val credentialRepository: CredentialRepository,
) {
    private val useVault: Boolean =
        env.getProperty("use_vault")?.toBoolean() ?: false

//
//    fun fetchCredentials(
//        partnerName: EnPartnerName,
//        credType: EnCredType
//    ): Creds? {
//        return if (useVault) {
//            println("Fetching credentials from vault $useVault")
//            credentialInitializer.getCredentials(partnerName.value, credType.value)
//        } else {
//            println("Fetching credentials from db $useVault")
//            println("fetching $partnerName $credType")
//            credentialRepository.findByPartnerNameAndCredType(
//                partnerName.value,
//                credType.value
//            )?.also {
//                entityManager.detach(it)
//            }
//        }
//    }

    fun fetchCredentials(
        partnerName: EnPartnerName,
        credType: EnCredType,
    ): Creds? {


        val cred = credentialRepository.findByPartnerNameAndCredType(
            partnerName.value,
            credType.value
        )?.apply {
            entityManager.detach(this)

        }
        return cred

    }

}