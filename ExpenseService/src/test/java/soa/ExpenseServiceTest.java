
package soa;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import soa.client.CategoryClient;
import soa.model.Expense;
import soa.repo.ExpenseRepo;
import soa.service.ExpenseService;

@ExtendWith(MockitoExtension.class)
class ExpenseServiceTest {

    @Mock
    private ExpenseRepo expenseRepo;

    @Mock
    private CategoryClient categoryClient;

    @InjectMocks
    private ExpenseService expenseService;

    private Expense expense;

    @BeforeEach
    void setUp() {

        expense = new Expense();

        expense.setUserId(2L);
        expense.setAmount(500.0);
        expense.setDate(LocalDate.of(2026, 10, 30));
        expense.setCategoryId(1L);
        expense.setDescription("Lunch");
    }

    // Test 1: Create expense successfully
    @Test
    void testCreateExpenseSuccess() {

        String token = "Bearer mock-token";

        when(categoryClient.categoryExists(1L, token))
                .thenReturn(true);

        when(expenseRepo.save(any(Expense.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Expense result =
                expenseService.createExpense(expense, token);

        assertNotNull(result);
        assertEquals(2L, result.getUserId());
        assertEquals(500.0, result.getAmount());
        assertEquals(1L, result.getCategoryId());
        assertEquals("Lunch", result.getDescription());

        verify(categoryClient).categoryExists(1L, token);
        verify(expenseRepo).save(expense);
    }

    // Test 2: User ID is missing
    @Test
    void testCreateExpenseWithoutUserId() {

        expense.setUserId(null);

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> expenseService.createExpense(expense, "Bearer token")
        );

        assertEquals("User ID is required", exception.getMessage());

        verify(expenseRepo, never()).save(any(Expense.class));
        verifyNoInteractions(categoryClient);
    }

    // Test 3: Invalid expense amount
    @Test
    void testCreateExpenseInvalidAmount() {

        expense.setAmount(-500.0);

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> expenseService.createExpense(expense, "Bearer token")
        );

        assertEquals(
                "Amount must be greater than 0",
                exception.getMessage()
        );

        verify(expenseRepo, never()).save(any(Expense.class));
        verifyNoInteractions(categoryClient);
    }

    // Test 4: Category ID is missing
    @Test
    void testCreateExpenseWithoutCategory() {

        expense.setCategoryId(null);

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> expenseService.createExpense(expense, "Bearer token")
        );

        assertEquals(
                "Category ID is required",
                exception.getMessage()
        );

        verifyNoInteractions(categoryClient);
        verify(expenseRepo, never()).save(any(Expense.class));
    }

    // Test 5: Category does not exist
    @Test
    void testCreateExpenseInvalidCategory() {

        String token = "Bearer mock-token";

        when(categoryClient.categoryExists(1L, token))
                .thenReturn(false);

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> expenseService.createExpense(expense, token)
        );

        assertEquals(
                "Category does not exist",
                exception.getMessage()
        );

        verify(expenseRepo, never()).save(any(Expense.class));
    }

    // Test 6: Automatically set date when date is missing
    @Test
    void testCreateExpenseWithoutDate() {

        expense.setDate(null);

        when(categoryClient.categoryExists(1L, "Bearer token"))
                .thenReturn(true);

        when(expenseRepo.save(any(Expense.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Expense result =
                expenseService.createExpense(expense, "Bearer token");

        assertEquals(LocalDate.now(), result.getDate());
        verify(expenseRepo).save(expense);
    }

    // Test 7: Get expense by ID
    @Test
    void testGetExpenseById() {

        when(expenseRepo.findById(1L))
                .thenReturn(Optional.of(expense));

        Expense result =
                expenseService.getExpenseById(1L);

        assertNotNull(result);
        assertEquals(500.0, result.getAmount());

        verify(expenseRepo).findById(1L);
    }

    // Test 8: Expense not found
    @Test
    void testGetExpenseNotFound() {

        when(expenseRepo.findById(99L))
                .thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> expenseService.getExpenseById(99L)
        );

        assertEquals("Expense not found", exception.getMessage());
    }

    // Test 9: Get all expenses
    @Test
    void testGetAllExpenses() {

        when(expenseRepo.findAll())
                .thenReturn(List.of(expense));

        List<Expense> result =
                expenseService.getAllExpenses();

        assertEquals(1, result.size());
        assertEquals(500.0, result.get(0).getAmount());

        verify(expenseRepo).findAll();
    }

    // Test 10: Get expenses by user
    @Test
    void testGetExpensesByUser() {

        when(expenseRepo.findByUserId(2L))
                .thenReturn(List.of(expense));

        List<Expense> result =
                expenseService.getExpensesByUser(2L);

        assertEquals(1, result.size());
        assertEquals(2L, result.get(0).getUserId());
    }

    // Test 11: Update expense
    @Test
    void testUpdateExpenseSuccess() {

        Expense updatedExpense = new Expense();

        updatedExpense.setAmount(800.0);
        updatedExpense.setDate(LocalDate.of(2026, 10, 30));
        updatedExpense.setCategoryId(1L);
        updatedExpense.setDescription("Team Lunch");

        when(expenseRepo.findById(1L))
                .thenReturn(Optional.of(expense));

        when(expenseRepo.save(any(Expense.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Expense result =
                expenseService.updateExpense(1L, updatedExpense);

        assertEquals(800.0, result.getAmount());
        assertEquals("Team Lunch", result.getDescription());

        verify(expenseRepo).save(expense);
    }

    // Test 12: Delete expense
    @Test
    void testDeleteExpenseSuccess() {

        when(expenseRepo.existsById(1L))
                .thenReturn(true);

        expenseService.deleteExpense(1L);

        verify(expenseRepo).deleteById(1L);
    }

    // Test 13: Delete nonexistent expense
    @Test
    void testDeleteExpenseNotFound() {

        when(expenseRepo.existsById(99L))
                .thenReturn(false);

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> expenseService.deleteExpense(99L)
        );

        assertEquals("Expense not found", exception.getMessage());

        verify(expenseRepo, never()).deleteById(anyLong());
    }
}
