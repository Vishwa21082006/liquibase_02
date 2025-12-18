package com.example.student_flat_view.repository;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.student_flat_view.entity.Enrollment;

public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {
    List<Enrollment> findByStudentId(Long studentId);
    void deleteByStudentIdAndSubjectId(Long studentId, Long subjectId);
}