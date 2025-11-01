package uk.lset.service;


import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import uk.lset.entities.Category;
import uk.lset.exceptionHandler.ItemNotFoundException;
import uk.lset.repository.CategoryRepository;
import uk.lset.request.NewCategoryRequest;
import uk.lset.request.UpdateCategoryRequest;

import java.sql.Date;
import java.util.List;

@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;

    @Autowired
    public CategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }


    //Add new category
    @Transactional
    public Category addNewCategory(NewCategoryRequest newCategory) {
        Category category = new Category();
        if(categoryRepository.existsByName(newCategory.getName())){
            throw new RuntimeException("Category name already exists");
        } else {
            category.setName(newCategory.getName());
            category.setCreatedAt(new Date(System.currentTimeMillis()));
            category.setUpdatedAt(new Date(System.currentTimeMillis()));
        }
        return categoryRepository.save(category);
    }

    //Get all categories
    @Transactional
    public List<Category> getAllCategories() {
        return categoryRepository.findAll();
    }

    //get category by id
    @Transactional
    public Category getCategoryById(int id) {
        return categoryRepository.findById(id).orElseThrow(() ->
                new ItemNotFoundException("Category with id: " + id + " not found"));
    }





    // Category entity has only name, created_at, and updated_at fields.
    // It makes sense to allow updating only the name,
    // while updated_at should be set to the current date whenever the entity is updated.
    @Transactional
    public Category updateCategory(int categoryId, UpdateCategoryRequest updateCategory) {
        if (updateCategory.getUpdateName() == null) {
            throw new RuntimeException("Update name not set");
        }
        Category category = categoryRepository.findById(categoryId).orElseThrow(()
                -> new ItemNotFoundException("Category with id: " + categoryId + " not found"));
        category.setName(updateCategory.getUpdateName());
        category.setUpdatedAt(new Date(System.currentTimeMillis()));
        return categoryRepository.save(category);
    }


    //Delete category by id
    @Transactional
    public void deleteCategoryById(int id) {
        if(!categoryRepository.existsById(id)) {
            throw new ItemNotFoundException("Category with id: " + id + " not found");
        }
        categoryRepository.deleteById(id);
    }
}
