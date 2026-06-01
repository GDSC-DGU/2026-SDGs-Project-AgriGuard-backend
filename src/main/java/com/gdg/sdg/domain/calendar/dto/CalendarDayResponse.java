package com.gdg.sdg.domain.calendar.dto;

import java.time.LocalDate;

public record CalendarDayResponse(
    LocalDate date,
    long count,
    long mildCount,
    long moderateCount,
    long severeCount,
    long treatmentRequiredCount) {}
