package com.nausealab.deotlog.record.dto.request;

import lombok.Getter;

import java.time.LocalDateTime;
import java.util.List;

@Getter
public class RecordUpdateRequest {

    private Long timeCategoryId;

    private Long intensityId;

    private List<Long> symptomIds;

    private LocalDateTime recordDateTime;

    private String food;

    private String emotion;

    private String summary;

    private String memo;

}