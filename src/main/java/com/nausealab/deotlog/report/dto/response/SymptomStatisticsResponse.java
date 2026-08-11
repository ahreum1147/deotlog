package com.nausealab.deotlog.report.dto.response;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class SymptomStatisticsResponse {

    private Long symptomId;

    private String symptom;

    private int count;
}