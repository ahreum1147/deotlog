package com.nausealab.deotlog.record.entity;

import com.nausealab.deotlog.category.entity.Symptom;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "RecordSymptom")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class RecordSymptom {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "record_symptom_id")
    private Long recordSymptomId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "record_id", nullable = false)
    private Record record;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "symptom_id", nullable = false)
    private Symptom symptom;

    @Builder
    public RecordSymptom(
            Record record,
            Symptom symptom
    ) {
        this.record = record;
        this.symptom = symptom;
    }
}