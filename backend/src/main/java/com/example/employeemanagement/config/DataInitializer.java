package com.example.employeemanagement.config;

import com.example.employeemanagement.entity.Employee;
import com.example.employeemanagement.entity.User;
import com.example.employeemanagement.repository.EmployeeRepository;
import com.example.employeemanagement.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final EmployeeRepository employeeRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        // Seed default admin user
        if (!userRepository.existsByUsername("admin")) {
            userRepository.save(User.builder()
                    .username("admin")
                    .password(passwordEncoder.encode("admin123"))
                    .role("ROLE_ADMIN")
                    .build());
        }

        // Seed sample employees
        if (employeeRepository.count() == 0) {
            employeeRepository.save(Employee.builder()
                    .name("John Doe")
                    .email("john.doe@company.com")
                    .department("Engineering")
                    .salary(85000.0)
                    .build());

            employeeRepository.save(Employee.builder()
                    .name("Jane Smith")
                    .email("jane.smith@company.com")
                    .department("Marketing")
                    .salary(72000.0)
                    .build());

            employeeRepository.save(Employee.builder()
                    .name("Bob Wilson")
                    .email("bob.wilson@company.com")
                    .department("Finance")
                    .salary(91000.0)
                    .build());
        }
    }
}
