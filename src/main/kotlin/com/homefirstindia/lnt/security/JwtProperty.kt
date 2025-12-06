package com.homefirstindia.lnt.security

import com.homefirstindia.lnt.helpers.MailHelper
import com.homefirstindia.lnt.manager.CredentialManager
import com.homefirstindia.lnt.manager.EnCredType
import com.homefirstindia.lnt.manager.EnPartnerName
import com.homefirstindia.lnt.model.Creds
import com.homefirstindia.lnt.model.User
import com.homefirstindia.lnt.repository.UserRepository
import com.homefirstindia.lnt.util.BASE_URL
import com.homefirstindia.lnt.util.CryptoUtils
import com.homefirstindia.lnt.util.LoggerUtils.log
import io.jsonwebtoken.Claims
import io.jsonwebtoken.io.IOException
import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.context.annotation.Lazy
import org.springframework.mail.javamail.JavaMailSender
import org.springframework.mail.javamail.JavaMailSenderImpl
import org.springframework.scheduling.annotation.EnableAsync
import org.springframework.security.authentication.AnonymousAuthenticationToken
import org.springframework.security.authentication.AuthenticationManager
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder
import org.springframework.stereotype.Component
import java.util.*

enum class EnvProfile(
        val value : String
    ) {

        DEV("dev"),
        STAGING("staging"),
        UAT("uat"),
        PROD("prod"),
        LOCAL_PROD("localprod")

    }

@Component
class ContextProvider(
    private val userRepository: UserRepository,
) {

    fun getLoggedInUser(): User? {
        val auth = SecurityContextHolder.getContext().authentication

        if (auth == null || !auth.isAuthenticated || auth is AnonymousAuthenticationToken) {
            return null
        }

        return when (val principal = auth.principal) {
            is Claims -> {
                val emailId = principal["sub"] as? String
                emailId?.let(userRepository::findByEmailId)?.get()
            }

            is UserDetails -> userRepository.findByEmailId(principal.username).get()
            else -> null
        }
    }
}


@Configuration
class AppProperty {

    @Value("\${spring.profiles.active}")
    lateinit var activeProfile: String

    fun isProduction() = activeProfile == EnvProfile.PROD.value
    fun isLocalProduction() = activeProfile == EnvProfile.LOCAL_PROD.value
    fun isUAT() = activeProfile == EnvProfile.UAT.value
    fun isStaging() = activeProfile == EnvProfile.STAGING.value
    fun isDev() = activeProfile == EnvProfile.DEV.value

    @Value("\${application.jwt.secretKey}")
    lateinit var jwtSecretKey: String

    @Value("\${application.jwt.expiration}")
    var expiration: Long = 3600000L

    @Value("\${application.jwt.jwtHeader}")
    lateinit var jwtHeader: String

    @Value("\${turnstile.secretKey}")
    lateinit var reCaptchaSecretKey: String

    @Value("\${application.key.salt}")
    lateinit var salt: String

    @Value("\${application.key.mamas-spaghetti}")
    lateinit var mamasSpaghetti: String

//    @Value("\${application.key.salt}")
//    lateinit var salt: String

    @Value("\${application.flag.isSalesforceLive:false}")
    var isSalesforceLive: Boolean = false

    @Value("\${spring.mail.username}")
    lateinit var username: String

}

@Configuration
class Bean {

    @Bean
    @Throws(Exception::class)
    fun authenticationManager(authenticationConfiguration: AuthenticationConfiguration): AuthenticationManager? {
        return authenticationConfiguration.authenticationManager
    }

    @Bean
    fun passwordEncoder(): BCryptPasswordEncoder {
        return BCryptPasswordEncoder()
    }
}


@Configuration
@EnableAsync
class EmailService(
    private val credentialManager : CredentialManager,
    private val appProperty: AppProperty,
    private val cryptoUtils: CryptoUtils,
    @Lazy private val messageHelper: MailHelper
) {

    companion object {
        private var _gDnrCred: Creds? = null
    }

    private fun gDnrCred(): Creds? {
        if (appProperty.isProduction()) {
            if (null == _gDnrCred) {
                _gDnrCred = credentialManager.fetchCredentials(
                    EnPartnerName.GOOGLE_DNR,
                    EnCredType.PRODUCTION
                )
            }
        } else {

            if (null == _gDnrCred) {
                _gDnrCred = credentialManager.fetchCredentials(
                    EnPartnerName.GOOGLE_DNR,
                    EnCredType.PRODUCTION
                )
            }

        }

        _gDnrCred?.apply {
            username = cryptoUtils.decryptAnyKey(username!!)
            password = cryptoUtils.decryptAnyKey(password!!)
        }

        return _gDnrCred
    }

    @Bean
    fun getJavaMailSender(): JavaMailSender{
        val credentials = _gDnrCred ?: gDnrCred()
        ?: throw IllegalStateException("Mail credentials not found in DB")

        return JavaMailSenderImpl().apply {
            host = "smtp.gmail.com"
            port = 587
            username = credentials.username
            password = credentials.password
            javaMailProperties = Properties().apply {
                put("mail.transport.protocol", "smtp")
                put("mail.smtp.auth", "true")
                put("mail.smtp.starttls.enable", "true")
                put("mail.debug", "false")
            }
        }
    }

    fun sendMailForForgetPassword(emailId: String, otp: String?): Boolean {
        log("sendMailForForgetPassword")
        val html = getOtpMailDesign(emailId, otp)
       return messageHelper.sendMimeMessage(arrayOf(emailId) ,"OTP to reset password for Homefirst L&T portal",html,true)
    }

    fun getOtpMailDesign(emailId: String, otp: String?): String {
        val sb = StringBuilder()
        sb.append("<html>")
        sb.append("<body style='background-color:whitesmoke'>")
        sb.append("<div>")
        sb.append("<div style='color:black;background-color:whitesmoke;margin-left:15%;margin-right:15%;margin-top:30px;'>")
        sb.append("<div style='padding-left:3%;padding-right:5%;height:80px;margin-top:30px;'>")
        sb.append("<div style='float:left;'>")
        sb.append("<img style='height:100%;width:150px;padding-top:20px;' src='${"$"}{BASE_URL}/assets/logo.png'/>")
        sb.append("</div>")
        sb.append("<div style='float:right;'>")
        sb.append("<h4 style='font-size:20px;'>Legal & Technical</h4>")
        sb.append("</div>")
        sb.append("</div>")
        sb.append("<hr>")
        sb.append("<div style='padding-left:3%;padding-right:5%;height:390px;line-height:2px;'>")
        sb.append("<h4 style='font-size:15px; opacity:0.5;'>Legal & Technical Account</h4>")
        sb.append("<h3 style='font-size:30px; color: blue; font-weight:normal; letter-spacing:3px;'>OTP</h3>")
        sb.append("<h4 style='line-height:13px;'>")
        sb.append("<p style='line-height:23px;'>Please use OTP to set password.</p>")
        sb.append("</h4>")
        sb.append("<h4 style='line-height:13px;'>")
        sb.append("<p style='line-height:23px;'><b>Legal & Technical account</b></p>")
        sb.append("</h4>")
        sb.append("<h4>Username: <span style='color: blue;'>$emailId</span></h4>")
        sb.append("<h4>OTP: $otp</h4>")
        sb.append("<p style='padding-top:22px; font-size:16px;'>Login to Legal & Technical web portal</p>")
        sb.append("<div style='padding-top:15px; padding-bottom:30px;'>")
        sb.append("<p>Thanks,</p>")
        sb.append("<p style='padding-top:10px;'>The Homefirst Team</p>")
        sb.append("<div style='border-bottom:1px solid gray;'>&nbsp;</div>")
        sb.append("<div style='height:45px; background-color:#f3f3f3; text-align:center; padding-top:10px;'>")
        sb.append("<label>For any query in Legal & Technical portal</label>")
        sb.append("<p style='font-size:12px; opacity:0.8;'>Email: ")
        sb.append("<a style='color:black;' href='mailto:property.assignment@homefirstindia.com'>")
        sb.append("property.assignment@homefirstindia.com")
        sb.append("</a></p>")
        sb.append("</div>")
        sb.append("</div>")
        sb.append("</div>")
        sb.append("</div>")
        sb.append("</div>")
        sb.append("</body>")
        sb.append("</html>")

        return sb.toString()
    }


    @Throws(Exception::class, IOException::class)
    fun sendEmailWithAttachment(user: User, password: String?) {
        log("sendEmailWithAttachment")

        val html = getHtml(user.emailId.orEmpty(), password.orEmpty())

        messageHelper.sendMimeMessage(
            to = arrayOf(user.emailId.orEmpty()),
            subject = "OTP to reset password for Homefirst L&T portal",
            body = html,
            isHtml = true
        )
    }

    fun getHtml(email: String, password: String): String {
        val url = BASE_URL
        return """
        <html>
        <body style="background-color:whitesmoke;">
            <div style="color:black;background-color:whitesmoke;margin-left:15%;margin-right:15%;margin-top:30px;">
                <div style="padding-left:3%;padding-right:5%;height:80px;margin-top:30px;">
                    <div style="float:left;">
                        <img style="height:100%;width:150px;padding-top:20px;" src="$BASE_URL/assets/logo.png"/>
                    </div>
                    <div style="float:right;">
                        <h4 style="font-size:20px;">Legal & Technical</h4>
                    </div>
                </div>
                <hr>
                <div style="padding-left:3%;padding-right:5%;height:390px; line-height: 2px;">
                    <h4 style="font-size: 15px; opacity:0.5;">Legal & Technical Account</h4>
                    <h3 style="font-size: 30px; color: blue; font-weight: normal; letter-spacing: 3px;">Login</h3>
                    <p style="line-height:23px;">Please use portal link to Login</p>
                    <p style="line-height:23px;">
                        <a href="$url">$url</a>
                    </p>
                    <p style="line-height:23px;"><b>Legal & Technical account info</b></p>
                    <p>Username: <span style="color: blue;">$email</span></p>
                    <p>Password: $password</p>
                    <p style="padding-top: 22px; font-size: 16px;">Login to Legal & Technical web portal</p>
                    <div style="padding-top: 15px; padding-bottom: 30px;">
                        <p>Thanks,</p>
                        <p style="padding-top: 10px;">The Homefirst Team</p>
                        <div style="border-bottom: 1px solid gray;">&nbsp;</div>
                        <div style="height: 45px; background-color: #f3f3f3; text-align: center; padding-top: 10px;">
                            <label>For any query in Legal & Technical portal</label>
                            <p style="font-size: 12px; opacity: 0.8;">
                                Email:
                                <a style="color: black;" href="mailto:property.assignment@homefirstindia.com">property.assignment@homefirstindia.com</a>
                            </p>
                        </div>
                    </div>
                </div>
            </div>
        </body>
        </html>
    """.trimIndent()
    }

}



