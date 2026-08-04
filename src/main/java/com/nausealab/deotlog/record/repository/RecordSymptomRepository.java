package com.nausealab.deotlog.record.repository;

import com.nausealab.deotlog.record.entity.RecordSymptom;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RecordSymptomRepository extends JpaRepository<RecordSymptom, Long> {
}