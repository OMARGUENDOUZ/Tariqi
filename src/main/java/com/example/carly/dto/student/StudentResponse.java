package com.example.carly.dto.student;

import com.example.carly.model.*;

import java.util.Date;
import java.util.List;

public record StudentResponse(
        Long id,
        String photoBase64,
        String schoolId,
        String inscriptionId,
        Date inscriptionDate,
        Date inscriptionSchoolDate,
        StudentStatus status,
        HumanName name,
        Date birthDate,
        String placeOfBirth,
        GenderType gender,
        HumanName fatherName,
        HumanName motherName,
        String address,
        String phoneNumber,
        LicenseCategory requestedLicense,
        List<License> ownedLicense,
        ExamCategory nextExam
) {
}
