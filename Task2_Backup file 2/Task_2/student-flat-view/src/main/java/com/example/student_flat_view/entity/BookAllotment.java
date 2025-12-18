package com.example.student_flat_view.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "book_allotment")
public class BookAllotment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "student_id")
    private Long studentId;

    @Column(name = "book_id")
    private Long bookId;

    // Default constructor (required by JPA/Hibernate)
    public BookAllotment() {}

    // --- MISSING CONSTRUCTOR ADDED (fixes the error in MasterController) ---
    public BookAllotment(Long studentId, Long bookId) {
        this.studentId = studentId;
        this.bookId = bookId;
    }

    // Getters
    public Long getId() {
        return id;
    }

    public Long getStudentId() {
        return studentId;
    }

    public Long getBookId() {
        return bookId;
    }

    // Optional but recommended setters
    public void setStudentId(Long studentId) {
        this.studentId = studentId;
    }

    public void setBookId(Long bookId) {
        this.bookId = bookId;
    }
}