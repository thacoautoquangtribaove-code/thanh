package com.example

import com.example.data.model.CardStyle
import com.example.util.VietnameseLunarCalendar
import org.junit.Assert.assertEquals
import org.junit.Test

class ExampleUnitTest {

  @Test
  fun tet2026_matchesLunarNewYear() {
    val lunar = VietnameseLunarCalendar.convertSolarToLunar(day = 17, month = 2, year = 2026)
    assertEquals(1, lunar.day)
    assertEquals(1, lunar.month)
    assertEquals(2026, lunar.year)
    assertEquals("Bính Ngọ", lunar.canChiYear)
  }

  @Test
  fun tet2027_matchesLunarNewYear() {
    val lunar = VietnameseLunarCalendar.convertSolarToLunar(day = 6, month = 2, year = 2027)
    assertEquals(1, lunar.day)
    assertEquals(1, lunar.month)
    assertEquals(2027, lunar.year)
    assertEquals("Đinh Mùi", lunar.canChiYear)
  }

  @Test
  fun newYearDay2027_matchesLunarDate() {
    val lunar = VietnameseLunarCalendar.convertSolarToLunar(day = 1, month = 1, year = 2027)
    assertEquals(24, lunar.day)
    assertEquals(11, lunar.month)
    assertEquals(2026, lunar.year)
  }

  @Test
  fun cardStyle_mapsAllThreeShapesAndLegacyWide() {
    assertEquals(CardStyle.SQUARE, CardStyle.fromId("square"))
    assertEquals(CardStyle.CIRCLE, CardStyle.fromId("circle"))
    assertEquals(CardStyle.RECTANGLE, CardStyle.fromId("rectangle"))
    assertEquals(CardStyle.RECTANGLE, CardStyle.fromId("wide"))
  }
}
