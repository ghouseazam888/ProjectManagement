package com.projectmanagement.taskservice.controller;

import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class TaskHealthController {

    @GetMapping("/api/tasks/health")
    public Map<String, String> health() {
        return Map.of("message", "Task Service is running");
    }
}