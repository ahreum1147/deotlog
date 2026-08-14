package com.nausealab.deotlog.ai.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@NoArgsConstructor
public class CompleteRecordRequest {

    // Record 정보
    @NotNull
    private Long timeCategoryId;
    @NotNull
    private Long intensityId;
    @NotNull
    private LocalDateTime recordDateTime;
    private String memo;

    // AiAnalysis 정보
    @NotBlank
    private String aiSummary;
    @NotBlank
    private String triggerFactor;
    @NotBlank
    private String reliefFactor;
    @NotBlank
    private String nauseaType;
    @NotBlank
    private String symptomSummary;
    @NotBlank
    private String situationAnalysis;
    @NotBlank
    private String foodAnalysis;
    @NotBlank
    private String emotionAnalysis;
}