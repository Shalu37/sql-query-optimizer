package com.optimizer.controller;

import com.optimizer.service.MetadataService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class HealthController {

    private final MetadataService metadataService;

    public HealthController(MetadataService metadataService) {
        this.metadataService = metadataService;
    }

    @GetMapping("/api/v1/health")
    public Map<String, Object> health() {
        return Map.of(
                "status", "UP",
                "databaseReachable", metadataService.isDatabaseReachable()
        );
    }
}
