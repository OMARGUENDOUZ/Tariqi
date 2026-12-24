package com.example.carly.service;

import com.example.carly.dto.StudentFilterDto;
import com.example.carly.exception.BusinessRuleException;
import com.example.carly.exception.ResourceNotFoundException;
import com.example.carly.model.*;
import com.example.carly.repository.ExamRepository;
import com.example.carly.repository.InvoiceRepository;
import com.example.carly.repository.PaymentRepository;
import com.example.carly.repository.StudentRepository;
import com.example.carly.specification.StudentSpecifications;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class StudentService {

    private final ExamRepository examRepository;
    private final StudentRepository studentRepository;
    private final PaymentRepository paymentRepository;
    private final InvoiceRepository invoiceRepository;

    public StudentService(StudentRepository studentRepository,
                          ExamRepository examRepository,
                          PaymentRepository paymentRepository,
                          InvoiceRepository invoiceRepository) {
        this.studentRepository = studentRepository;
        this.examRepository = examRepository;
        this.paymentRepository = paymentRepository;
        this.invoiceRepository = invoiceRepository;
    }

    private Specification<Student> buildSpecification(StudentFilterDto filters) {
        return Specification.where(StudentSpecifications.hasFirstName(filters.getFirstName()))
                .and(StudentSpecifications.hasLastName(filters.getLastName()))
                .and(StudentSpecifications.hasFatherFirstName(filters.getFatherFirstName()))
                .and(StudentSpecifications.hasFatherLastName(filters.getFatherLastName()))
                .and(StudentSpecifications.hasMotherFirstName(filters.getMotherFirstName()))
                .and(StudentSpecifications.hasMotherLastName(filters.getMotherLastName()))
                .and(StudentSpecifications.hasPhoneNumber(filters.getPhoneNumber()))
                .and(StudentSpecifications.hasGender(filters.getGender()))
                .and(StudentSpecifications.hasRequestedLicense(filters.getRequestedLicense()))
                .and(StudentSpecifications.hasStatus(filters.getStatus()))
                .and(StudentSpecifications.hasExamStatus(filters.getExamStatus()))
                .and(StudentSpecifications.hasExamOnDate(filters.getExamDate()))
                .and(StudentSpecifications.hasExamCategory(filters.getExamCategory()))
                .and(StudentSpecifications.hasExamResult(filters.getExamResult()));
    }

    public List<Student> findWithFilters(StudentFilterDto filters) {
        List<Student> students = studentRepository.findAll(buildSpecification(filters));
        populateTransientFields(students);
        return students;
    }

    public Page<Student> findAll(StudentFilterDto filters, Pageable pageable) {
        Page<Student> page = studentRepository.findAll(buildSpecification(filters), pageable);
        populateTransientFields(page.getContent());
        return page;
    }

    public Page<Student> findAll(Pageable pageable) {
        Page<Student> page = studentRepository.findAll(pageable);
        populateTransientFields(page.getContent());
        return page;
    }

    private void populateTransientFields(List<Student> students) {
        if (students.isEmpty()) {
            return;
        }

        List<Long> studentIds = students.stream().map(Student::getId).toList();
        Map<Long, List<ExamStudent>> examsByStudent = examRepository.findByStudentIdIn(studentIds).stream()
                .collect(Collectors.groupingBy(ExamStudent::getStudentId));

        for (Student student : students) {
            List<ExamStudent> exams = examsByStudent.getOrDefault(student.getId(), List.of());

            if (!exams.isEmpty()) {
                exams.stream()
                        .filter(e -> e.getResult() != ExamResult.ABSENT_JUSTIFIED
                                && e.getResult() != ExamResult.ABSENT_UNJUSTIFIED
                                && e.getResult() != ExamResult.PENDING)
                        .sorted(Comparator.<ExamStudent, Date>comparing(ExamStudent::getDate,
                                Comparator.nullsFirst(Comparator.<Date>naturalOrder())).reversed())
                        .findFirst()
                        .ifPresent(student::setLastExam);
            }

            boolean hasCode = exams.stream().anyMatch(e -> e.getCategory() == ExamCategory.CODE
                    && e.getResult() == ExamResult.PASS);
            boolean hasCreneau = exams.stream()
                    .anyMatch(e -> e.getCategory() == ExamCategory.CRENEAU
                            && e.getResult() == ExamResult.PASS);
            boolean hasConduite = exams.stream()
                    .anyMatch(e -> e.getCategory() == ExamCategory.CONDUITE
                            && e.getResult() == ExamResult.PASS);

            if (!hasCode) {
                student.setNextExam(ExamCategory.CODE);
            } else if (!hasCreneau) {
                student.setNextExam(ExamCategory.CRENEAU);
            } else if (!hasConduite) {
                student.setNextExam(ExamCategory.CONDUITE);
            } else {
                student.setNextExam(null);
            }
        }
    }

    public Student uploadPhotoBase64(Long id, String payload) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student", id));
        student.setPhotoBase64(payload);
        return studentRepository.save(student);
    }

    public Optional<Student> findById(Long id) {
        return studentRepository.findById(id);
    }

    public Student create(Student student) {
        if (student.getStatus() == null) {
            student.setStatus(StudentStatus.REGISTERED);
        }
        if (student.getInscriptionSchoolDate() == null) {
            student.setInscriptionSchoolDate(new Date());
        }
        if (student.getInscriptionDate() == null) {
            student.setInscriptionDate(student.getInscriptionSchoolDate());
        }
        return studentRepository.save(student);
    }

    public Student update(Long id, Student patch) {
        Student existing = studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student", id));
        existing.setName(patch.getName());
        existing.setSchoolId(patch.getSchoolId());
        existing.setBirthDate(patch.getBirthDate());
        existing.setAddress(patch.getAddress());
        existing.setPhoneNumber(patch.getPhoneNumber());
        existing.setRequestedLicense(patch.getRequestedLicense());
        if (patch.getPhotoBase64() != null) {
            existing.setPhotoBase64(patch.getPhotoBase64());
        }
        if (patch.getInscriptionId() != null) {
            existing.setInscriptionId(patch.getInscriptionId());
        }
        if (patch.getStatus() != null) {
            existing.setStatus(patch.getStatus());
        }
        if (patch.getPlaceOfBirth() != null) {
            existing.setPlaceOfBirth(patch.getPlaceOfBirth());
        }
        if (patch.getGender() != null) {
            existing.setGender(patch.getGender());
        }
        if (patch.getFatherName() != null) {
            existing.setFatherName(patch.getFatherName());
        }
        if (patch.getMotherName() != null) {
            existing.setMotherName(patch.getMotherName());
        }
        if (patch.getInscriptionDate() != null) {
            existing.setInscriptionDate(patch.getInscriptionDate());
        }
        if (patch.getInscriptionSchoolDate() != null) {
            existing.setInscriptionSchoolDate(patch.getInscriptionSchoolDate());
        }
        if (patch.getOwnedLicense() != null) {
            existing.setOwnedLicense(patch.getOwnedLicense());
        }
        return studentRepository.save(existing);
    }

    @Transactional
    public void deleteById(Long id) {
        if (!studentRepository.existsById(id)) {
            throw new ResourceNotFoundException("Student", id);
        }
        if (paymentRepository.existsByStudent_Id(id) || invoiceRepository.existsByStudentId(id)) {
            throw new BusinessRuleException("STUDENT_HAS_FINANCIAL_RECORDS",
                    "Student has payments or invoices and cannot be deleted");
        }
        examRepository.deleteByStudentId(id);
        studentRepository.deleteById(id);
    }

    public boolean existsById(Long id) {
        return studentRepository.existsById(id);
    }
}
