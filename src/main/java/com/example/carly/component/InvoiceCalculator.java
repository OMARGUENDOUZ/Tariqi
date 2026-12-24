package com.example.carly.component;

import com.example.carly.model.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Component
public class InvoiceCalculator {

    private static final Logger log = LoggerFactory.getLogger(InvoiceCalculator.class);
    private static final ObjectMapper MAPPER = new ObjectMapper();

    public InvoiceCalculationResult calculate(Student student, Pricing pricing, List<ExamStudent> exams) {
        BigDecimal baseFee = orZero(pricing.getBaseCourseFee());
        BigDecimal examFee = orZero(pricing.getExamUnitFee());
        BigDecimal stampFee = orZero(pricing.getStampUnitFee());

        BigDecimal totalExamFees = BigDecimal.ZERO;
        List<Map<String, Object>> items = new ArrayList<>();

        items.add(item("Frais de formation (" + student.getRequestedLicense() + ")", baseFee));

        for (ExamStudent exam : exams) {
            BigDecimal examTotal = BigDecimal.ZERO;
            String dateLabel = exam.getDate() != null ? exam.getDate().toString() : "date inconnue";
            String desc = "Examen " + exam.getCategory() + " (" + dateLabel + ")";

            if (exam.getResult() == ExamResult.ABSENT_UNJUSTIFIED) {
                if (pricing.isBillExamOnUnjustifiedAbsence()) {
                    examTotal = examTotal.add(examFee);
                    desc += " [Exam Factur\u00e9]";
                }
                if (pricing.isBillStampOnUnjustifiedAbsence()) {
                    examTotal = examTotal.add(stampFee);
                    desc += " + Timbre (Absence NJ)";
                }
            } else if (exam.getResult() == ExamResult.ABSENT_JUSTIFIED) {
                if (pricing.isBillExamOnJustifiedAbsence()) {
                    examTotal = examTotal.add(examFee);
                    desc += " [Exam Factur\u00e9]";
                }
                if (pricing.isBillStampOnJustifiedAbsence()) {
                    examTotal = examTotal.add(stampFee);
                    desc += " + Timbre (Absence J)";
                }
            } else {
                examTotal = examTotal.add(examFee).add(stampFee);
                desc += " + Timbre";
            }

            if (examTotal.compareTo(BigDecimal.ZERO) > 0) {
                totalExamFees = totalExamFees.add(examTotal);
                items.add(item(desc, examTotal));
            }
        }

        BigDecimal totalAmount = baseFee.add(totalExamFees);
        return new InvoiceCalculationResult(totalAmount, serializeBreakdown(items));
    }

    private static BigDecimal orZero(BigDecimal value) {
        return value != null ? value : BigDecimal.ZERO;
    }

    private static Map<String, Object> item(String description, BigDecimal amount) {
        Map<String, Object> item = new LinkedHashMap<>();
        item.put("description", description);
        item.put("amount", amount);
        return item;
    }

    private String serializeBreakdown(List<Map<String, Object>> items) {
        try {
            return MAPPER.writeValueAsString(items);
        } catch (Exception e) {
            log.error("Unable to serialize invoice breakdown", e);
            throw new IllegalStateException("Unable to serialize invoice breakdown", e);
        }
    }

    public record InvoiceCalculationResult(BigDecimal totalAmount, String breakdown) {
    }
}
