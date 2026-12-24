package com.example.carly.mapper;

import com.example.carly.dto.student.StudentRequest;
import com.example.carly.dto.student.StudentResponse;
import com.example.carly.model.HumanName;
import com.example.carly.model.Student;
import org.springframework.stereotype.Component;

@Component
public class StudentMapper {

    public StudentResponse toResponse(Student student) {
        return build(student, true);
    }

    public StudentResponse toListResponse(Student student) {
        return build(student, false);
    }

    private StudentResponse build(Student student, boolean includePhoto) {
        return new StudentResponse(
                student.getId(),
                includePhoto ? student.getPhotoBase64() : null,
                student.getSchoolId(),
                student.getInscriptionId(),
                student.getInscriptionDate(),
                student.getInscriptionSchoolDate(),
                student.getStatus(),
                student.getName(),
                student.getBirthDate(),
                student.getPlaceOfBirth(),
                student.getGender(),
                student.getFatherName(),
                student.getMotherName(),
                student.getAddress(),
                student.getPhoneNumber(),
                student.getRequestedLicense(),
                student.getOwnedLicense(),
                student.getNextExam()
        );
    }

    public Student toEntity(StudentRequest request) {
        Student student = new Student();

        HumanName name = new HumanName();
        name.setFirstName(request.name().firstName());
        name.setLastName(request.name().lastName());

        student.setName(name);
        student.setPhotoBase64(request.photoBase64());
        student.setSchoolId(request.schoolId());
        student.setInscriptionId(request.inscriptionId());
        student.setStatus(request.status());
        student.setBirthDate(request.birthDate());
        student.setPlaceOfBirth(request.placeOfBirth());
        student.setGender(request.gender());
        student.setFatherName(request.fatherName());
        student.setMotherName(request.motherName());
        student.setAddress(request.address());
        student.setPhoneNumber(request.phoneNumber());
        student.setInscriptionSchoolDate(request.inscriptionSchoolDate());
        student.setInscriptionDate(request.inscriptionDate());
        student.setRequestedLicense(request.requestedLicense());
        student.setOwnedLicense(request.ownedLicense());

        return student;
    }
}
