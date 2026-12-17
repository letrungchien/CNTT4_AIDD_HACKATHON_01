package com.pawcare.config;

import java.time.LocalDate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/** Single source of "today" for business rules (PAWCARE_TODAY, default 2026-12-20). */
@Component
public class TodayProvider {
  private final LocalDate today;

  public TodayProvider(@Value("${pawcare.today:2026-12-20}") String configuredToday) {
    this.today = LocalDate.parse(configuredToday);
  }

  public LocalDate today() {
    return today;
  }
}
