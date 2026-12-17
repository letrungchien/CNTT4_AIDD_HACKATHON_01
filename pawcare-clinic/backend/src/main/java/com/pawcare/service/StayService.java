package com.pawcare.service;

import static com.pawcare.service.InputParser.badRequest;

import com.fasterxml.jackson.databind.JsonNode;
import com.pawcare.config.TodayProvider;
import com.pawcare.dto.CreateStayRequest;
import com.pawcare.dto.RescheduleResponse;
import com.pawcare.exception.ApiException;
import com.pawcare.model.KennelType;
import com.pawcare.model.RescheduleLog;
import com.pawcare.model.Stay;
import com.pawcare.model.StayStatus;
import com.pawcare.repository.RescheduleLogRepository;
import com.pawcare.repository.StayRepository;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class StayService {
  public static final int MAX_CAPACITY_PER_TYPE = 4;
  public static final int MAX_RESCHEDULES = 2;
  public static final int MIN_NIGHTS = 1;
  public static final int MAX_NIGHTS = 30;
  public static final String LOYALTY_CODE_PAW10 = "PAW10";
  public static final int PAW10_MIN_NIGHTS = 2;
  public static final int PAW10_MAX_DISCOUNT = 100_000;

  private final StayRepository stayRepository;
  private final RescheduleLogRepository rescheduleLogRepository;
  private final TodayProvider todayProvider;

  public StayService(StayRepository stayRepository, RescheduleLogRepository rescheduleLogRepository,
      TodayProvider todayProvider) {
    this.stayRepository = stayRepository;
    this.rescheduleLogRepository = rescheduleLogRepository;
    this.todayProvider = todayProvider;
  }

  // ---------- Problem 1: list / filter ----------
  @Transactional(readOnly = true)
  public List<Stay> listStays(String petName, String status) {
    StayStatus statusFilter = null;
    if (status != null && !status.isEmpty()) {
      statusFilter = Arrays.stream(StayStatus.values())
          .filter(s -> s.name().equals(status))
          .findFirst()
          .orElseThrow(() -> badRequest("status must be one of BOOKED, CANCELLED, COMPLETED"));
    }
    String keyword = petName == null ? "" : petName.trim().toLowerCase(Locale.ROOT);
    final StayStatus wantedStatus = statusFilter;
    return stayRepository.findAll(Sort.by(Sort.Direction.ASC, "id")).stream()
        .filter(s -> wantedStatus == null || s.getStatus() == wantedStatus)
        .filter(s -> keyword.isEmpty() || s.getPetName().toLowerCase(Locale.ROOT).contains(keyword))
        .toList();
  }

  // ---------- Problem 1: create ----------
  @Transactional
  public Stay createStay(CreateStayRequest request) {
    if (request == null) {
      throw badRequest("Request body is required");
    }
    String petName = InputParser.requireText(request.petName(), "petName");
    String ownerName = InputParser.requireText(request.ownerName(), "ownerName");
    KennelType kennelType = parseKennelType(request.kennelType());
    LocalDate checkInDate = InputParser.parseStrictDate(request.checkInDate(), "checkInDate");
    if (checkInDate.isBefore(todayProvider.today())) {
      throw badRequest("checkInDate must not be before today (" + todayProvider.today() + ")");
    }
    int nights = InputParser.requireIntInRange(request.nights(), "nights", MIN_NIGHTS, MAX_NIGHTS);
    ensureCapacity(checkInDate, kennelType);

    Stay stay = new Stay();
    stay.setPetName(petName);
    stay.setOwnerName(ownerName);
    stay.setKennelType(kennelType);
    stay.setCheckInDate(checkInDate);
    stay.setNights(nights);
    stay.setTotalPrice(kennelType.getPricePerNight() * nights);
    stay.setStatus(StayStatus.BOOKED);
    stay.setRescheduleCount(0);
    stay.setTotalFee(0);
    return stayRepository.save(stay);
  }

  // ---------- Problem 1: cancel ----------
  @Transactional
  public Stay cancelStay(Long stayId) {
    Stay stay = findStay(stayId);
    requireBooked(stay, "cancelled");
    stay.setStatus(StayStatus.CANCELLED);
    return stayRepository.save(stay);
  }

  // ---------- Problem 2: reschedule ----------
  @Transactional
  public RescheduleResponse rescheduleStay(Long stayId, JsonNode rawNewDate) {
    Stay stay = findStay(stayId);
    requireBooked(stay, "rescheduled");

    LocalDate today = todayProvider.today();
    LocalDate newDate = InputParser.parseStrictDate(rawNewDate, "newDate");
    LocalDate oldDate = stay.getCheckInDate();
    if (newDate.equals(oldDate)) {
      throw badRequest("newDate must differ from the current checkInDate");
    }
    if (newDate.isBefore(today)) {
      throw badRequest("newDate must not be before today (" + today + ")");
    }
    if (stay.getRescheduleCount() >= MAX_RESCHEDULES) {
      throw new ApiException(HttpStatus.CONFLICT, "Maximum reschedule limit (" + MAX_RESCHEDULES + ") reached");
    }
    long daysBefore = ChronoUnit.DAYS.between(today, oldDate);
    if (daysBefore < 0) {
      throw new ApiException(HttpStatus.CONFLICT, "Check-in date has already passed; stay cannot be rescheduled");
    }
    ensureCapacity(newDate, stay.getKennelType());

    int fee = calculateRescheduleFee(daysBefore, stay.getTotalPrice());
    stay.setCheckInDate(newDate);
    stay.setRescheduleCount(stay.getRescheduleCount() + 1);
    stay.setTotalFee(stay.getTotalFee() + fee);
    Stay saved = stayRepository.save(stay);
    rescheduleLogRepository.save(new RescheduleLog(stay.getId(), oldDate, newDate, (int) daysBefore, fee, today));
    return new RescheduleResponse(saved, fee, rescheduleLogRepository.findByStayIdOrderByIdAsc(stay.getId()));
  }

  static int calculateRescheduleFee(long daysBefore, int totalPrice) {
    if (daysBefore >= 3) {
      return 0;
    }
    if (daysBefore >= 1) {
      return (int) Math.round(totalPrice * 0.15);
    }
    return (int) Math.round(totalPrice * 0.30);
  }

  @Transactional(readOnly = true)
  public List<RescheduleLog> getHistory(Long stayId) {
    findStay(stayId);
    return rescheduleLogRepository.findByStayIdOrderByIdAsc(stayId);
  }

  // ---------- Problem 3: complete ----------
  @Transactional
  public Stay completeStay(Long stayId, JsonNode rawLoyaltyCode) {
    Stay stay = findStay(stayId);
    requireBooked(stay, "completed");

    int discount = 0;
    if (!InputParser.isMissing(rawLoyaltyCode)) {
      if (!rawLoyaltyCode.isTextual()) {
        throw badRequest("loyaltyCode must be a string");
      }
      String code = rawLoyaltyCode.asText().trim();
      if (!code.isEmpty()) {
        if (!LOYALTY_CODE_PAW10.equals(code)) {
          throw badRequest("Invalid loyaltyCode");
        }
        if (stay.getNights() < PAW10_MIN_NIGHTS) {
          throw badRequest("PAW10 requires a stay of at least " + PAW10_MIN_NIGHTS + " nights");
        }
        discount = (int) Math.min(Math.round(stay.getTotalPrice() * 0.10), PAW10_MAX_DISCOUNT);
      }
    }
    stay.setDiscount(discount);
    stay.setFinalAmount(stay.getTotalPrice() + stay.getTotalFee() - discount);
    stay.setStatus(StayStatus.COMPLETED);
    return stayRepository.save(stay);
  }

  // ---------- helpers ----------
  private Stay findStay(Long stayId) {
    return stayRepository.findById(stayId)
        .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Stay #" + stayId + " not found"));
  }

  private static void requireBooked(Stay stay, String action) {
    if (stay.getStatus() != StayStatus.BOOKED) {
      throw new ApiException(HttpStatus.CONFLICT,
          "Only BOOKED stays can be " + action + " (current status: " + stay.getStatus() + ")");
    }
  }

  private void ensureCapacity(LocalDate date, KennelType kennelType) {
    long used = stayRepository.countByCheckInDateAndKennelTypeAndStatus(date, kennelType, StayStatus.BOOKED);
    if (used >= MAX_CAPACITY_PER_TYPE) {
      throw new ApiException(HttpStatus.CONFLICT,
          kennelType + " kennels on " + date + " are full (" + MAX_CAPACITY_PER_TYPE + " BOOKED)");
    }
  }

  private static KennelType parseKennelType(JsonNode node) {
    if (!InputParser.isMissing(node) && node.isTextual()) {
      for (KennelType type : KennelType.values()) {
        if (type.name().equals(node.asText().trim())) {
          return type;
        }
      }
    }
    throw badRequest("kennelType must be SMALL or LARGE");
  }
}
