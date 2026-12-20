package com.ahmad.task_notes_api.task;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface TaskRepository extends JpaRepository<Task, Long> {

    List<Task> findAllByStatus(TaskStatus status);

    List<Task> findAllByCategoryId(Long categoryId);

    List<Task> findAllByStatusAndCategoryId(TaskStatus status, Long categoryId);
}