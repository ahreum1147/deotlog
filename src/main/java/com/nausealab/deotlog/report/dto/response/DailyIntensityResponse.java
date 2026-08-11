package com.nausealab.deotlog.report.dto.response;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDate;

@Getter
@Builder
public class DailyIntensityResponse {

    private LocalDate date;

    private double averageIntensity;

    private int recordCount;
}