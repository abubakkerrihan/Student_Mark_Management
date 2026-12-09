
package com.example.marks.service;

import com.example.marks.dto.StudentMarkDTO;
import com.example.marks.entity.StudentMark;
import com.example.marks.exception.InvalidRequestException;
import com.example.marks.exception.ResourceNotFoundException;
import com.example.marks.repository.MarkRepository;

import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

@Service
@Transactional
public class MarkServiceImpl implements MarkService {

    private final MarkRepository repository;

    private static final Set<String> ALLOWED_SUBJECTS = Set.of(
        "Mathematics",
        "Physics",
        "Chemistry",
        "Computer Science",
        "English",
        "Biology"
    );

    public MarkServiceImpl(MarkRepository repository) {
        this.repository = repository;
    }

    // ADD STUDENT RECORD
    @Override
    public StudentMarkDTO addMark(StudentMarkDTO dto) {

        validate(dto);

        StudentMark entity = new StudentMark();

        copyToEntity(dto, entity);

        return toDto(repository.save(entity));
    }

    // GET ALL STUDENT RECORDS
    @Override
    @Transactional(readOnly = true)
    public List<StudentMarkDTO> getAllMarks() {

        return toDtoList(repository.findAll());
    }

    // GET STUDENT BY ID
    @Override
    @Transactional(readOnly = true)
    public StudentMarkDTO getMarkById(Integer studentId) {

        return toDto(findOrThrow(studentId));
    }

    // UPDATE STUDENT RECORD
    @Override
    public StudentMarkDTO updateMark(
            Integer studentId,
            StudentMarkDTO dto) {

        validate(dto);

        StudentMark entity = findOrThrow(studentId);

        copyToEntity(dto, entity);

        return toDto(repository.save(entity));
    }

    // DELETE STUDENT RECORD
    @Override
    public void deleteMark(Integer studentId) {

        repository.delete(findOrThrow(studentId));
    }

    // FILTER BY MINIMUM MARKS
    @Override
    @Transactional(readOnly = true)
    public List<StudentMarkDTO> getByThreshold(Integer minMarks) {

        checkRange(minMarks, "Minimum marks");

        return toDtoList(
            repository.findByMarksGreaterThanEqual(minMarks)
        );
    }

    // SEARCH BY SUBJECT
    @Override
    @Transactional(readOnly = true)
    public List<StudentMarkDTO> getBySubject(String subject) {

        checkSubject(subject);

        return toDtoList(
            repository.findBySubjectIgnoreCase(subject.trim())
        );
    }

    // GET TOP SCORERS
    @Override
    @Transactional(readOnly = true)
    public List<StudentMarkDTO> getTopScorers(Integer limit) {

        if (limit == null || limit < 1 || limit > 100) {

            throw new InvalidRequestException(
                "Top scorers limit must be between 1 and 100."
            );
        }

        return toDtoList(
            repository.findTopNByOrderByMarksDesc(
                PageRequest.of(0, limit)
            )
        );
    }

    // VALIDATE STUDENT DETAILS
    private void validate(StudentMarkDTO dto) {

        if (dto == null) {

            throw new InvalidRequestException(
                "Student details are required."
            );
        }

        // NAME VALIDATION
        String name = dto.getStudentName();

        if (name == null || name.isBlank()) {

            throw new InvalidRequestException(
                "Student name is required."
            );
        }

        name = name.trim().replaceAll("\\s+", " ");

        if (name.length() > 100) {

            throw new InvalidRequestException(
                "Student name cannot exceed 100 characters."
            );
        }

        if (!name.matches(
            "^[\\p{L}\\p{M}]+(?:[ .'-][\\p{L}\\p{M}]+)*$"
        )) {

            throw new InvalidRequestException(
                "Enter a valid student name without numbers or special symbols."
            );
        }

        // MARKS VALIDATION
        checkRange(dto.getMarks(), "Marks");

        // SUBJECT VALIDATION
        checkSubject(dto.getSubject());

        // DATE VALIDATION
        if (dto.getExamDate() == null) {

            throw new InvalidRequestException(
                "Examination date is required."
            );
        }

        if (dto.getExamDate().isAfter(LocalDate.now())) {

            throw new InvalidRequestException(
                "Future examination dates are not allowed."
            );
        }
    }

    // CHECK MARKS RANGE
    private void checkRange(Integer value, String field) {

        if (value == null || value < 0 || value > 100) {

            throw new InvalidRequestException(
                field + " must be between 0 and 100."
            );
        }
    }

    // CHECK ALLOWED SUBJECT
    private void checkSubject(String subject) {

        if (subject == null ||
            !ALLOWED_SUBJECTS.contains(subject.trim())) {

            throw new InvalidRequestException(
                "Please select a valid subject."
            );
        }
    }

    // FIND STUDENT OR THROW ERROR
    private StudentMark findOrThrow(Integer studentId) {

        if (studentId == null || studentId <= 0) {

            throw new InvalidRequestException(
                "Student ID must be a positive number."
            );
        }

        return repository.findById(studentId)
            .orElseThrow(() -> new ResourceNotFoundException(
                "No record found with studentId " + studentId
            ));
    }

    // COPY DTO TO ENTITY
    private void copyToEntity(
            StudentMarkDTO dto,
            StudentMark entity) {

        entity.setStudentName(
            dto.getStudentName().trim().replaceAll("\\s+", " ")
        );

        entity.setSubject(dto.getSubject().trim());

        entity.setMarks(dto.getMarks());

        entity.setExamDate(dto.getExamDate());
    }

    // CONVERT ENTITY TO DTO
    private StudentMarkDTO toDto(StudentMark entity) {

        return new StudentMarkDTO(
            entity.getStudentId(),
            entity.getStudentName(),
            entity.getSubject(),
            entity.getMarks(),
            entity.getExamDate()
        );
    }

    // CONVERT ENTITY LIST TO DTO LIST
    private List<StudentMarkDTO> toDtoList(
            List<StudentMark> entities) {

        return entities.stream()
            .map(this::toDto)
            .toList();
    }
}
