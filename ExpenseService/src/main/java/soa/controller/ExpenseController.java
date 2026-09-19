package soa.controller;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import soa.model.Expense;
import soa.service.ExpenseService;

@RestController
@RequestMapping("/expenses")
public class ExpenseController {

    private final ExpenseService expenseService;

    public ExpenseController(ExpenseService expenseService) {
        this.expenseService = expenseService;
    }

    // ============================================================
    // CREATE EXPENSE
    // ============================================================
    @PostMapping
    public ResponseEntity<?> createExpense(
            @RequestBody Expense expense,
            Authentication authentication,
            HttpServletRequest request) {

        try {

            String role = getRole(authentication);

            Long loggedInUserId =
                    getUserIdFromRequest(authentication);

            // USER can create only for themselves
            if (role.equals("ROLE_USER")) {
                expense.setUserId(loggedInUserId);
            }

            String authorizationHeader =
                    request.getHeader("Authorization");

            return ResponseEntity.ok(
                    expenseService.createExpense(
                            expense,
                            authorizationHeader
                    )
            );

        } catch (RuntimeException e) {

            return ResponseEntity
                    .badRequest()
                    .body(Map.of(
                            "error",
                            e.getMessage()
                    ));
        }
    }

    // ============================================================
    // GET EXPENSE BY ID
    // ============================================================

    @GetMapping("/{id}")
    public ResponseEntity<?> getExpenseById(
            @PathVariable Long id,
            Authentication authentication) {

        try {

            Expense expense =
                    expenseService.getExpenseById(id);

            String role = getRole(authentication);

            /*
             * USER can view only their own expense.
             */
            if (role.equals("ROLE_USER")) {

                Long loggedInUserId =
                        getUserIdFromRequest(authentication);

                if (!expense.getUserId().equals(loggedInUserId)) {

                    return ResponseEntity
                            .status(HttpStatus.FORBIDDEN)
                            .body(Map.of(
                                    "error",
                                    "You can access only your own expenses"
                            ));
                }
            }

            return ResponseEntity.ok(expense);

        } catch (RuntimeException e) {

            return ResponseEntity
                    .badRequest()
                    .body(Map.of(
                            "error",
                            e.getMessage()
                    ));
        }
    }


    // ============================================================
    // GET ALL EXPENSES
    // ADMIN ONLY
    // ============================================================

    @GetMapping
    public ResponseEntity<List<Expense>> getAllExpenses() {

        return ResponseEntity.ok(
                expenseService.getAllExpenses()
        );
    }


    // ============================================================
    // GET EXPENSES BY USER
    // ============================================================

    @GetMapping("/user/{userId}")
    public ResponseEntity<?> getExpensesByUser(
            @PathVariable Long userId,
            Authentication authentication) {

        String role = getRole(authentication);

        /*
         * USER can access only their own expenses.
         */
        if (role.equals("ROLE_USER")) {

            Long loggedInUserId =
                    getUserIdFromRequest(authentication);

            if (!loggedInUserId.equals(userId)) {

                return ResponseEntity
                        .status(HttpStatus.FORBIDDEN)
                        .body(Map.of(
                                "error",
                                "You can access only your own expenses"
                        ));
            }
        }

        return ResponseEntity.ok(
                expenseService.getExpensesByUser(userId)
        );
    }


    // ============================================================
    // GET EXPENSES BY USER AND DATE
    // ============================================================

    @GetMapping("/user/{userId}/date/{date}")
    public ResponseEntity<?> getExpensesByUserAndDate(
            @PathVariable Long userId,
            @PathVariable LocalDate date,
            Authentication authentication) {

        String role = getRole(authentication);

        /*
         * USER can access only their own expenses.
         */
        if (role.equals("ROLE_USER")) {

            Long loggedInUserId =
                    getUserIdFromRequest(authentication);

            if (!loggedInUserId.equals(userId)) {

                return ResponseEntity
                        .status(HttpStatus.FORBIDDEN)
                        .body(Map.of(
                                "error",
                                "You can access only your own expenses"
                        ));
            }
        }

        return ResponseEntity.ok(
                expenseService.getExpensesByUserAndDate(
                        userId,
                        date
                )
        );
    }


    // ============================================================
    // GET EXPENSES BY USER AND CATEGORY
    // ============================================================

    @GetMapping("/user/{userId}/category/{categoryId}")
    public ResponseEntity<?> getExpensesByUserAndCategory(
            @PathVariable Long userId,
            @PathVariable Long categoryId,
            Authentication authentication) {

        String role = getRole(authentication);

        /*
         * USER can access only their own expenses.
         */
        if (role.equals("ROLE_USER")) {

            Long loggedInUserId =
                    getUserIdFromRequest(authentication);

            if (!loggedInUserId.equals(userId)) {

                return ResponseEntity
                        .status(HttpStatus.FORBIDDEN)
                        .body(Map.of(
                                "error",
                                "You can access only your own expenses"
                        ));
            }
        }

        return ResponseEntity.ok(
                expenseService.getExpensesByUserAndCategory(
                        userId,
                        categoryId
                )
        );
    }


    // ============================================================
    // UPDATE EXPENSE
    // ============================================================

    @PutMapping("/{id}")
    public ResponseEntity<?> updateExpense(
            @PathVariable Long id,
            @RequestBody Expense updatedExpense,
            Authentication authentication) {

        try {

            Expense existingExpense =
                    expenseService.getExpenseById(id);

            String role = getRole(authentication);

            /*
             * USER can update only their own expense.
             */
            if (role.equals("ROLE_USER")) {

                Long loggedInUserId =
                        getUserIdFromRequest(authentication);

                if (!existingExpense.getUserId()
                        .equals(loggedInUserId)) {

                    return ResponseEntity
                            .status(HttpStatus.FORBIDDEN)
                            .body(Map.of(
                                    "error",
                                    "You can update only your own expenses"
                            ));
                }

                /*
                 * Prevent USER from changing ownership.
                 */
                updatedExpense.setUserId(
                        loggedInUserId
                );
            }

            return ResponseEntity.ok(
                    expenseService.updateExpense(
                            id,
                            updatedExpense
                    )
            );

        } catch (RuntimeException e) {

            return ResponseEntity
                    .badRequest()
                    .body(Map.of(
                            "error",
                            e.getMessage()
                    ));
        }
    }


    // ============================================================
    // DELETE EXPENSE
    // ============================================================

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteExpense(
            @PathVariable Long id,
            Authentication authentication) {

        try {

            Expense expense =
                    expenseService.getExpenseById(id);

            String role = getRole(authentication);

            /*
             * USER can delete only their own expense.
             */
            if (role.equals("ROLE_USER")) {

                Long loggedInUserId =
                        getUserIdFromRequest(authentication);

                if (!expense.getUserId()
                        .equals(loggedInUserId)) {

                    return ResponseEntity
                            .status(HttpStatus.FORBIDDEN)
                            .body(Map.of(
                                    "error",
                                    "You can delete only your own expenses"
                            ));
                }
            }

            expenseService.deleteExpense(id);

            return ResponseEntity.ok(
                    Map.of(
                            "message",
                            "Expense deleted successfully"
                    )
            );

        } catch (RuntimeException e) {

            return ResponseEntity
                    .badRequest()
                    .body(Map.of(
                            "error",
                            e.getMessage()
                    ));
        }
    }


    // ============================================================
    // GET ROLE FROM AUTHENTICATION
    // ============================================================

    private String getRole(
            Authentication authentication) {

        return authentication
                .getAuthorities()
                .iterator()
                .next()
                .getAuthority();
    }


    // ============================================================
    // GET LOGGED-IN USER ID FROM JWT
    // ============================================================

    private Long getUserIdFromRequest(
            Authentication authentication) {

        return (Long) authentication.getDetails();
    }
}