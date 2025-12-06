package com.homefirstindia.lnt.service

import com.homefirst.utilities.utils.LoggerUtils
import org.springframework.stereotype.Service
import java.net.Socket

@Service
class ClamAVService {

    private val clamHost = "127.0.0.1"
    private val clamPort = 3310

    fun scan(fileBytes: ByteArray): Boolean {

        try {

            Socket(clamHost, clamPort).use { socket ->
                val out = socket.getOutputStream()
                val input = socket.getInputStream()

                out.write("zINSTREAM\u0000".toByteArray())
                out.flush()

                var offset = 0
                val chunkSize = 2048
                while (offset < fileBytes.size) {
                    val len = minOf(chunkSize, fileBytes.size - offset)
                    out.write(byteArrayOf(
                        (len shr 24).toByte(),
                        (len shr 16).toByte(),
                        (len shr 8).toByte(),
                        len.toByte()
                    ))
                    out.write(fileBytes, offset, len)
                    offset += len
                }

                out.write(byteArrayOf(0, 0, 0, 0))
                out.flush()

                val result = input.bufferedReader().readText()
                LoggerUtils.log("ClamAV Scan: $result")

                return result.contains("OK")
            }

        } catch (ex: Exception) {
            LoggerUtils.log("ClamAV Scan Failed: ${ex.message}")
            return false
        }
    }

}