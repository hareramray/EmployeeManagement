package com.example.employeemanagement.kafka;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EmployeeEvent {

    public enum EventType {
        CREATED, UPDATED, DELETED
    }

    private EventType eventType;
    private Long employeeId;
    private String employeeName;
    private String employeeEmail;
    private String department;
    private Double salary;
    private LocalDateTime timestamp;
}
