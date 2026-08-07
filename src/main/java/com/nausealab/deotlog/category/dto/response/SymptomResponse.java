package com.nausealab.deotlog.category.dto.response;

import com.nausealab.deotlog.category.entity.Symptom;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class SymptomResponse {

    private Long symptomId;
    private String name;

    public static SymptomResponse from(Symptom entity) {
        return new SymptomResponse(
                entity.getSymptomId(),
                entity.getName()
        );
    }
}