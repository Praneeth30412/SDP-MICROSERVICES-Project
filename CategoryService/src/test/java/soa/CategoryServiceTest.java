
package soa;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import soa.model.Category;
import soa.repo.CategoryRepo;
import soa.service.CategoryService;

@ExtendWith(MockitoExtension.class)
class CategoryServiceTest {

    @Mock
    private CategoryRepo categoryRepo;

    @InjectMocks
    private CategoryService categoryService;

    private Category category;

    @BeforeEach
    void setUp() {
        category = new Category();
        category.setCategoryId(1L);
        category.setName("Food");
    }

    // Test 1: Create category successfully
    @Test
    void testCreateCategorySuccess() {

        when(categoryRepo.existsByName("Food"))
                .thenReturn(false);

        when(categoryRepo.save(any(Category.class)))
                .thenReturn(category);

        Category result =
                categoryService.createCategory(category);

        assertNotNull(result);
        assertEquals("Food", result.getName());

        verify(categoryRepo).save(category);
    }

    // Test 2: Create category with empty name
    @Test
    void testCreateCategoryEmptyName() {

        Category newCategory = new Category();
        newCategory.setName("");

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> categoryService.createCategory(newCategory)
        );

        assertEquals(
                "Category name is required",
                exception.getMessage()
        );

        verify(categoryRepo, never()).save(any(Category.class));
    }

    // Test 3: Duplicate category
    @Test
    void testCreateDuplicateCategory() {

        when(categoryRepo.existsByName("Food"))
                .thenReturn(true);

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> categoryService.createCategory(category)
        );

        assertEquals(
                "Category already exists",
                exception.getMessage()
        );

        verify(categoryRepo, never()).save(any(Category.class));
    }

    // Test 4: Get all categories
    @Test
    void testGetAllCategories() {

        List<Category> categories = List.of(category);

        when(categoryRepo.findAll())
                .thenReturn(categories);

        List<Category> result =
                categoryService.getAllCategories();

        assertEquals(1, result.size());
        assertEquals("Food", result.get(0).getName());

        verify(categoryRepo).findAll();
    }

    // Test 5: Get category by ID
    @Test
    void testGetCategoryById() {

        when(categoryRepo.findById(1L))
                .thenReturn(Optional.of(category));

        Category result =
                categoryService.getCategoryById(1L);

        assertNotNull(result);
        assertEquals(1L, result.getCategoryId());
        assertEquals("Food", result.getName());
    }

    // Test 6: Get nonexistent category
    @Test
    void testGetCategoryNotFound() {

        when(categoryRepo.findById(99L))
                .thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> categoryService.getCategoryById(99L)
        );

        assertEquals(
                "Category not found",
                exception.getMessage()
        );
    }

    // Test 7: Update category
    @Test
    void testUpdateCategorySuccess() {

        Category updatedCategory = new Category();
        updatedCategory.setName("Entertainment");

        when(categoryRepo.findById(1L))
                .thenReturn(Optional.of(category));

        when(categoryRepo.save(any(Category.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Category result = categoryService.updateCategory(
                1L, updatedCategory
        );

        assertEquals("Entertainment", result.getName());

        verify(categoryRepo).save(category);
    }

    // Test 8: Delete category
    @Test
    void testDeleteCategorySuccess() {

        when(categoryRepo.existsById(1L))
                .thenReturn(true);

        categoryService.deleteCategory(1L);

        verify(categoryRepo).deleteById(1L);
    }

    // Test 9: Delete nonexistent category
    @Test
    void testDeleteCategoryNotFound() {

        when(categoryRepo.existsById(99L))
                .thenReturn(false);

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> categoryService.deleteCategory(99L)
        );

        assertEquals(
                "Category not found",
                exception.getMessage()
        );

        verify(categoryRepo, never()).deleteById(anyLong());
    }
}
