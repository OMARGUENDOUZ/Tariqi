package com.example.carly.mapper;

import com.example.carly.dto.invoice.InvoiceRequest;
import com.example.carly.dto.invoice.InvoiceResponse;
import com.example.carly.model.Invoice;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;

@Component
public class InvoiceMapper {

    private final ObjectMapper objectMapper;

    public InvoiceMapper(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public InvoiceResponse toResponse(Invoice invoice) {
        return new InvoiceResponse(
                invoice.getId(),
                invoice.getStudentId(),
                invoice.getStatus(),
                invoice.getBaseCourseFee(),
                invoice.getExamUnitFee(),
                invoice.getStampUnitFee(),
                invoice.getTotalAmount(),
                invoice.getPaidAmount(),
                parseBreakdown(invoice.getBreakdown())
        );
    }

    public Invoice toEntity(InvoiceRequest request) {
        Invoice invoice = new Invoice();
        invoice.setStudentId(request.studentId());
        invoice.setStatus(request.status());
        invoice.setBaseCourseFee(request.baseCourseFee());
        invoice.setExamUnitFee(request.examUnitFee());
        invoice.setStampUnitFee(request.stampUnitFee());
        invoice.setTotalAmount(request.totalAmount());
        invoice.setPaidAmount(request.paidAmount());
        JsonNode breakdown = request.breakdown();
        invoice.setBreakdown(breakdown == null || breakdown.isNull() ? null : breakdown.toString());
        return invoice;
    }

    private JsonNode parseBreakdown(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        try {
            return objectMapper.readTree(raw);
        } catch (JsonProcessingException e) {
            return null;
        }
    }
}
