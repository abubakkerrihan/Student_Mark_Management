package com.example.marks.service;

import com.example.marks.dto.StudentMarkDTO;
import com.example.marks.entity.StudentMark;
import com.example.marks.exception.InvalidRequestException;
import com.example.marks.exception.ResourceNotFoundException;
import com.example.marks.repository.MarkRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class MarkServiceImpl implements MarkService {

    private final MarkRepository repository;

    public MarkServiceImpl(MarkRepository repository) {
        this.repository = repository;
    }

    @Override
    public StudentMarkDTO addMark(StudentMarkDTO dto) {
        validate(dto);
        StudentMark entity = new StudentMark();   // new row: any ID sent by the client is ignored
        copyToEntity(dto, entity);
        return toDto(repository.save(entity));
    }

    @Override
    @Transactional(readOnly = true)
    public List<StudentMarkDTO> getAllMarks() {
        return toDtoList(repository.findAll());
    }

    @Override
    @Transactional(readOnly = true)
    public StudentMarkDTO getMarkById(Integer studentId) {
        return toDto(findOrThrow(studentId));
    }

    @Override
    public StudentMarkDTO updateMark(Integer studentId, StudentMarkDTO dto) {
        validate(dto);
        StudentMark entity = findOrThrow(studentId);
        copyToEntity(dto, entity);
        return toDto(repository.save(entity));
    }

    @Override
    public void deleteMark(Integer studentId) {
        repository.delete(findOrThrow(studentId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<StudentMarkDTO> getByThreshold(Integer minMarks) {
        checkRange(minMarks, "minMarks");
        return toDtoList(repository.findByMarksGreaterThanEqual(minMarks));
    }

    @Override
    @Transactional(readOnly = true)
    public List<StudentMarkDTO> getBySubject(String subject) {
        checkSubject(subject);
        return toDtoList(repository.findBySubjectIgnoreCase(subject.trim()));
    }

    @Override
    @Transactional(readOnly = true)
    public List<StudentMarkDTO> getTopScorers(Integer limit) {
        if (limit == null || limit < 1) {
            throw new InvalidRequestException("limit must be 1 or more");
        }
        // Page 0 with size = limit gives the first N rows of the ranking
        return toDtoList(repository.findTopNByOrderByMarksDesc(PageRequest.of(0, limit)));
    }

    // ---------- helper methods ----------

    private void validate(StudentMarkDTO dto) {
        checkRange(dto.getMarks(), "marks");
        checkSubject(dto.getSubject());
    }

    private void checkRange(Integer value, String field) {
        if (value == null || value < 0 || value > 100) {
            throw new InvalidRequestException(field + " must be between 0 and 100");
        }
    }

    private void checkSubject(String subject) {
        if (subject == null || subject.isBlank()) {
            throw new InvalidRequestException("subject must not be blank");
        }
    }

    private StudentMark findOrThrow(Integer studentId) {
        return repository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No record found with studentId " + studentId));
    }

    private void copyToEntity(StudentMarkDTO dto, StudentMark entity) {
        entity.setStudentName(dto.getStudentName().trim());
        entity.setSubject(dto.getSubject().trim());
        entity.setMarks(dto.getMarks());
        entity.setExamDate(dto.getExamDate());
    }

    private StudentMarkDTO toDto(StudentMark e) {
        return new StudentMarkDTO(e.getStudentId(), e.getStudentName(), e.getSubject(),
                e.getMarks(), e.getExamDate());
    }

    private List<StudentMarkDTO> toDtoList(List<StudentMark> entities) {
        return entities.stream().map(this::toDto).toList();
    }
}
