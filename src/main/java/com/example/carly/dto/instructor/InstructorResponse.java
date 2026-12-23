package com.example.carly.dto.instructor;

import com.example.carly.model.InstructorStatus;

import java.util.Date;
import java.util.List;

public record InstructorResponse(
        Long id,
        String firstName,
        String lastName,
        Date birthDate,
        String placeOfBirth,
        String address,
        String phone,
        String licenseNumber,
        List<String> categories,
        InstructorStatus status
) {
}
