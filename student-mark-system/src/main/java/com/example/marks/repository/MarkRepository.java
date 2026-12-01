package com.example.marks.repository;

import com.example.marks.entity.StudentMark;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface MarkRepository extends JpaRepository<StudentMark, Integer> {

    List<StudentMark> findByMarksGreaterThanEqual(Integer minMarks);

    List<StudentMark> findBySubjectIgnoreCase(String subject);

    // @Query is required: from the method name alone, Spring Data reads "Top"
    // (with no number) as "Top 1" and would return only one row.
    // With @Query, the Pageable decides how many rows are returned.
    @Query("SELECT m FROM StudentMark m ORDER BY m.marks DESC, m.studentId ASC")
    List<StudentMark> findTopNByOrderByMarksDesc(Pageable pageable);
}
