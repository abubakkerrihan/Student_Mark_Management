
package com.example.marks.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDate;

public class StudentMarkDTO {

    private Integer studentId;

    @NotBlank(message = "Student name is required")
    @Size(max = 100, message = "Student name cannot exceed 100 characters")
    @Pattern(
        regexp = "^[\\p{L}\\p{M}]+(?:[ .'-][\\p{L}\\p{M}]+)*$",
        message = "Enter a valid student name without numbers or special symbols"
    )
    private String studentName;

    @NotBlank(message = "Subject is required")
    @Pattern(
        regexp = "^(Mathematics|Physics|Chemistry|Computer Science|English|Biology)$",
        message = "Please select a valid subject"
    )
    private String subject;

    @NotNull(message = "Marks are required")
    @Min(value = 0, message = "Marks cannot be less than 0")
    @Max(value = 100, message = "Marks cannot be more than 100")
    private Integer marks;

    @NotNull(message = "Exam date is required")
    @PastOrPresent(message = "Future examination dates are not allowed")
    private LocalDate examDate;

    public StudentMarkDTO() {
    }

    public StudentMarkDTO(
            Integer studentId,
            String studentName,
            String subject,
            Integer marks,
            LocalDate examDate) {

        this.studentId = studentId;
        this.studentName = studentName;
        this.subject = subject;
        this.marks = marks;
        this.examDate = examDate;
    }

    public Integer getStudentId() {
        return studentId;
    }

    public void setStudentId(Integer studentId) {
        this.studentId = studentId;
    }

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public Integer getMarks() {
        return marks;
    }

    public void setMarks(Integer marks) {
        this.marks = marks;
    }

    public LocalDate getExamDate() {
        return examDate;
    }

    public void setExamDate(LocalDate examDate) {
        this.examDate = examDate;
    }
}
