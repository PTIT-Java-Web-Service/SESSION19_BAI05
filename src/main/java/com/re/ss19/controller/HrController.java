package com.re.ss19.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/hr")
public class HrController {

    @GetMapping("/salary")
    public ResponseEntity<?> getSalary() {
        return ResponseEntity.ok(Map.of(
                "data", List.of(
                        Map.of("month", "2026-05", "amount", 15000000, "currency", "VND"),
                        Map.of("month", "2026-06", "amount", 15500000, "currency", "VND")
                )
        ));
    }

    @GetMapping("/contract")
    public ResponseEntity<?> getContract() {
        return ResponseEntity.ok(Map.of(
                "employeeId", "HR001",
                "type", "Full-time",
                "startDate", "2025-01-01",
                "endDate", "2027-12-31",
                "status", "Active"
        ));
    }

    @GetMapping("/profile")
    public ResponseEntity<?> getProfile() {
        return ResponseEntity.ok(Map.of(
                "name", "Nguyen Van A",
                "department", "Engineering",
                "position", "Senior Developer",
                "email", "nguyenvana@rikkeisoft.com"
        ));
    }
}
