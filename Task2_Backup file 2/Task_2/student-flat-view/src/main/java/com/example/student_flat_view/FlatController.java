package com.example.student_flat_view;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class FlatController {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @GetMapping("/api/flat-data")
    public List<Map<String, Object>> getFlatData() {
        // Fetching directly from our 4th "Table" (The View)
        return jdbcTemplate.queryForList("SELECT * FROM flat_student_view");
    }
}