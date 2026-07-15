package com.customerops.service;

import com.customerops.dto.TaskDtos.OpsSummary;
import com.customerops.dto.TaskDtos.TaskRequest;
import com.customerops.dto.TaskDtos.TaskResponse;
import com.customerops.exception.ApiException;
import com.customerops.model.Customer;
import com.customerops.model.TaskItem;
import com.customerops.model.TaskStatus;
import com.customerops.repository.CustomerRepository;
import com.customerops.repository.TaskItemRepository;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TaskService {

    private final TaskItemRepository tasks;
    private final CustomerRepository customers;
    private final AuditService auditService;

    public TaskService(TaskItemRepository tasks, CustomerRepository customers, AuditService auditService) {
        this.tasks = tasks;
        this.customers = customers;
        this.auditService = auditService;
    }

    @Transactional(readOnly = true)
    public List<TaskResponse> list(Long customerId, TaskStatus status) {
        List<TaskItem> items;
        if (customerId != null) {
            items = tasks.findByCustomerIdOrderByCreatedAtDesc(customerId);
        } else if (status != null) {
            items = tasks.findByStatusOrderByCreatedAtDesc(status);
        } else {
            items = tasks.findAll();
        }
        return items.stream().map(this::toResponse).toList();
    }

    @Transactional
    public TaskResponse create(TaskRequest request, String actor) {
        Customer customer = customers.findById(request.customerId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Customer not found"));
        TaskItem task = new TaskItem();
        task.setCustomer(customer);
        task.setTitle(request.title());
        task.setDescription(request.description());
        task.setStatus(request.status() == null ? TaskStatus.OPEN : request.status());
        task.setCreatedBy(actor);
        tasks.save(task);
        auditService.record(actor, "CREATE", "Task", task.getId(), task.getTitle());
        return toResponse(task);
    }

    @Transactional
    public TaskResponse update(Long id, TaskRequest request, String actor) {
        TaskItem task = tasks.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Task not found"));
        if (!task.getCustomer().getId().equals(request.customerId())) {
            Customer customer = customers.findById(request.customerId())
                    .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Customer not found"));
            task.setCustomer(customer);
        }
        task.setTitle(request.title());
        task.setDescription(request.description());
        if (request.status() != null) {
            task.setStatus(request.status());
        }
        auditService.record(actor, "UPDATE", "Task", task.getId(), task.getStatus().name());
        return toResponse(task);
    }

    @Transactional
    public void delete(Long id, String actor) {
        TaskItem task = tasks.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Task not found"));
        tasks.delete(task);
        auditService.record(actor, "DELETE", "Task", id, task.getTitle());
    }

    @Transactional(readOnly = true)
    public OpsSummary summary() {
        return new OpsSummary(
                customers.count(),
                tasks.countByStatus(TaskStatus.OPEN),
                tasks.countByStatus(TaskStatus.IN_PROGRESS),
                tasks.countByStatus(TaskStatus.DONE)
        );
    }

    private TaskResponse toResponse(TaskItem t) {
        return new TaskResponse(
                t.getId(),
                t.getCustomer().getId(),
                t.getCustomer().getName(),
                t.getTitle(),
                t.getDescription(),
                t.getStatus(),
                t.getCreatedBy(),
                t.getCreatedAt(),
                t.getUpdatedAt()
        );
    }
}
