package com.example.util

import java.util.Calendar
import java.util.TimeZone
import kotlin.math.floor
import kotlin.math.sin

data class LunarDate(
  val day: Int,
  val month: Int,
  val year: Int,
  val isLeapMonth: Boolean,
) {
  val canChiYear: String
    get() = "${CAN[(year + 6).mod(10)]} ${CHI[(year + 8).mod(12)]}"

  fun formatVietnamese(): String {
    val leapTag = if (isLeapMonth) " (nhuận)" else ""
    return String.format("%02d/%02d%s · %s", day, month, leapTag, canChiYear)
  }

  companion object {
    private val CAN = listOf("Giáp", "Ất", "Bính", "Đinh", "Mậu", "Kỷ", "Canh", "Tân", "Nhâm", "Quý")
    private val CHI =
      listOf("Tý", "Sửu", "Dần", "Mão", "Thìn", "Tỵ", "Ngọ", "Mùi", "Thân", "Dậu", "Tuất", "Hợi")
  }
}

/**
 * Astronomical Vietnamese Solar -> Lunar calendar converter (Ho Ngoc Duc algorithm, UTC+7).
 */
object VietnameseLunarCalendar {

  private const val VIETNAM_TZ = 7.0
  private const val PI = Math.PI

  fun fromEpochMillis(millis: Long): LunarDate {
    val cal = Calendar.getInstance(TimeZone.getTimeZone("Asia/Ho_Chi_Minh")).apply {
      timeInMillis = millis
    }
    return convertSolarToLunar(
      day = cal.get(Calendar.DAY_OF_MONTH),
      month = cal.get(Calendar.MONTH) + 1,
      year = cal.get(Calendar.YEAR),
      timeZone = VIETNAM_TZ,
    )
  }

  fun formatSolarDateVietnamese(millis: Long): String {
    val cal = Calendar.getInstance(TimeZone.getTimeZone("Asia/Ho_Chi_Minh")).apply {
      timeInMillis = millis
    }
    val dayOfWeek =
      when (cal.get(Calendar.DAY_OF_WEEK)) {
        Calendar.SUNDAY -> "Chủ Nhật"
        Calendar.MONDAY -> "Thứ Hai"
        Calendar.TUESDAY -> "Thứ Ba"
        Calendar.WEDNESDAY -> "Thứ Tư"
        Calendar.THURSDAY -> "Thứ Năm"
        Calendar.FRIDAY -> "Thứ Sáu"
        Calendar.SATURDAY -> "Thứ Bảy"
        else -> ""
      }
    val d = cal.get(Calendar.DAY_OF_MONTH)
    val m = cal.get(Calendar.MONTH) + 1
    val y = cal.get(Calendar.YEAR)
    return String.format("%s, %02d/%02d/%04d", dayOfWeek, d, m, y)
  }

  fun convertSolarToLunar(
    day: Int,
    month: Int,
    year: Int,
    timeZone: Double = VIETNAM_TZ,
  ): LunarDate {
    val dayNumber = jdFromDate(day, month, year)
    val k = floor((dayNumber - 2415021.076998695) / 29.530588853).toLong()
    var monthStart = getNewMoonDay(k + 1, timeZone)
    if (monthStart > dayNumber) {
      monthStart = getNewMoonDay(k, timeZone)
    }

    var a11 = getLunarMonth11(year, timeZone)
    var b11 = a11
    val lunarYear: Int
    if (a11 >= monthStart) {
      lunarYear = year
      a11 = getLunarMonth11(year - 1, timeZone)
    } else {
      lunarYear = year + 1
      b11 = getLunarMonth11(year + 1, timeZone)
    }

    val lunarDay = (dayNumber - monthStart + 1).toInt()
    val diff = floor((monthStart - a11) / 29.0).toInt()
    var lunarLeap = false
    var lunarMonth = diff + 11

    if (b11 - a11 > 365) {
      val leapMonthDiff = getLeapMonthOffset(a11, timeZone)
      if (diff >= leapMonthDiff) {
        lunarMonth = diff + 10
        if (diff == leapMonthDiff) {
          lunarLeap = true
        }
      }
    }

    if (lunarMonth > 12) {
      lunarMonth -= 12
    }
    var adjustedYear = lunarYear
    if (lunarMonth >= 11 && diff < 4) {
      adjustedYear -= 1
    }

    return LunarDate(
      day = lunarDay,
      month = lunarMonth,
      year = adjustedYear,
      isLeapMonth = lunarLeap,
    )
  }

  private fun jdFromDate(dd: Int, mm: Int, yy: Int): Long {
    val a = (14 - mm) / 12
    val y = yy + 4800 - a
    val m = mm + 12 * a - 3
    var jd =
      dd.toLong() + (153L * m + 2L) / 5L + 365L * y + y / 4L - y / 100L + y / 400L - 32045L
    if (jd < 2299161L) {
      jd = dd.toLong() + (153L * m + 2L) / 5L + 365L * y + y / 4L - 32083L
    }
    return jd
  }

  private fun getNewMoonDay(k: Long, timeZone: Double): Long {
    val t = k / 1236.85
    val t2 = t * t
    val t3 = t2 * t
    val dr = PI / 180.0
    var jd1 = 2415020.75933 + 29.53058868 * k + 0.0001178 * t2 - 0.000000155 * t3
    jd1 += 0.00033 * sin((166.56 + 132.87 * t - 0.009173 * t2) * dr)

    val m = 359.2242 + 29.10535608 * k - 0.0000333 * t2 - 0.00000347 * t3
    val mPr = 306.0253 + 385.81691806 * k + 0.0107306 * t2 + 0.00001236 * t3
    val f = 21.2964 + 390.67050646 * k - 0.0016528 * t2 - 0.00000239 * t3

    var c1 = (0.1734 - 0.000393 * t) * sin(m * dr) + 0.0021 * sin(2 * dr * m)
    c1 -= 0.4068 * sin(mPr * dr) + 0.0161 * sin(dr * 2 * mPr)
    c1 -= 0.0004 * sin(dr * 3 * mPr)
    c1 += 0.0104 * sin(dr * 2 * f) - 0.0051 * sin(dr * (m + mPr))
    c1 -= 0.0074 * sin(dr * (m - mPr)) + 0.0004 * sin(dr * (2 * f + m))
    c1 -= 0.0004 * sin(dr * (2 * f - m)) - 0.0006 * sin(dr * (2 * f + mPr))
    c1 += 0.0010 * sin(dr * (2 * f - mPr)) + 0.0005 * sin(dr * (2 * mPr + m))

    val deltaT =
      if (t < -11.0) {
        0.001 + 0.000839 * t + 0.0002261 * t2 - 0.00000845 * t3 - 0.000000081 * t * t3
      } else {
        -0.000278 + 0.000265 * t + 0.000262 * t2
      }
    val jdNew = jd1 + c1 - deltaT
    return floor(jdNew + 0.5 + timeZone / 24.0).toLong()
  }

  private fun getSunLongitude(jdn: Long, timeZone: Double): Int {
    val t = (jdn - 2451545.5 - timeZone / 24.0) / 36525.0
    val t2 = t * t
    val dr = PI / 180.0
    val m = 357.52910 + 35999.05030 * t - 0.0001559 * t2 - 0.00000048 * t * t2
    val l0 = 280.46645 + 36000.76983 * t + 0.0003032 * t2
    var dl = (1.914600 - 0.004817 * t - 0.000014 * t2) * sin(dr * m)
    dl += (0.019993 - 0.000101 * t) * sin(dr * 2 * m) + 0.000290 * sin(dr * 3 * m)
    var l = l0 + dl
    l *= dr
    l -= PI * 2 * floor(l / (PI * 2))
    return floor(l / PI * 6).toInt()
  }

  private fun getLunarMonth11(yy: Int, timeZone: Double): Long {
    val off = jdFromDate(31, 12, yy) - 2415021L
    val k = floor(off / 29.530588853).toLong()
    var nm = getNewMoonDay(k, timeZone)
    val sunLong = getSunLongitude(nm, timeZone)
    if (sunLong >= 9) {
      nm = getNewMoonDay(k - 1, timeZone)
    }
    return nm
  }

  private fun getLeapMonthOffset(a11: Long, timeZone: Double): Int {
    val k = floor((a11 - 2415021.076998695) / 29.530588853 + 0.5).toLong()
    var last: Int
    var i = 1
    var arc = getSunLongitude(getNewMoonDay(k + i, timeZone), timeZone)
    do {
      last = arc
      i++
      arc = getSunLongitude(getNewMoonDay(k + i, timeZone), timeZone)
    } while (arc != last && i < 14)
    return i - 1
  }
}
