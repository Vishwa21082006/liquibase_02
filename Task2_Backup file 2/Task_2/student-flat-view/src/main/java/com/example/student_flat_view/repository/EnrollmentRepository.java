package com.example.student_flat_view.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.student_flat_view.entity.Enrollment;

public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {

    List<Enrollment> findByStudentId(Long studentId);

    // Used for unassigning a specific subject (X button in master list)
    void deleteByStudentIdAndSubjectId(Long studentId, Long subjectId);

    // Used when deleting a student entirely — cleans up ALL their subject enrollments
    void deleteByStudentId(Long studentId);
}