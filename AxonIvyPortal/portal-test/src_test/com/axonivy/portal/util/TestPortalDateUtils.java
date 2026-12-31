package com.axonivy.portal.util;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;

import org.junit.jupiter.api.Test;

class TestPortalDateUtils {

  @Test
  void endOfDateIncludesTheLastDayOfTheYearEvenAtMidnight() {
    var zone = ZoneId.systemDefault();
    var lastDay = LocalDate.of(2026, 12, 31);
    var midnight = Date.from(lastDay.atStartOfDay(zone).toInstant());
    var expected = Date.from(lastDay.atTime(23, 59, 59, 999_000_000).atZone(zone).toInstant());

    assertEquals(expected, PortalDateUtils.getEndOfDate(midnight));
  }

  @Test
  void endOfMinuteIncludesTheWholeMinuteEvenAtZeroSeconds() {
    var minute = LocalDate.of(2026, 12, 31).atTime(12, 34).atZone(ZoneId.systemDefault());
    var expected = Date.from(minute.withSecond(59).withNano(999_000_000).toInstant());

    assertEquals(expected, PortalDateUtils.getEndOfMinute(Date.from(minute.toInstant())));
  }
}
