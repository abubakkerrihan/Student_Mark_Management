package com.example.marks.controller;

import com.example.marks.dto.StudentMarkDTO;
import com.example.marks.service.MarkService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Presentation layer: REST endpoints. */
@RestController
@RequestMapping("/api/v1/marks")
public class MarkController {

    private final MarkService service;

    public MarkController(MarkService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<StudentMarkDTO> add(@Valid @RequestBody StudentMarkDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.addMark(dto));
    }

    @GetMapping
    public List<StudentMarkDTO> getAll() {
        return service.getAllMarks();
    }

    @GetMapping("/{studentId}")
    public StudentMarkDTO getById(@PathVariable Integer studentId) {
        return service.getMarkById(studentId);
    }

    @PutMapping("/{studentId}")
    public StudentMarkDTO update(@PathVariable Integer studentId,
                                 @Valid @RequestBody StudentMarkDTO dto) {
        return service.updateMark(studentId, dto);
    }

    @DeleteMapping("/{studentId}")
    public ResponseEntity<Void> delete(@PathVariable Integer studentId) {
        service.deleteMark(studentId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/reports/threshold")
    public List<StudentMarkDTO> threshold(@RequestParam Integer minMarks) {
        return service.getByThreshold(minMarks);
    }

    @GetMapping("/reports/subject")
    public List<StudentMarkDTO> bySubject(@RequestParam String subject) {
        return service.getBySubject(subject);
    }

    @GetMapping("/reports/top")
    public List<StudentMarkDTO> top(@RequestParam Integer limit) {
        return service.getTopScorers(limit);
    }
}
