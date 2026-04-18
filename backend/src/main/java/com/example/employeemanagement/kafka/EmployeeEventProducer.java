package com.example.employeemanagement.kafka;

import com.example.employeemanagement.entity.Employee;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@Slf4j
public class EmployeeEventProducer {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    public EmployeeEventProducer(KafkaTemplate<String, String> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule());
    }

    public void sendCreatedEvent(Employee employee) {
        sendEvent(EmployeeEvent.EventType.CREATED, employee);
    }

    public void sendUpdatedEvent(Employee employee) {
        sendEvent(EmployeeEvent.EventType.UPDATED, employee);
    }

    public void sendDeletedEvent(Employee employee) {
        sendEvent(EmployeeEvent.EventType.DELETED, employee);
    }

    private void sendEvent(EmployeeEvent.EventType eventType, Employee employee) {
        EmployeeEvent event = EmployeeEvent.builder()
                .eventType(eventType)
                .employeeId(employee.getId())
                .employeeName(employee.getName())
                .employeeEmail(employee.getEmail())
                .department(employee.getDepartment())
                .salary(employee.getSalary())
                .timestamp(LocalDateTime.now())
                .build();

        try {
            String payload = objectMapper.writeValueAsString(event);
            kafkaTemplate.send(KafkaConfig.EMPLOYEE_EVENTS_TOPIC, employee.getId().toString(), payload)
                    .whenComplete((result, ex) -> {
                        if (ex == null) {
                            log.info("📤 Kafka Event Sent: {} — Employee: {} (ID: {})",
                                    eventType, employee.getName(), employee.getId());
                        } else {
                            log.error("❌ Failed to send Kafka event: {}", ex.getMessage());
                        }
                    });
        } catch (JsonProcessingException e) {
            log.error("❌ Failed to serialize employee event: {}", e.getMessage());
        }
    }
}
