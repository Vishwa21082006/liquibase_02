package com.example.student_flat_view.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.student_flat_view.entity.BookAllotment;
import com.example.student_flat_view.entity.BookInfo;
import com.example.student_flat_view.entity.Enrollment;
import com.example.student_flat_view.entity.SchoolClass;
import com.example.student_flat_view.entity.StudentInfo;
import com.example.student_flat_view.entity.SubjectInfo;
import com.example.student_flat_view.repository.BookAllotmentRepository;
import com.example.student_flat_view.repository.BookInfoRepository;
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
    @Autowired private EnrollmentRepository enrollmentRepo;
    @Autowired private BookInfoRepository bookRepo;
    @Autowired private BookAllotmentRepository allotmentRepo;

    // --- CLASS MANAGEMENT ---
    @PostMapping("/class/add")
    public ResponseEntity<?> addClass(@RequestBody SchoolClass c) {
        List<SchoolClass> all = classRepo.findAll();
        for (SchoolClass existing : all) {
            if (existing.getClassName().equalsIgnoreCase(c.getClassName())) {
                return ResponseEntity.badRequest().body("Error: Class '" + c.getClassName() + "' already exists!");
            }
        }
        return ResponseEntity.ok(classRepo.save(c));
    }

    // DELETE CLASS: Only allowed if NO students are assigned to it
    @DeleteMapping("/class/delete/{id}")
    public ResponseEntity<?> deleteClass(@PathVariable Long id) {
        if (!classRepo.existsById(id)) {
            return ResponseEntity.badRequest().body("Class not found.");
        }

        // Check if any student is assigned to this class
        List<StudentInfo> students = studentRepo.findAll();
        for (StudentInfo s : students) {
            if (s.getClassId() != null && s.getClassId().equals(id)) {
                return ResponseEntity.status(409).body("Cannot delete: This Class is currently assigned to students.");
            }
        }

        classRepo.deleteById(id);
        return ResponseEntity.ok("Class deleted successfully.");
    }

    // --- SUBJECT MANAGEMENT ---
    @PostMapping("/subject/add")
    public ResponseEntity<?> addSubject(@RequestBody SubjectInfo s) {
        List<SubjectInfo> all = subjectRepo.findAll();
        for (SubjectInfo existing : all) {
            if (existing.getSubjectName().equalsIgnoreCase(s.getSubjectName())) {
                return ResponseEntity.badRequest().body("Error: Subject '" + s.getSubjectName() + "' already exists!");
            }
        }
        return ResponseEntity.ok(subjectRepo.save(s));
    }

    // DELETE SUBJECT: Only allowed if NO students have this subject
    @DeleteMapping("/subject/delete/{id}")
    public ResponseEntity<?> deleteSubject(@PathVariable Long id) {
        if (!subjectRepo.existsById(id)) {
            return ResponseEntity.badRequest().body("Subject not found.");
        }

        // Check multiple-subject enrollment table
        List<Enrollment> enrollments = enrollmentRepo.findAll();
        for (Enrollment e : enrollments) {
            if (e.getSubjectId() != null && e.getSubjectId().equals(id)) {
                return ResponseEntity.status(409).body("Cannot delete: This Subject is currently assigned to students.");
            }
        }

        // Check legacy single-subject column
        List<StudentInfo> students = studentRepo.findAll();
        for (StudentInfo s : students) {
            if (s.getSubjectId() != null && s.getSubjectId().equals(id)) {
                return ResponseEntity.status(409).body("Cannot delete: This Subject is currently assigned to students.");
            }
        }

        subjectRepo.deleteById(id);
        return ResponseEntity.ok("Subject deleted successfully.");
    }

    // --- STUDENT MANAGEMENT ---
    @PostMapping("/student/add")
    public ResponseEntity<?> addStudent(@RequestBody StudentInfo s) {
        // Prevent duplicate roll numbers
        List<StudentInfo> all = studentRepo.findAll();
        for (StudentInfo existing : all) {
            if (existing.getRollNo().equalsIgnoreCase(s.getRollNo())) {
                return ResponseEntity.badRequest().body("Error: Roll Number '" + s.getRollNo() + "' already exists!");
            }
        }
        return ResponseEntity.ok(studentRepo.save(s));
    }

    @DeleteMapping("/student/delete/{id}")
    @Transactional
    public ResponseEntity<?> deleteStudent(@PathVariable Long id) {
        if (!studentRepo.existsById(id)) {
            return ResponseEntity.badRequest().body("Student not found.");
        }

        // Clean up related data
        enrollmentRepo.deleteByStudentId(id);
        allotmentRepo.deleteByStudentId(id);

        studentRepo.deleteById(id);
        return ResponseEntity.ok("Student deleted.");
    }

    // --- BOOK MANAGEMENT ---
    @PostMapping("/book/add")
    public ResponseEntity<?> addBook(@RequestBody BookInfo b) {
        List<BookInfo> all = bookRepo.findAll();
        for (BookInfo existing : all) {
            if (existing.getBookName().equalsIgnoreCase(b.getBookName())) {
                return ResponseEntity.badRequest().body("Error: Book '" + b.getBookName() + "' already exists!");
            }
        }
        return ResponseEntity.ok(bookRepo.save(b));
    }

    @DeleteMapping("/book/delete/{id}")
    public ResponseEntity<?> deleteBook(@PathVariable Long id) {
        if (!bookRepo.existsById(id)) {
            return ResponseEntity.badRequest().body("Book not found.");
        }

        // Prevent deletion if book is currently allotted
        List<BookAllotment> allotments = allotmentRepo.findAll();
        for (BookAllotment a : allotments) {
            if (a.getBookId() != null && a.getBookId().equals(id)) {
                return ResponseEntity.status(409).body("Cannot delete: This Book is currently assigned to a student.");
            }
        }

        bookRepo.deleteById(id);
        return ResponseEntity.ok("Book deleted successfully.");
    }

    // --- GET ALL ENDPOINTS ---
    @GetMapping("/class/all")
    public List<SchoolClass> getClasses() { return classRepo.findAll(); }

    @GetMapping("/subject/all")
    public List<SubjectInfo> getSubjects() { return subjectRepo.findAll(); }

    @GetMapping("/student/all")
    public List<StudentInfo> getStudents() { return studentRepo.findAll(); }

    @GetMapping("/book/all")
    public List<BookInfo> getAllBooks() { return bookRepo.findAll(); }

    // --- SUBJECT ASSIGNMENT ---
    @PostMapping("/enrollment/add")
    public ResponseEntity<?> assignSubject(@RequestParam Long studentId, @RequestParam Long subjectId) {
        try {
            enrollmentRepo.save(new Enrollment(studentId, subjectId));
            return ResponseEntity.ok("Assigned");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error assigning subject.");
        }
    }

    @PostMapping("/enrollment/remove")
    @Transactional
    public ResponseEntity<?> unassignSubject(@RequestParam Long studentId, @RequestParam Long subjectId) {
        enrollmentRepo.deleteByStudentIdAndSubjectId(studentId, subjectId);
        return ResponseEntity.ok("Unassigned");
    }

    // --- LIBRARY ASSIGNMENT ---
    @PostMapping("/library/assign")
    public ResponseEntity<?> assignBook(@RequestParam Long studentId, @RequestParam Long bookId) {
        try {
            allotmentRepo.save(new BookAllotment(studentId, bookId));
            return ResponseEntity.ok("Book Assigned");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error assigning book.");
        }
    }

    @PostMapping("/library/unassign")
    @Transactional
    public ResponseEntity<?> unassignBook(@RequestParam Long allotmentId) {
        if (!allotmentRepo.existsById(allotmentId)) {
            return ResponseEntity.badRequest().body("Allotment not found.");
        }
        allotmentRepo.deleteById(allotmentId);
        return ResponseEntity.ok("Book Returned");
    }

    // --- MASTER LIST VIEW (with Mobile Number) ---
    @GetMapping("/custom/master-list")
    public List<Map<String, Object>> getMasterList() {
        List<StudentInfo> students = studentRepo.findAll();
        List<Map<String, Object>> result = new ArrayList<>();

        for (StudentInfo s : students) {
            Map<String, Object> row = new HashMap<>();
            row.put("studentId", s.getId());
            row.put("rollNo", s.getRollNo());
            row.put("studentName", s.getStudentName());

            // Mobile number added here
            row.put("mobileNo", s.getMobileNo());

            String className = classRepo.findById(s.getClassId())
                    .map(SchoolClass::getClassName)
                    .orElse("No Class");
            row.put("className", className);

            // Subjects (multiple)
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
            row.put("subjects", subjectList);

            // Books allotted
            List<BookAllotment> allotments = allotmentRepo.findByStudentId(s.getId());
            List<Map<String, Object>> bookList = new ArrayList<>();
            for (BookAllotment a : allotments) {
                bookRepo.findById(a.getBookId()).ifPresent(book -> {
                    Map<String, Object> bookMap = new HashMap<>();
                    bookMap.put("allotmentId", a.getId());
                    bookMap.put("name", book.getBookName());
                    bookList.add(bookMap);
                });
            }
            row.put("books", bookList);

            result.add(row);
        }
        return result;
    }
}