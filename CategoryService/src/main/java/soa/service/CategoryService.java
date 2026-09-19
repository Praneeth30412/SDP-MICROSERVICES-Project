package soa.service;

import java.util.List;

import org.springframework.stereotype.Service;

import soa.model.Category;
import soa.repo.CategoryRepo;

@Service
public class CategoryService {

    private final CategoryRepo categoryRepo;

    public CategoryService(CategoryRepo categoryRepo) {
        this.categoryRepo = categoryRepo;
    }

    // Create Category
    public Category createCategory(Category category) {

        if (category.getName() == null
                || category.getName().isBlank()) {

            throw new RuntimeException("Category name is required");
        }

        if (categoryRepo.existsByName(category.getName())) {

            throw new RuntimeException("Category already exists");
        }

        return categoryRepo.save(category);
    }

    // Get All Categories
    public List<Category> getAllCategories() {
        return categoryRepo.findAll();
    }

    // Get Category By ID
    public Category getCategoryById(Long id) {

        return categoryRepo.findById(id)
                .orElseThrow(() ->
                    new RuntimeException("Category not found"));
    }

    // Update Category
    public Category updateCategory(
            Long id,
            Category updatedCategory) {

        Category existingCategory =
                getCategoryById(id);

        if (updatedCategory.getName() == null
                || updatedCategory.getName().isBlank()) {

            throw new RuntimeException(
                    "Category name is required");
        }

        existingCategory.setName(
                updatedCategory.getName());

        return categoryRepo.save(existingCategory);
    }

    // Delete Category
    public void deleteCategory(Long id) {

        if (!categoryRepo.existsById(id)) {

            throw new RuntimeException(
                    "Category not found");
        }

        categoryRepo.deleteById(id);
    }
}