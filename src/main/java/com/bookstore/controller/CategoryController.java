package com.bookstore.controller;
import com.bookstore.dto.CategoryDTO;
import com.bookstore.service.CategoryService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController @RequestMapping("/api/categories") @RequiredArgsConstructor @Tag(name = "Categories")
public class CategoryController {
    private final CategoryService categoryService;
    @GetMapping public ResponseEntity<List<CategoryDTO>> getAllCategories() { return ResponseEntity.ok(categoryService.getAllCategories()); }
    @PostMapping public ResponseEntity<CategoryDTO> addCategory(@Valid @RequestBody CategoryDTO dto) { return new ResponseEntity<>(categoryService.addCategory(dto), HttpStatus.CREATED); }
    @PutMapping("/{id}") public ResponseEntity<CategoryDTO> updateCategory(@PathVariable Long id, @Valid @RequestBody CategoryDTO dto) { return ResponseEntity.ok(categoryService.updateCategory(id, dto)); }
    @DeleteMapping("/{id}") public ResponseEntity<String> deleteCategory(@PathVariable Long id) { categoryService.deleteCategory(id); return ResponseEntity.ok("Category deleted"); }
}