package com.pawcare.dto;

import java.time.LocalDate;
import java.util.Map;

public record DailyReport(
    LocalDate date,
    Map<String, KennelCapacity> capacity,
    int completedCount,
    long grossRevenue,
    long totalRescheduleFee,
    long totalDiscount,
    long netRevenue) {

  public record KennelCapacity(int capacity, long used, long available) {}
}
