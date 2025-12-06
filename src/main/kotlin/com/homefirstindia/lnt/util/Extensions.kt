package com.homefirstindia.lnt.util

import org.json.JSONArray
import org.json.JSONObject

fun String?.isNotNullOrNA(): Boolean {
        return (
                null != this
                        && !this.equals(NA, ignoreCase = true)
                        && !this.equals("Null", ignoreCase = true)
                        && this.isNotEmpty()
                )
    }

    fun String?.isInvalid() = !this.isNotNullOrNA()


fun String?.isValidEmail(): Boolean {
    val regex = "^[\\w-_\\.+]*[\\w-_\\.]\\@([\\w]+\\.)+[\\w]+[\\w]$".toRegex()
    return this.isNotNullOrNA() && this!!.matches(regex)
}

val JSONArray?.isNullOrEmpty: Boolean
    get() = this == null || this.length() == 0

val JSONObject?.isNullOrEmpty: Boolean
    get() = this == null || this.length() == 0

fun JSONObject?.isSFDataPresent() : Boolean {
    return (null != this && this.getInt("totalSize") > 0)
}

enum class FileTypesExtensions(val ext: String, val contentType: String, val displayName: String) {
    PDF(".pdf", "application/pdf", "PDF"),
    HTML(".html", "text/html", "HTML"),
    MP3(".mp3", "audio/mpeg", "MP3"),
    CSV(".csv", "text/csv", "CSV"),
    JPEG(".jpeg", "image/jpeg", "Image"),
    JPG(".jpg", "image/jpeg", "Image"),
    PNG(".png", "image/png", "Image");


    companion object {

        fun getFileTypeFromContentType(contentType: String): FileTypesExtensions? {
            for (item: FileTypesExtensions in values()) {
                if ((item.contentType == contentType)) return item
            }
            return null
        }

        operator fun get(value: String): FileTypesExtensions? {
            for (ext: FileTypesExtensions in FileTypesExtensions.values()) {
                if ((ext.ext == value)) return ext
            }
            return null
        }
    }
}