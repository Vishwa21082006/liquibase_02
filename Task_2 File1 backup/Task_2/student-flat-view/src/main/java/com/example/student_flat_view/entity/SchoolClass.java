package com.example.student_flat_view.entity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "class_info") 
public class SchoolClass {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "class_id") 
    private Long id;

    @Column(name = "class_name") 
    private String className;
    
    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getClassName() { return className; }
    public void setClassName(String className) { this.className = className; }
}