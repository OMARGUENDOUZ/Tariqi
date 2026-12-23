package com.example.carly.repository;

import com.example.carly.model.ExamSlot;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ExamSlotRepository extends JpaRepository<ExamSlot, Long> {
    List<ExamSlot> findByActive(Boolean active);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from ExamSlot s where s.id = :id")
    Optional<ExamSlot> findByIdForUpdate(@Param("id") Long id);
}
