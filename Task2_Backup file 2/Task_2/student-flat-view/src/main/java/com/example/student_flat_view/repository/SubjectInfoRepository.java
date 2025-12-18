package com.example.student_flat_view.repository;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.student_flat_view.entity.SubjectInfo;

@Repository
public interface SubjectInfoRepository extends JpaRepository<SubjectInfo, Long> {
    // Check if subject exists by name
    boolean existsBySubjectName(String subjectName);
}