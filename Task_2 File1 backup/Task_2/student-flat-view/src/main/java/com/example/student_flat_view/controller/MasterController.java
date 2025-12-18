package com.example.student_flat_view.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity; // IMPORTANT IMPORT
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.student_flat_view.entity.Enrollment;
import com.example.student_flat_view.entity.SchoolClass;
import com.example.student_flat_view.entity.StudentInfo;
import com.example.student_flat_view.entity.SubjectInfo;
import com.example.student_flat_view.repository.EnrollmentRepository;
import com.example.student_flat_view.repository.SchoolClassRepository;
import com.example.student_flat_view.repository.StudentInfoRepository;
import com.example.student_flat_view.repository.SubjectInfoRepository;

@RestController
@RequestMapping("/api")
public class MasterController {

    @Autowired private StudentInfoRepository studentRepo;
    @Autowired private SchoolClassRepository classRepo;
    @Autowired private SubjectInfoRepository subjectRepo;
    @Autowired private EnrollmentRepository enrollmentRepo; // NEW

    // --- BASIC ADDS ---
    @PostMapping("/class/add")
    public ResponseEntity<?> addClass(@RequestBody SchoolClass c) {
        return ResponseEntity.ok(classRepo.save(c));
    }

    @PostMapping("/subject/add")
    public ResponseEntity<?> addSubject(@RequestBody SubjectInfo s) {
        return ResponseEntity.ok(subjectRepo.save(s));
    }

    @PostMapping("/student/add")
    public StudentInfo addStudent(@RequestBody StudentInfo s) { return studentRepo.save(s); }

    // --- GET ALLS ---
    @GetMapping("/class/all") public List<SchoolClass> getClasses() { return classRepo.findAll(); }
    @GetMapping("/subject/all") public List<SubjectInfo> getSubjects() { return subjectRepo.findAll(); }
    @GetMapping("/student/all") public List<StudentInfo> getStudents() { return studentRepo.findAll(); }

    // --- ASSIGN SUBJECT (Now supports Multiple) ---
    @PostMapping("/enrollment/add") 
    public ResponseEntity<?> assignSubject(@RequestParam Long studentId, @RequestParam Long subjectId) {
        try {
            enrollmentRepo.save(new Enrollment(studentId, subjectId));
            return ResponseEntity.ok("Assigned");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error: Subject likely already assigned.");
        }
    }

    // --- UNASSIGN (Remove specific subject with X button) ---
    @PostMapping("/enrollment/remove")
    @Transactional
    public void unassignSubject(@RequestParam Long studentId, @RequestParam Long subjectId) {
        enrollmentRepo.deleteByStudentIdAndSubjectId(studentId, subjectId);
    }

    // --- CUSTOM MASTER LIST (The Logic for "Comma separated with X") ---
    @GetMapping("/custom/master-list")
    public List<Map<String, Object>> getMasterList() {
        List<StudentInfo> students = studentRepo.findAll();
        List<Map<String, Object>> result = new ArrayList<>();

        for (StudentInfo s : students) {
            Map<String, Object> row = new HashMap<>();
            row.put("studentId", s.getId());
            row.put("rollNo", s.getRollNo());
            row.put("studentName", s.getStudentName());
            
            // Get Class Name
            String className = classRepo.findById(s.getClassId()).map(SchoolClass::getClassName).orElse("No Class");
            row.put("className", className);

            // Get ALL Subjects for this student
            List<Enrollment> enrollments = enrollmentRepo.findByStudentId(s.getId());
            List<Map<String, Object>> subjectList = new ArrayList<>();
            
            for (Enrollment e : enrollments) {
                subjectRepo.findById(e.getSubjectId()).ifPresent(sub -> {
                    Map<String, Object> subMap = new HashMap<>();
                    subMap.put("id", sub.getId());
                    subMap.put("name", sub.getSubjectName());
                    subjectList.add(subMap);
                });
            }
            row.put("subjects", subjectList); // List of {id, name}
            result.add(row);
        }
        return result;
    }
}