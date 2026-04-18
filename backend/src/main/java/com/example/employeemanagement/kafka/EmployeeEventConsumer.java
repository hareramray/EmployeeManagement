package com.example.employeemanagement.kafka;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class EmployeeEventConsumer {

    private final ObjectMapper objectMapper;

    public EmployeeEventConsumer() {
        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule());
    }

    @KafkaListener(
            topics = KafkaConfig.EMPLOYEE_EVENTS_TOPIC,
            groupId = "${spring.kafka.consumer.group-id}"
    )
    public void consume(String message) {
        try {
            EmployeeEvent event = objectMapper.readValue(message, EmployeeEvent.class);

            log.info("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
            log.info("📥 Kafka Event Received");
            log.info("   Event Type  : {}", event.getEventType());
            log.info("   Employee ID : {}", event.getEmployeeId());
            log.info("   Name        : {}", event.getEmployeeName());
            log.info("   Email       : {}", event.getEmployeeEmail());
            log.info("   Department  : {}", event.getDepartment());
            log.info("   Salary      : ${}", event.getSalary());
            log.info("   Timestamp   : {}", event.getTimestamp());
            log.info("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");

            // ─── Use Cases ──────────────────────────────────────
            // In a real-world application, this consumer could:
            //
            // 1. AUDIT TRAIL     — Persist the event to an audit log table
            // 2. NOTIFICATIONS   — Send email/Slack alerts on employee changes
            // 3. ANALYTICS       — Stream events to a data warehouse
            // 4. SEARCH INDEX    — Update Elasticsearch for full-text search
            // 5. CACHE INVALIDATION — Evict Redis cache entries
            // 6. CROSS-SERVICE   — Notify Payroll, HR, or Onboarding services
            // ────────────────────────────────────────────────────

        } catch (JsonProcessingException e) {
            log.error("❌ Failed to deserialize Kafka message: {}", e.getMessage());
        }
    }
}
