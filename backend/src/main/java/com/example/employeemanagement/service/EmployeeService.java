package com.example.employeemanagement.service;

import com.example.employeemanagement.entity.Employee;
import com.example.employeemanagement.kafka.EmployeeEventProducer;
import com.example.employeemanagement.repository.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final EmployeeEventProducer employeeEventProducer;

    @Cacheable(value = "employees", key = "'all'")
    public List<Employee> findAll() {
        log.info("🔍 Cache MISS — loading all employees from database");
        return employeeRepository.findAll();
    }

    @Cacheable(value = "employee", key = "#id")
    public Employee findById(Long id) {
        log.info("🔍 Cache MISS — loading employee {} from database", id);
        return employeeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Employee not found with id: " + id));
    }

    @Caching(
            put = @CachePut(value = "employee", key = "#result.id"),
            evict = @CacheEvict(value = "employees", allEntries = true)
    )
    public Employee create(Employee employee) {
        Employee saved = employeeRepository.save(employee);
        log.info("✅ Created employee {} — cache updated", saved.getId());
        publishEvent(() -> employeeEventProducer.sendCreatedEvent(saved));
        return saved;
    }

    @Caching(
            put = @CachePut(value = "employee", key = "#id"),
            evict = @CacheEvict(value = "employees", allEntries = true)
    )
    public Employee update(Long id, Employee employeeDetails) {
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Employee not found with id: " + id));
        employee.setName(employeeDetails.getName());
        employee.setEmail(employeeDetails.getEmail());
        employee.setDepartment(employeeDetails.getDepartment());
        employee.setSalary(employeeDetails.getSalary());
        Employee updated = employeeRepository.save(employee);
        log.info("✅ Updated employee {} — cache refreshed", id);
        publishEvent(() -> employeeEventProducer.sendUpdatedEvent(updated));
        return updated;
    }

    @Caching(evict = {
            @CacheEvict(value = "employee", key = "#id"),
            @CacheEvict(value = "employees", allEntries = true)
    })
    public void delete(Long id) {
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Employee not found with id: " + id));
        employeeRepository.delete(employee);
        log.info("🗑️ Deleted employee {} — cache evicted", id);
        publishEvent(() -> employeeEventProducer.sendDeletedEvent(employee));
    }

    /**
     * Safely publishes a Kafka event, catching exceptions so that
     * CRUD operations succeed even if Kafka is unavailable.
     */
    private void publishEvent(Runnable eventAction) {
        try {
            eventAction.run();
        } catch (Exception e) {
            log.warn("⚠️ Kafka unavailable — event not published: {}", e.getMessage());
        }
    }
}
