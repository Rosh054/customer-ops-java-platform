package com.customerops.dto;

import com.customerops.model.TaskStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.Instant;

public final class TaskDtos {
    private TaskDtos() {}

    public record TaskRequest(
            @NotNull Long customerId,
            @NotBlank @Size(max = 200) String title,
            @Size(max = 2000) String description,
            TaskStatus status
    ) {}

    public record TaskResponse(
            Long id,
            Long customerId,
            String customerName,
            String title,
            String description,
            TaskStatus status,
            String createdBy,
            Instant createdAt,
            Instant updatedAt
    ) {}

    public record OpsSummary(long customers, long openTasks, long inProgressTasks, long doneTasks) {}
}
