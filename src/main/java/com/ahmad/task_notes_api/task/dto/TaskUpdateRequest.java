package com.ahmad.task_notes_api.task.dto;

import java.time.LocalDate;

import com.ahmad.task_notes_api.task.TaskPriority;
import com.ahmad.task_notes_api.task.TaskStatus;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record TaskUpdateRequest(
        @NotBlank(message = "Task title is required")
        @Size(max = 140, message = "Task title must be at most 140 characters")
        String title,

        @Size(max = 2000, message = "Description must be at most 2000 characters")
        String description,

        TaskStatus status,

        TaskPriority priority,

        LocalDate dueDate,

        Long categoryId,

        boolean clearCategory
) {
}