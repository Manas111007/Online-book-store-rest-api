package com.bookstore.service;
import com.bookstore.dto.CategoryDTO;
import com.bookstore.entity.Category;
import com.bookstore.exception.ResourceNotFoundException;
import com.bookstore.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;

@Service @RequiredArgsConstructor
public class CategoryService {
    private final CategoryRepository categoryRepository;
    public List<CategoryDTO> getAllCategories() {
        return categoryRepository.findAll().stream().map(this::mapToDTO).collect(Collectors.toList());
    }
    public CategoryDTO addCategory(CategoryDTO dto) {
        Category category = Category.builder().name(dto.getName()).description(dto.getDescription()).build();
        return mapToDTO(categoryRepository.save(category));
    }
    public CategoryDTO updateCategory(Long id, CategoryDTO dto) {
        Category category = categoryRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Category not found"));
        category.setName(dto.getName()); category.setDescription(dto.getDescription());
        return mapToDTO(categoryRepository.save(category));
    }
    public void deleteCategory(Long id) {
        Category category = categoryRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Category not found"));
        categoryRepository.delete(category);
    }
    private CategoryDTO mapToDTO(Category category) {
        return CategoryDTO.builder().id(category.getId()).name(category.getName()).description(category.getDescription()).build();
    }
}