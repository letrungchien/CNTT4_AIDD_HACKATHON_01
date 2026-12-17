package com.pawcare.controller;

import com.pawcare.dto.CompleteRequest;
import com.pawcare.dto.CreateStayRequest;
import com.pawcare.dto.RescheduleRequest;
import com.pawcare.dto.RescheduleResponse;
import com.pawcare.model.RescheduleLog;
import com.pawcare.model.Stay;
import com.pawcare.service.StayService;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/stays")
public class StayController {
  private final StayService stayService;

  public StayController(StayService stayService) {
    this.stayService = stayService;
  }

  @GetMapping
  public List<Stay> listStays(@RequestParam(required = false) String petName,
      @RequestParam(required = false) String status) {
    return stayService.listStays(petName, status);
  }

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public Stay createStay(@RequestBody CreateStayRequest request) {
    return stayService.createStay(request);
  }

  @PostMapping("/{id}/cancel")
  public Stay cancelStay(@PathVariable Long id) {
    return stayService.cancelStay(id);
  }

  @PostMapping("/{id}/reschedule")
  public RescheduleResponse rescheduleStay(@PathVariable Long id,
      @RequestBody(required = false) RescheduleRequest request) {
    return stayService.rescheduleStay(id, request == null ? null : request.newDate());
  }

  @GetMapping("/{id}/history")
  public List<RescheduleLog> getHistory(@PathVariable Long id) {
    return stayService.getHistory(id);
  }

  @PostMapping("/{id}/complete")
  public Stay completeStay(@PathVariable Long id, @RequestBody(required = false) CompleteRequest request) {
    return stayService.completeStay(id, request == null ? null : request.loyaltyCode());
  }
}
