package com.nausealab.deotlog.category.repository;

import com.nausealab.deotlog.category.entity.Symptom;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SymptomRepository extends JpaRepository<Symptom, Long> {
}