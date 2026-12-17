package com.pawcare.service;

import com.pawcare.dto.DailyReport;
import com.pawcare.model.KennelType;
import com.pawcare.model.Stay;
import com.pawcare.model.StayStatus;
import com.pawcare.repository.StayRepository;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReportService {
  private final StayRepository stayRepository;

  public ReportService(StayRepository stayRepository) {
    this.stayRepository = stayRepository;
  }

  @Transactional(readOnly = true)
  public DailyReport dailyReport(String rawDate) {
    LocalDate date = InputParser.parseStrictDate(rawDate, "date");

    Map<String, DailyReport.KennelCapacity> capacity = new LinkedHashMap<>();
    for (KennelType type : KennelType.values()) {
      long used = stayRepository.countByCheckInDateAndKennelTypeAndStatus(date, type, StayStatus.BOOKED);
      int max = StayService.MAX_CAPACITY_PER_TYPE;
      capacity.put(type.name(), new DailyReport.KennelCapacity(max, used, Math.max(0, max - used)));
    }

    List<Stay> completed = stayRepository.findByCheckInDateAndStatusOrderByIdAsc(date, StayStatus.COMPLETED);
    long gross = completed.stream().mapToLong(Stay::getTotalPrice).sum();
    long fees = completed.stream().mapToLong(Stay::getTotalFee).sum();
    long discounts = completed.stream().mapToLong(s -> s.getDiscount() == null ? 0 : s.getDiscount()).sum();
    long net = completed.stream()
        .mapToLong(s -> s.getFinalAmount() != null ? s.getFinalAmount()
            : s.getTotalPrice() + s.getTotalFee() - (s.getDiscount() == null ? 0 : s.getDiscount()))
        .sum();
    return new DailyReport(date, capacity, completed.size(), gross, fees, discounts, net);
  }
}
