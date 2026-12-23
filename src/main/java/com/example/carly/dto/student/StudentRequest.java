package com.example.carly.dto.student;

import com.example.carly.model.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.Date;
import java.util.List;

public record StudentRequest(
        String photoBase64,
        @NotBlank String schoolId,
        String inscriptionId,
        StudentStatus status,
        @NotNull @Valid Name name,
        @NotNull Date birthDate,
        String placeOfBirth,
        GenderType gender,
        HumanName fatherName,
        HumanName motherName,
        @NotBlank String address,
        @NotBlank String phoneNumber,
        @NotNull Date inscriptionSchoolDate,
        Date inscriptionDate,
        @NotNull LicenseCategory requestedLicense,
        List<License> ownedLicense
) {

    public record Name(
            @NotBlank String firstName,
            @NotBlank String lastName
    ) {
    }
}
