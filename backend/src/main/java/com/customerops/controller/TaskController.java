package com.customerops.controller;

import com.customerops.dto.TaskDtos.OpsSummary;
import com.customerops.dto.TaskDtos.TaskRequest;
import com.customerops.dto.TaskDtos.TaskResponse;
import com.customerops.model.TaskStatus;
import com.customerops.service.TaskService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class TaskController {

    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    @GetMapping("/tasks")
    public List<TaskResponse> list(
            @RequestParam(required = false) Long customerId,
            @RequestParam(required = false) TaskStatus status
    ) {
        return taskService.list(customerId, status);
    }

    @PostMapping("/tasks")
    public TaskResponse create(@Valid @RequestBody TaskRequest request, Authentication auth) {
        return taskService.create(request, auth.getName());
    }

    @PutMapping("/tasks/{id}")
    public TaskResponse update(
            @PathVariable Long id,
            @Valid @RequestBody TaskRequest request,
            Authentication auth
    ) {
        return taskService.update(id, request, auth.getName());
    }

    @DeleteMapping("/tasks/{id}")
    public void delete(@PathVariable Long id, Authentication auth) {
        taskService.delete(id, auth.getName());
    }

    @GetMapping("/ops/summary")
    public OpsSummary summary() {
        return taskService.summary();
    }
}
