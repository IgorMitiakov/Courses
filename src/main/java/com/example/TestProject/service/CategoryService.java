package com.example.TestProject.service;

import com.example.TestProject.dto.category.CategoryRequest;
import com.example.TestProject.dto.category.CategoryResponse;
import com.example.TestProject.exception.DuplicateResourceException;
import com.example.TestProject.exception.ResourceNotFoundException;
import com.example.TestProject.mapper.PlatformMapper;
import com.example.TestProject.model.Category;
import com.example.TestProject.repository.CategoryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final PlatformMapper platformMapper;

    public CategoryService(CategoryRepository categoryRepository, PlatformMapper platformMapper) {
        this.categoryRepository = categoryRepository;
        this.platformMapper = platformMapper;
    }

    @Transactional(readOnly = true)
    public List<CategoryResponse> getAllCategories() {
        return categoryRepository.findAll()
                .stream()
                .map(platformMapper::toCategoryResponse)
                .toList();
    }

    @Transactional
    public CategoryResponse createCategory(CategoryRequest request) {
        validateDuplicates(request, null);

        Category category = new Category();
        applyRequest(category, request);
        return platformMapper.toCategoryResponse(categoryRepository.save(category));
    }

    @Transactional
    public CategoryResponse updateCategory(Long id, CategoryRequest request) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Категория не найдена"));

        validateDuplicates(request, category);
        applyRequest(category, request);
        return platformMapper.toCategoryResponse(categoryRepository.save(category));
    }

    @Transactional
    public void deleteCategory(Long id) {
        if (!categoryRepository.existsById(id)) {
            throw new ResourceNotFoundException("Категория не найдена");
        }
        categoryRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public Category getRequiredCategory(Long categoryId) {
        return categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Категория не найдена"));
    }

    private void applyRequest(Category category, CategoryRequest request) {
        category.setName(request.name());
        category.setDescription(request.description());
        category.setSlug(request.slug().toLowerCase());
    }

    private void validateDuplicates(CategoryRequest request, Category currentCategory) {
        boolean sameName = currentCategory != null && currentCategory.getName().equalsIgnoreCase(request.name());
        boolean sameSlug = currentCategory != null && currentCategory.getSlug().equalsIgnoreCase(request.slug());

        if (!sameName && categoryRepository.existsByNameIgnoreCase(request.name())) {
            throw new DuplicateResourceException("Категория с таким названием уже существует");
        }

        if (!sameSlug && categoryRepository.existsBySlugIgnoreCase(request.slug())) {
            throw new DuplicateResourceException("Категория с таким slug уже существует");
        }
    }
}
