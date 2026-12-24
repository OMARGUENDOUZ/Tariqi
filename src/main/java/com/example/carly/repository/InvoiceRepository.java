package com.example.carly.repository;

import com.example.carly.model.Invoice;
import lombok.NonNull;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface InvoiceRepository extends JpaRepository<@NonNull Invoice, @NonNull Long> {

    boolean existsByStudentId(Long studentId);

    Optional<Invoice> findFirstByStudentIdOrderByIdAsc(Long studentId);
}
