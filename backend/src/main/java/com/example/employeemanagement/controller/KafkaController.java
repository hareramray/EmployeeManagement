package com.example.employeemanagement.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/kafka")
@RequiredArgsConstructor
@Tag(name = "Kafka", description = "Kafka integration status")
public class KafkaController {

    private final KafkaTemplate<String, String> kafkaTemplate;

    @Value("${spring.kafka.bootstrap-servers}")
    private String bootstrapServers;

    @GetMapping("/status")
    @Operation(summary = "Check Kafka connection status")
    public ResponseEntity<Map<String, Object>> getKafkaStatus() {
        boolean connected;
        try {
            kafkaTemplate.getProducerFactory().createProducer().metrics();
            connected = true;
        } catch (Exception e) {
            connected = false;
        }

        Map<String, Object> status = Map.of(
                "kafka_enabled", true,
                "bootstrap_servers", bootstrapServers,
                "connected", connected,
                "topic", "employee-events"
        );

        return ResponseEntity.ok(status);
    }
}
