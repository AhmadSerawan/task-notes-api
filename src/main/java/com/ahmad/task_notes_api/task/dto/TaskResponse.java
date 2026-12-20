package com.ahmad.task_notes_api.task.dto;

import java.time.Instant;
import java.time.LocalDate;

import com.ahmad.task_notes_api.category.Category;
import com.ahmad.task_notes_api.task.Task;
import com.ahmad.task_notes_api.task.TaskPriority;
import com.ahmad.task_notes_api.task.TaskStatus;

public record TaskResponse(
        Long id,
        String title,
        String description,
        TaskStatus status,
        TaskPriority priority,
        LocalDate dueDate,
        Long categoryId,
        String categoryName,
        Instant createdAt,
        Instant updatedAt
) {
    public static TaskResponse from(Task task) {
        Category category = task.getCategory();
        return new TaskResponse(
                task.getId(),
                task.getTitle(),
                task.getDescription(),
                task.getStatus(),
                task.getPriority(),
                task.getDueDate(),
                category != null ? category.getId() : null,
                category != null ? category.getName() : null,
                task.getCreatedAt(),
                task.getUpdatedAt()
        );
    }
}