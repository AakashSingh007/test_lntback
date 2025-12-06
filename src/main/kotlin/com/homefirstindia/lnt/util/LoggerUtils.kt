package com.homefirstindia.lnt.util

import java.util.logging.Logger

object LoggerUtils {

    val logger: Logger = Logger.getLogger(LoggerUtils::class.java.simpleName)


    fun log(value: String) {
        logger.info("\n\nLegal&Technical - value: $value\n\n")
    }

    fun logBody(body: String) {
        logger.info("\n\nLegal&Technical - received body: $body\n\n")
    }

    fun logMethodCall(value: String) {
        logger.info("\nLegal&Technical -\n----------------------\n  $value method called  \n----------------------\n\n")
    }

    fun printLog(value: String) {
        println("\n\nLegal&Technical - Value --> $value\n\n")
    }

}