package soa.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;

import soa.model.Expense;
import soa.repo.ExpenseRepo;
import soa.client.CategoryClient;
@Service
public class ExpenseService {
	private final CategoryClient categoryClient;

    private final ExpenseRepo expenseRepo;

    public ExpenseService(
            ExpenseRepo expenseRepo,
            CategoryClient categoryClient) {

        this.expenseRepo = expenseRepo;
        this.categoryClient = categoryClient;
    }

    public Expense createExpense(
            Expense expense,
            String authorizationHeader) {

        if (expense.getUserId() == null) {
            throw new RuntimeException(
                    "User ID is required"
            );
        }

        if (expense.getAmount() == null ||
                expense.getAmount() <= 0) {

            throw new RuntimeException(
                    "Amount must be greater than 0"
            );
        }

        if (expense.getCategoryId() == null) {

            throw new RuntimeException(
                    "Category ID is required"
            );
        }

        // Check category using Category Service
        boolean categoryExists =
                categoryClient.categoryExists(
                        expense.getCategoryId(),
                        authorizationHeader
                );

        if (!categoryExists) {

            throw new RuntimeException(
                    "Category does not exist"
            );
        }

        if (expense.getDate() == null) {

            expense.setDate(
                    java.time.LocalDate.now()
            );
        }

        return expenseRepo.save(expense);
    }

    // Get Expense by ID
    public Expense getExpenseById(Long id) {

        return expenseRepo.findById(id)
                .orElseThrow(() ->
                    new RuntimeException("Expense not found"));
    }

    // Get all expenses
    public List<Expense> getAllExpenses() {
        return expenseRepo.findAll();
    }

    // Get user's expenses
    public List<Expense> getExpensesByUser(Long userId) {

        return expenseRepo.findByUserId(userId);
    }

    // Get user's expenses by date
    public List<Expense> getExpensesByUserAndDate(
            Long userId,
            LocalDate date) {

        return expenseRepo.findByUserIdAndDate(
                userId,
                date
        );
    }

    // Get user's expenses by category
    public List<Expense> getExpensesByUserAndCategory(
            Long userId,
            Long categoryId) {

        return expenseRepo.findByUserIdAndCategoryId(
                userId,
                categoryId
        );
    }

    // Update Expense
    public Expense updateExpense(
            Long id,
            Expense updatedExpense) {

        Expense existingExpense =
                getExpenseById(id);

        if (updatedExpense.getAmount() != null) {

            if (updatedExpense.getAmount() <= 0) {
                throw new RuntimeException(
                        "Expense amount must be greater than zero");
            }

            existingExpense.setAmount(
                    updatedExpense.getAmount()
            );
        }

        if (updatedExpense.getDate() != null) {
            existingExpense.setDate(
                    updatedExpense.getDate()
            );
        }

        if (updatedExpense.getCategoryId() != null) {
            existingExpense.setCategoryId(
                    updatedExpense.getCategoryId()
            );
        }

        if (updatedExpense.getDescription() != null) {
            existingExpense.setDescription(
                    updatedExpense.getDescription()
            );
        }

        return expenseRepo.save(existingExpense);
    }

    // Delete Expense
    public void deleteExpense(Long id) {

        if (!expenseRepo.existsById(id)) {

            throw new RuntimeException(
                    "Expense not found");
        }

        expenseRepo.deleteById(id);
    }
}