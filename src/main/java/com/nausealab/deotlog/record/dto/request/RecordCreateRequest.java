package com.nausealab.deotlog.record.dto.request;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.List;

@Getter
public class RecordCreateRequest {

    @NotNull
    private Long timeCategoryId;

    @NotNull
    private Long intensityId;

    @NotEmpty
    private List<Long> symptomIds;

    @NotNull
    private LocalDateTime recordDateTime;

    private String food;

    private String emotion;

    private String memo;

}