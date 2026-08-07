package com.nausealab.deotlog.record.repository;

import com.nausealab.deotlog.record.entity.Record;
import com.nausealab.deotlog.user.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface RecordRepository extends JpaRepository<Record, Long> {

    List<Record> findByUserOrderByRecordDateTimeDesc(User user);

    List<Record> findByUserAndRecordDateTimeBetween(
            User user,
            LocalDateTime start,
            LocalDateTime end
    );

    Optional<Record> findByRecordIdAndUser(
            Long recordId,
            User user
    );

}