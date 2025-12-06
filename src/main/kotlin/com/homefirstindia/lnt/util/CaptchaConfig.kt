package com.homefirstindia.lnt.util

import com.homefirst.utilities.utils.CaptchaVerifier
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration


@Configuration
class CaptchaConfig {

    @Bean
    fun captchaVerifier(): CaptchaVerifier = CaptchaVerifier()
}