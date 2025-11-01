package uk.lset.controller;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import uk.lset.entities.Category;
import uk.lset.request.NewCategoryRequest;
import uk.lset.request.UpdateCategoryRequest;
import uk.lset.service.CategoryService;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("api/rest")
public class CategoryController {

    private final CategoryService categoryService;

    @Autowired
    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }


    @PostMapping(path = "/category", consumes = "application/json", produces = "application/json")
    public ResponseEntity<?> addNewCategory(@Valid @RequestBody NewCategoryRequest category) {
        return ResponseEntity.status(HttpStatus.CREATED).body(categoryService.addNewCategory(category));
    }

    @GetMapping(path = "/category", produces = "application/json")
    public ResponseEntity<List<Category>> getAllCategories() {
        List<Category> categories = categoryService.getAllCategories();
        return ResponseEntity.ok(Optional.ofNullable(categories).orElse(Collections.emptyList()));
    }

    @GetMapping(path = "category/{id}")
    public ResponseEntity<Category> getCategoryById(@PathVariable int id) {
        Category category = categoryService.getCategoryById(id);
        return ResponseEntity.ok(category);
    }

    @PutMapping(path = "/category/{id}")
    public ResponseEntity<Category> updateCategory(@Valid @PathVariable int id, @Valid @RequestBody UpdateCategoryRequest request) {
        Category category = categoryService.updateCategory(id, request);
        return ResponseEntity.ok(category);
    }

    @DeleteMapping(path = "/category/{id}")
    public ResponseEntity<String> deleteCategory(@PathVariable int id) {
        categoryService.deleteCategoryById(id);
        return ResponseEntity.ok("Category with id " + id + " deleted.");
    }

}
