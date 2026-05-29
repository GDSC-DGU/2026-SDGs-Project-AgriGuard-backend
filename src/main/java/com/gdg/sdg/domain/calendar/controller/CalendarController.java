package com.gdg.sdg.domain.calendar.controller;

import com.gdg.sdg.domain.calendar.dto.CalendarDayResponse;
import com.gdg.sdg.domain.calendar.dto.CalendarDiagnosisResponse;
import com.gdg.sdg.domain.calendar.service.CalendarService;
import com.gdg.sdg.global.common.ApiResponse;
import com.gdg.sdg.global.resolver.CurrentUserId;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/calendar")
@RequiredArgsConstructor
public class CalendarController {

  private final CalendarService calendarService;

  @GetMapping("/diagnoses")
  public ResponseEntity<ApiResponse<List<CalendarDayResponse>>> getMonthlyCalendar(
      @CurrentUserId UUID userId, @RequestParam int year, @RequestParam int month) {
    return ResponseEntity.ok(
        ApiResponse.ok(calendarService.getMonthlyCalendar(userId, year, month)));
  }

  @GetMapping("/diagnoses/{date}")
  public ResponseEntity<ApiResponse<List<CalendarDiagnosisResponse>>> getDiagnosesByDate(
      @CurrentUserId UUID userId,
      @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
    return ResponseEntity.ok(ApiResponse.ok(calendarService.getDiagnosesByDate(userId, date)));
  }
}
