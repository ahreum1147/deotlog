package com.nausealab.deotlog.record.dto.request;

import lombok.Getter;

import java.time.LocalDateTime;
import java.util.List;

@Getter
public class RecordUpdateRequest {

    private Long timeCategoryId;

    private Long intensityId;

    private LocalDateTime recordDateTime;

    private String memo;

}