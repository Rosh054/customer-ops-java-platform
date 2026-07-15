package com.customerops.repository;

import com.customerops.model.TaskItem;
import com.customerops.model.TaskStatus;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TaskItemRepository extends JpaRepository<TaskItem, Long> {
    List<TaskItem> findByCustomerIdOrderByCreatedAtDesc(Long customerId);
    List<TaskItem> findByStatusOrderByCreatedAtDesc(TaskStatus status);
    long countByStatus(TaskStatus status);
}
