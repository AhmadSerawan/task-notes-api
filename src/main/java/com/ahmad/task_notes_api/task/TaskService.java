package com.ahmad.task_notes_api.task;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ahmad.task_notes_api.category.Category;
import com.ahmad.task_notes_api.category.CategoryService;
import com.ahmad.task_notes_api.common.exception.ResourceNotFoundException;
import com.ahmad.task_notes_api.task.dto.TaskCreateRequest;
import com.ahmad.task_notes_api.task.dto.TaskResponse;
import com.ahmad.task_notes_api.task.dto.TaskUpdateRequest;

@Service
@Transactional(readOnly = true)
public class TaskService {

    private final TaskRepository taskRepository;
    private final CategoryService categoryService;

    public TaskService(TaskRepository taskRepository, CategoryService categoryService) {
        this.taskRepository = taskRepository;
        this.categoryService = categoryService;
    }

    public List<TaskResponse> findAll(TaskStatus status, Long categoryId) {
        List<Task> tasks;
        if (status != null && categoryId != null) {
            tasks = taskRepository.findAllByStatusAndCategoryId(status, categoryId);
        } else if (status != null) {
            tasks = taskRepository.findAllByStatus(status);
        } else if (categoryId != null) {
            tasks = taskRepository.findAllByCategoryId(categoryId);
        } else {
            tasks = taskRepository.findAll();
        }
        return tasks.stream().map(TaskResponse::from).toList();
    }

    public TaskResponse findById(Long id) {
        return TaskResponse.from(getEntityById(id));
    }

    @Transactional
    public TaskResponse create(TaskCreateRequest request) {
        Category category = resolveCategory(request.categoryId());
        Task task = new Task(
                request.title().trim(),
                trimToNull(request.description()),
                request.status() != null ? request.status() : TaskStatus.TODO,
                request.priority() != null ? request.priority() : TaskPriority.MEDIUM,
                request.dueDate(),
                category
        );
        return TaskResponse.from(taskRepository.save(task));
    }

    @Transactional
    public TaskResponse update(Long id, TaskUpdateRequest request) {
        Task task = getEntityById(id);

        task.setTitle(request.title().trim());
        task.setDescription(trimToNull(request.description()));
        if (request.status() != null) {
            task.setStatus(request.status());
        }
        if (request.priority() != null) {
            task.setPriority(request.priority());
        }
        task.setDueDate(request.dueDate());

        if (request.clearCategory()) {
            task.setCategory(null);
        } else if (request.categoryId() != null) {
            task.setCategory(categoryService.getEntityById(request.categoryId()));
        }

        return TaskResponse.from(taskRepository.save(task));
    }

    @Transactional
    public void delete(Long id) {
        Task task = getEntityById(id);
        taskRepository.delete(task);
    }

    public Task getEntityById(Long id) {
        return taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task", "id", id));
    }

    private Category resolveCategory(Long categoryId) {
        return categoryId != null ? categoryService.getEntityById(categoryId) : null;
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}