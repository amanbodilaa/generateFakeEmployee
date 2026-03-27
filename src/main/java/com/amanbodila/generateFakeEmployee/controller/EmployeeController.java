package com.amanbodila.generateFakeEmployee.controller;

import com.amanbodila.generateFakeEmployee.dto.Employee;
import com.github.javafaker.Faker;
import jakarta.annotation.PostConstruct;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/employee")
public class EmployeeController {

    private List<Employee> list = new ArrayList<>();
    Faker f = new Faker(new Locale("en", "IN"));
    @PostConstruct
    public void init() {
        for (int i = 0; i < 100; i++) {
            list.add(
                    Employee.builder()
                            .id(f.bothify("???-####").toUpperCase())
                            .designation(f.job().position())
                            .name(f.name().fullName())
                            .address(f.address().fullAddress())
                            .phone(f.phoneNumber().phoneNumber())
                            .email(f.internet().emailAddress())
                            .build()
            );
        }
    }

    // ✅ GET
    @GetMapping("/get/all")
    public ResponseEntity<List<Employee>> getAllEmployees() {
        return ResponseEntity.ok(list);
    }

    // ✅ DELETE (FIXED)
    @DeleteMapping("/delete/{id}")
    public ResponseEntity<Map<String, String>> deleteEmployee(@PathVariable String id) {

        boolean removed = list.removeIf(emp -> emp.getId().equals(id));

        if (removed) {
            return ResponseEntity.ok(
                    Map.of("message", "Employee deleted successfully")
            );
        } else {
            return ResponseEntity.status(404).body(
                    Map.of("message", "Employee not found")
            );
        }
    }

    // ✅ UPDATE
    @PutMapping("/update/{id}")
    public ResponseEntity<Employee> updateEmployee(
            @PathVariable String id,
            @RequestBody Employee employeeToUpdate) {

        for (int i = 0; i < list.size(); i++) {
            Employee existing = list.get(i);

            if (existing.getId().equals(id)) {
                employeeToUpdate.setId(id);
                list.set(i, employeeToUpdate);

                return ResponseEntity.ok(employeeToUpdate);
            }
        }

        return ResponseEntity.status(404).build();
    }

    @PostMapping("/add")
    public ResponseEntity<Map<String, String>> addEmployee(@RequestBody Employee employeeToUpdate) {
        employeeToUpdate.setId(f.bothify("???-####").toUpperCase());
        list.add(employeeToUpdate);
        return ResponseEntity.ok(
                Map.of("message", "Employee Added successfully")
        );
    }
}