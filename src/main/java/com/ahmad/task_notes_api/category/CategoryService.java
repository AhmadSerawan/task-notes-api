package com.ahmad.task_notes_api.category;

import java.util.List;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ahmad.task_notes_api.category.dto.CategoryRequest;
import com.ahmad.task_notes_api.category.dto.CategoryResponse;
import com.ahmad.task_notes_api.common.exception.DuplicateResourceException;
import com.ahmad.task_notes_api.common.exception.ResourceNotFoundException;

@Service
@Transactional(readOnly = true)
public class CategoryService {

    private final CategoryRepository categoryRepository;

    public CategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    public List<CategoryResponse> findAll() {
        return categoryRepository.findAll()
                .stream()
                .map(CategoryResponse::from)
                .toList();
    }

    public CategoryResponse findById(Long id) {
        return CategoryResponse.from(getEntityById(id));
    }

    @Transactional
    public CategoryResponse create(CategoryRequest request) {
        String normalizedName = request.name().trim();
        if (categoryRepository.existsByNameIgnoreCase(normalizedName)) {
            throw new DuplicateResourceException("Category", "name", normalizedName);
        }

        Category category = new Category(normalizedName, trimToNull(request.description()));
        try {
            Category saved = categoryRepository.save(category);
            return CategoryResponse.from(saved);
        } catch (DataIntegrityViolationException ex) {
            throw new DuplicateResourceException("Category", "name", normalizedName);
        }
    }

    @Transactional
    public CategoryResponse update(Long id, CategoryRequest request) {
        Category category = getEntityById(id);
        String normalizedName = request.name().trim();

        categoryRepository.findByNameIgnoreCase(normalizedName)
                .filter(existing -> !existing.getId().equals(id))
                .ifPresent(existing -> {
                    throw new DuplicateResourceException("Category", "name", normalizedName);
                });

        category.setName(normalizedName);
        category.setDescription(trimToNull(request.description()));

        try {
            Category saved = categoryRepository.save(category);
            return CategoryResponse.from(saved);
        } catch (DataIntegrityViolationException ex) {
            throw new DuplicateResourceException("Category", "name", normalizedName);
        }
    }

    @Transactional
    public void delete(Long id) {
        Category category = getEntityById(id);
        categoryRepository.delete(category);
    }

    public Category getEntityById(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category", "id", id));
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}