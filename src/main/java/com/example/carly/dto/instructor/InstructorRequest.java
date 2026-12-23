package com.example.carly.dto.instructor;

import com.example.carly.model.InstructorStatus;
import com.fasterxml.jackson.annotation.JsonAlias;
import jakarta.validation.constraints.NotBlank;

import java.util.Date;
import java.util.List;

public record InstructorRequest(
        @NotBlank String firstName,
        @NotBlank String lastName,
        Date birthDate,
        String placeOfBirth,
        String address,
        @NotBlank @JsonAlias("phoneNumber") String phone,
        String licenseNumber,
        List<String> categories,
        InstructorStatus status
) {
}
