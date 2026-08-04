package com.nausealab.deotlog.category.repository;

import com.nausealab.deotlog.category.entity.TimeCategory;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TimeCategoryRepository extends JpaRepository<TimeCategory, Long> {
}