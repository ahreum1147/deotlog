package com.nausealab.deotlog.record.dto.response;

import com.nausealab.deotlog.category.dto.response.IntensityResponse;
import com.nausealab.deotlog.category.dto.response.SymptomResponse;
import com.nausealab.deotlog.category.dto.response.TimeCategoryResponse;
import com.nausealab.deotlog.record.entity.RecordStatus;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Builder
public class RecordResponse {

    private Long recordId;

    private LocalDateTime recordDateTime;

    private TimeCategoryResponse timeCategory;

    private IntensityResponse intensity;

    private List<SymptomResponse> symptoms;

    private String food;

    private String emotion;

    private String summary;

    private String memo;

    private RecordStatus status;
}