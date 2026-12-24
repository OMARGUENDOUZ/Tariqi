package com.example.carly.service;

import com.example.carly.dto.examstudent.ExamStudentFilter;
import com.example.carly.exception.ExamRegistrationException;
import com.example.carly.exception.ResourceNotFoundException;
import com.example.carly.model.*;
import com.example.carly.repository.ExamRepository;
import com.example.carly.repository.ExamSlotRepository;
import com.example.carly.repository.PricingRepository;
import com.example.carly.repository.StudentRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class ExamService {

    private final ExamRepository examRepository;
    private final ExamSlotRepository examSlotRepository;
    private final StudentRepository studentRepository;
    private final PricingRepository pricingRepository;

    public ExamService(ExamRepository examRepository, ExamSlotRepository examSlotRepository,
                       StudentRepository studentRepository, PricingRepository pricingRepository) {
        this.examRepository = examRepository;
        this.examSlotRepository = examSlotRepository;
        this.studentRepository = studentRepository;
        this.pricingRepository = pricingRepository;
    }

    public Optional<ExamStudent> findById(long id) {
        return examRepository.findById(id);
    }

    public List<ExamStudent> findWithFilter(ExamStudentFilter filter) {
        List<ExamStudent> base;
        if (filter.examSlotId() != null) {
            base = examRepository.findByExamSlotId(filter.examSlotId());
        } else if (filter.studentId() != null) {
            base = examRepository.findByStudentId(filter.studentId());
        } else if (filter.status() != null) {
            base = examRepository.findByStatus(filter.status());
        } else {
            return examRepository.findAll();
        }

        return base.stream()
                .filter(e -> filter.examSlotId() == null || filter.examSlotId().equals(e.getExamSlotId()))
                .filter(e -> filter.studentId() == null || filter.studentId().equals(e.getStudentId()))
                .filter(e -> filter.status() == null || filter.status() == e.getStatus())
                .toList();
    }

    public Page<ExamStudent> findAll(Pageable pageable) {
        return examRepository.findAll(pageable);
    }

    @Transactional
    public ExamStudent update(long id, ExamStudent patch) {
        ExamStudent existing = examRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("ExamStudent", id));
        if (patch.getResult() != null) {
            existing.setResult(patch.getResult());
        }
        if (patch.getStatus() != null) {
            existing.setStatus(patch.getStatus());
        }
        if (patch.getCategory() != null) {
            existing.setCategory(patch.getCategory());
        }
        return examRepository.save(existing);
    }

    public void deleteById(long id) {
        if (!examRepository.existsById(id)) {
            throw new ResourceNotFoundException("ExamStudent", id);
        }
        examRepository.deleteById(id);
    }

    public boolean existsById(long id) {
        return examRepository.existsById(id);
    }

    @Transactional
    public ExamStudent registerStudentForExam(Long studentId, Long examSlotId, ExamCategory category) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student", studentId));
        ExamSlot slot = examSlotRepository.findByIdForUpdate(examSlotId)
                .orElseThrow(() -> new ResourceNotFoundException("ExamSlot", examSlotId));

        if (!slot.isActive()) {
            throw new ExamRegistrationException("Exam slot is not active");
        }

        checkEligibility(student, category);

        if (examRepository.existsByStudentIdAndCategoryAndStatus(student.getId(), category, ExamStatus.PLANNED)) {
            throw new ExamRegistrationException("Student already has a planned " + category + " exam");
        }

        Pricing pricing = pricingRepository.findByLicenseCategoryAndActiveTrue(student.getRequestedLicense())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No active pricing found for category: " + student.getRequestedLicense()));

        long currentCount = examRepository.countByExamSlotIdAndCategory(examSlotId, category);
        int maxCapacity = pricing.getMaxVehicles() * pricing.getCandidatesPerVehicle();

        if (currentCount >= maxCapacity) {
            throw new ExamRegistrationException("Exam slot is full for category " + category);
        }

        LocalDate slotDate = slot.getExamDate();

        boolean hasExamOnDate = examRepository.findByStudentId(student.getId()).stream()
                .anyMatch(e -> e.getDate() != null
                        && e.getResult() != ExamResult.FAIL
                        && new java.sql.Date(e.getDate().getTime()).toLocalDate().equals(slotDate));

        if (hasExamOnDate) {
            throw new ExamRegistrationException("Student already has an exam scheduled on this date");
        }

        ExamStudent registration = new ExamStudent();
        registration.setStudentId(student.getId());
        registration.setExamSlotId(slot.getId());
        registration.setCategory(category);
        registration.setStatus(ExamStatus.PLANNED);
        registration.setResult(ExamResult.PENDING);
        registration.setDate(java.sql.Date.valueOf(slotDate));

        return examRepository.save(registration);
    }

    private void checkEligibility(Student student, ExamCategory category) {
        boolean alreadyPassed = examRepository.existsByStudentIdAndCategoryAndResult(student.getId(),
                category, ExamResult.PASS);
        if (alreadyPassed) {
            throw new ExamRegistrationException("Student has already passed " + category + " exam.");
        }

        if (category == ExamCategory.CRENEAU) {
            boolean codePassed = examRepository.existsByStudentIdAndCategoryAndResult(student.getId(),
                    ExamCategory.CODE, ExamResult.PASS);
            if (!codePassed) {
                throw new ExamRegistrationException("Prerequisite failed: Must pass CODE before CRENEAU.");
            }
        } else if (category == ExamCategory.CONDUITE) {
            boolean creneauPassed = examRepository.existsByStudentIdAndCategoryAndResult(student.getId(),
                    ExamCategory.CRENEAU, ExamResult.PASS);
            if (!creneauPassed) {
                throw new ExamRegistrationException("Prerequisite failed: Must pass CRENEAU before CONDUITE.");
            }
        }
    }
}
