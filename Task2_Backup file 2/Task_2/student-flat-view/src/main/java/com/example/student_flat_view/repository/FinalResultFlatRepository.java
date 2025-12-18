package com.example.student_flat_view.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.student_flat_view.entity.FinalResultFlat;

@Repository
public interface FinalResultFlatRepository extends JpaRepository<FinalResultFlat, Long> {
}