package com.example.student_flat_view.entity;

import org.hibernate.annotations.Immutable;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Immutable
@Table(name = "flat_student_view")
public class FinalResultFlat {
    @Id
    @Column(name = "student_id")
    private Long studentId;

    @Column(name = "roll_no")
    private String rollNo;

    @Column(name = "student_name") // Maps to "s.name AS student_name" in XML
    private String studentName;

    @Column(name = "class_name")
    private String className;

    @Column(name = "subject_name")
    private String subjectName;

    // Getters
    public Long getStudentId() { return studentId; }
    public String getRollNo() { return rollNo; }
    public String getStudentName() { return studentName; }
    public String getClassName() { return className; }
    public String getSubjectName() { return subjectName; }
}