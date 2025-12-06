package com.homefirstindia.lnt.helpers


import com.homefirstindia.lnt.dto.MFile
import com.homefirstindia.lnt.security.AppProperty
import com.homefirstindia.lnt.util.LoggerUtils
import jakarta.mail.SendFailedException
import jakarta.mail.internet.MimeMessage
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.core.io.FileSystemResource
import org.springframework.mail.SimpleMailMessage
import org.springframework.mail.javamail.JavaMailSender
import org.springframework.mail.javamail.MimeMessageHelper
import org.springframework.stereotype.Component
import java.io.File


@Component
class MailHelper(
    @Autowired val mailSender: JavaMailSender,
    @Autowired val mailProperty: AppProperty
) {

    private fun log(value: String) = LoggerUtils.log("MailHelper.$value")

    fun sendSimpleMessage(
        to: String,
        subject: String,
        text: String,
        isHtml: Boolean = false,
    ) : Boolean {

        return try {

            val message = SimpleMailMessage()
            message.from = mailProperty.username
            message.setTo(to)
            message.subject = subject
            message.text = text
            mailSender.send(message)
            true

        } catch (e: SendFailedException) {
            log("sendSimpleMessage - Error : ${e.message}")
            false
        }

    }

    fun sendMimeMessage(
        to: Array<String>,
        subject: String,
        body: String,
        isHtml: Boolean = false,
        files: ArrayList<MFile>? = null,
        cc: Array<String>? = null
    ) : Boolean {

        return try {

            val message: MimeMessage = mailSender.createMimeMessage()
            val helper = MimeMessageHelper(message, true)
            helper.setFrom(mailProperty.username)
            helper.setTo(to)
            helper.setSubject(subject)
            helper.setText(body, isHtml)

            if (cc?.isNotEmpty() == true)
                helper.setCc(cc)

            files?.forEach {
                val file = FileSystemResource(File(it.path))
                helper.addAttachment(it.name, file)
            }

            mailSender.send(message)
            true

        } catch (e: SendFailedException) {
            log("sendMimeMessage - Error : ${e.message}")
            false
        }

    }

}