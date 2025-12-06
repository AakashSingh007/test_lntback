package com.homefirstindia.lnt.util

import org.hibernate.type.descriptor.DateTimeUtils
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.Month
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.time.temporal.ChronoUnit
import java.util.*

object DateTimeUtil {

    private val MONTHS_ARRAY = Month.entries.toTypedArray()

    enum class DateTimeFormat(val value: String) {
        yyyy_MM_dd_HH_mm_ss_SSS_GMT_z("yyyy-MM-dd HH:mm:ss.SSS z"),
        yyyy_MM_dd_T_HH_mm_ss_SSSZ("yyyy-MM-dd'T'HH:mm:ss.SSSZ"), yyyy_MM_dd("yyyy-MM-dd"), yyyy_MM("yyyy-MM"),
        MMM_dd_yyyy("MMM dd, yyyy"), E("E"), hh_mm("hh:mm"), HH_mm("HH:mm"), MMM("MMM"), MM("MM"), dd("dd"),
        yyyy("yyyy"), EEE_MMM_d("EEE, MMM d"), d_MMM("d MMM"), MMM_d("MMM d"), MMM_d_hh_mm_a("MMM d, hh:mm a"),
        MMM_d_yyyy("MMM d, yyyy"), MMM_yyyy("MMM-yyyy"), hh_mm_a("hh:mm a"), MMM_dd_yyyy_h_mm_a("MMM dd, yyyy h:mm a"),
        yyyy_MM_dd_HH_mm("yyyy-MM-dd HH:mm"), h_mm_a("h:mm a"), dd_MM_yyyy("dd-MM-yyyy"),
        dd_MM_yyyy_slash("dd/MM/yyyy"), dd_M_yyyy_slash("dd/M/yyyy"), yyyy_MM_dd_HH_mm_ss("yyyy-MM-dd HH:mm:ss"),
        dd_MM_yyyy_HH_mm_ss("dd-MM-yyyy HH:mm:ss"), dd_MM_yyyy_hh_mm_a("dd-MM-yyyy hh:mm a"), d_EEE_yyyy("d MMM, yyyy"),
        d_MMM_yyyy_hh_mm_a("d MMM, yyyy hh:mm a"), ddMMyyyy("ddMMyyyy");
        fun getFormatter(): DateTimeFormatter =
            DateTimeFormatter.ofPattern(value, Locale.ENGLISH)
    }

    enum class DateTimeZone(val value: String) {
        IST("IST"), GMT("GMT");

        fun toZoneId(): ZoneId = when (this) {
            IST -> ZoneId.of("Asia/Kolkata")
            GMT -> ZoneId.of("GMT")
        }
    }

    enum class DateTimeZones(val zoneId: ZoneId) {
        IST(ZoneId.of("Asia/Kolkata")),
        GMT(ZoneId.of("GMT"));

        override fun toString(): String = zoneId.id
    }


    fun getCurrentDateTimeInIST(dateTimeFormat: DateTimeFormat): String {
        val dt = Date()
        val sdf = SimpleDateFormat(dateTimeFormat.value)
        sdf.timeZone = TimeZone.getTimeZone(DateTimeZone.IST.value)
        return sdf.format(dt)
    }

    fun getCurrentDateTimeInIST(): String {
        val dt = Date()
        val sdf = SimpleDateFormat(DateTimeFormat.yyyy_MM_dd_HH_mm_ss.value)
        sdf.timeZone = TimeZone.getTimeZone(DateTimeZone.IST.value)
        return sdf.format(dt)
    }

//    fun getCurrentDateTimeInIST(): LocalDateTime {
//    return LocalDateTime.now(ZoneId.of("Asia/Kolkata"))
//}

    fun getDateTimeByAddingDays(day: Int, dFormat: DateTimeFormat, zone: DateTimeZone): String {
        val zoneId = zone.toZoneId()
        val formatter = DateTimeFormatter.ofPattern(dFormat.value)
        val dateTime = ZonedDateTime.now(zoneId).plusDays(day.toLong())
        return dateTime.format(formatter)
    }


    fun getDateDifferenceInDays(startDate: String?, endDate: String?): Int {
        if (startDate == null || endDate == null) return 0

        val formatter = DateTimeFormatter.ofPattern(DateTimeFormat.yyyy_MM_dd_HH_mm_ss.value)
        val start = LocalDate.parse(startDate, formatter)
        val end = LocalDate.parse(endDate, formatter)

        return ChronoUnit.DAYS.between(start, end).toInt()
    }

    fun getDateTimeAddingMinutes(
        minutes: Long,
        format: DateTimeFormatter = DateTimeFormatter.ofPattern(DateTimeFormat.yyyy_MM_dd_HH_mm_ss.value),
        zone: DateTimeZone = DateTimeZone.IST
    ): String {
        val futureTime = ZonedDateTime.now(zone.toZoneId()).plusMinutes(minutes)
        return futureTime.format(format)
    }

    fun isGreaterThanCurrentTime(
        futureDatetime: String?,
        dateTimeFormat: DateTimeFormat = DateTimeFormat.yyyy_MM_dd_HH_mm_ss,
    ): Boolean {

        val sdf = SimpleDateFormat(dateTimeFormat.value)
        val currentDateTime = getCurrentDateTimeInIST(dateTimeFormat)

        val currentDate = sdf.parse(currentDateTime)
        val futureDate = sdf.parse(futureDatetime)

        return futureDate.after(currentDate)

    }

    fun getDateDifferenceInMinutes(
        inputDateStr: String,
        format: DateTimeFormat = DateTimeFormat.yyyy_MM_dd_HH_mm_ss,
        zone: DateTimeZone = DateTimeZone.IST
    ): Int {
        val formatter = format.getFormatter()
        val zoneId = zone.toZoneId()

        val parsedDate = LocalDateTime.parse(inputDateStr, formatter).atZone(zoneId)
        val currentTime = ZonedDateTime.now(zoneId)

        return ChronoUnit.MINUTES.between(parsedDate, currentTime).toInt()
    }

    fun getDateFromString(dateString: String, format: String): Date? {
        return try {
            val formatter = DateTimeFormatter.ofPattern(format)
            val localDateTime = LocalDateTime.parse(dateString, formatter)
            Date.from(localDateTime.atZone(ZoneId.systemDefault()).toInstant())
        } catch (e: Exception) {
            null
        }
    }

    fun getStringFromDateTimeString(datetime: String, inputFormat: String, outputFormat: String): String {
        if (datetime == "NA") return datetime
        val date = SimpleDateFormat(inputFormat).parse(datetime)
        val sdf = SimpleDateFormat(outputFormat)
        return sdf.format(date)
    }

    enum class ReportTimeRange(val dayCode: Int) {
        LAST_7_DAYS(-7),
        LAST_28_DAYS(-28),
        LAST_MONTH(0),
        LAST_MONTH_DATE(0);

        fun getStartDatetime(): String? = when (this) {
            LAST_7_DAYS, LAST_28_DAYS -> "${getDateTimeByAddingDays(dayCode, DateTimeFormat.yyyy_MM_dd, DateTimeZone.IST)}"
            LAST_MONTH -> "${getLastMonthFirstDate(DateTimeFormat.yyyy_MM_dd, DateTimeZone.IST)}"
            LAST_MONTH_DATE -> "${getLastMonthFirstDate(DateTimeFormat.yyyy_MM_dd, DateTimeZone.IST) }"
            else -> null
        }
    }

    fun getLastMonthFirstDate(dFormat: DateTimeFormat, zone: DateTimeZone): String {
        val zoneId = zone.toZoneId() // Use zone.toZoneId() to correctly map to ZoneId
        val firstDayOfLastMonth = LocalDate.now(zoneId)
            .minusMonths(1)
            .withDayOfMonth(1)

        val formatter = DateTimeFormatter.ofPattern(dFormat.value).withZone(zoneId)
        return formatter.format(firstDayOfLastMonth)
    }

    fun isGreaterThanCurrentTime(futureDatetime: LocalDateTime, zone: DateTimeZone = DateTimeZone.IST): Boolean {
        val current = LocalDateTime.now(zone.toZoneId())
        return futureDatetime.isAfter(current)
    }

    fun getDateDifferenceInMinutes(futureDatetime: LocalDateTime, zone: DateTimeZone = DateTimeZone.IST): Int {
        val now = LocalDateTime.now(zone.toZoneId())
        return ChronoUnit.MINUTES.between(now, futureDatetime).toInt()
    }


    fun getMonthName(index: Int, locale: Locale = Locale.ENGLISH): String {
        require(index in 0..11) { "Month index must be between 0 (January) and 11 (December)" }
        return MONTHS_ARRAY[index].getDisplayName(TextStyle.FULL, locale)
    }
}