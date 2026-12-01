package com.example.marks.service;

import com.example.marks.dto.StudentMarkDTO;
import java.util.List;

/** Business logic layer contract. */
public interface MarkService {
    StudentMarkDTO addMark(StudentMarkDTO dto);
    List<StudentMarkDTO> getAllMarks();
    StudentMarkDTO getMarkById(Integer studentId);
    StudentMarkDTO updateMark(Integer studentId, StudentMarkDTO dto);
    void deleteMark(Integer studentId);
    List<StudentMarkDTO> getByThreshold(Integer minMarks);
    List<StudentMarkDTO> getBySubject(String subject);
    List<StudentMarkDTO> getTopScorers(Integer limit);
}
