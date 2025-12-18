package com.example.student_flat_view.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.student_flat_view.entity.BookAllotment;

public interface BookAllotmentRepository extends JpaRepository<BookAllotment, Long> {

    // Used by Master List to fetch all books assigned to a student
    List<BookAllotment> findByStudentId(Long studentId);

    // Used when deleting a student — cleans up ALL their book allotments in one go
    void deleteByStudentId(Long studentId);
}