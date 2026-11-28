
package soa;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import soa.client.ExpenseClient;
import soa.model.Expense;
import soa.model.Report;
import soa.repo.ReportRepo;
import soa.service.ReportService;

@ExtendWith(MockitoExtension.class)
class ReportServiceTest {

    @Mock
    private ReportRepo reportRepo;

    @Mock
    private ExpenseClient expenseClient;

    @InjectMocks
    private ReportService reportService;

    private Expense expense1;
    private Expense expense2;
    private String token;

    @BeforeEach
    void setUp() {

        token = "Bearer mock-token";

        expense1 = new Expense();
        expense1.setUserId(2L);
        expense1.setAmount(500.0);
        expense1.setDate(LocalDate.now());
        expense1.setCategoryId(1L);
        expense1.setDescription("Lunch");

        expense2 = new Expense();
        expense2.setUserId(2L);
        expense2.setAmount(1000.0);
        expense2.setDate(LocalDate.now());
        expense2.setCategoryId(2L);
        expense2.setDescription("Travel");
    }

    // Test 1: Generate total expense report
    @Test
    void testGenerateReport() {

        when(expenseClient.getExpensesByUser(2L, token))
                .thenReturn(List.of(expense1, expense2));

        when(reportRepo.save(any(Report.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Report result = reportService.generateReport(2L, token);

        assertNotNull(result);
        assertEquals(2L, result.getUserId());
        assertEquals(1500.0, result.getTotalExpense());
        assertNotNull(result.getGeneratedAt());

        verify(reportRepo).save(any(Report.class));
    }

    // Test 2: Get reports by user
    @Test
    void testGetReportsByUser() {

        Report report = new Report();
        report.setUserId(2L);
        report.setTotalExpense(1500.0);

        when(reportRepo.findByUserId(2L))
                .thenReturn(List.of(report));

        List<Report> result =
                reportService.getReportsByUser(2L);

        assertEquals(1, result.size());
        assertEquals(2L, result.get(0).getUserId());
    }

    // Test 3: Get all reports
    @Test
    void testGetAllReports() {

        Report report = new Report();
        report.setUserId(2L);
        report.setTotalExpense(1500.0);

        when(reportRepo.findAll())
                .thenReturn(List.of(report));

        List<Report> result =
                reportService.getAllReports();

        assertEquals(1, result.size());
        verify(reportRepo).findAll();
    }

    // Test 4: Get report by ID
    @Test
    void testGetReportById() {

        Report report = new Report();
        report.setUserId(2L);
        report.setTotalExpense(1500.0);

        when(reportRepo.findById(1L))
                .thenReturn(Optional.of(report));

        Report result =
                reportService.getReportById(1L);

        assertNotNull(result);
        assertEquals(1500.0, result.getTotalExpense());
    }

    // Test 5: Report not found
    @Test
    void testGetReportNotFound() {

        when(reportRepo.findById(99L))
                .thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> reportService.getReportById(99L)
        );

        assertEquals("Report not found", exception.getMessage());
    }

    // Test 6: Delete report successfully
    @Test
    void testDeleteReport() {

        when(reportRepo.existsById(1L))
                .thenReturn(true);

        reportService.deleteReport(1L);

        verify(reportRepo).deleteById(1L);
    }

    // Test 7: Delete nonexistent report
    @Test
    void testDeleteReportNotFound() {

        when(reportRepo.existsById(99L))
                .thenReturn(false);

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> reportService.deleteReport(99L)
        );

        assertEquals("Report not found", exception.getMessage());

        verify(reportRepo, never()).deleteById(anyLong());
    }

    // Test 8: Generate daily report
    @Test
    void testGenerateDailyReport() {

        LocalDate today = LocalDate.now();

        when(expenseClient.getExpensesByUser(2L, token))
                .thenReturn(List.of(expense1, expense2));

        when(reportRepo.save(any(Report.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Report result = reportService.generateDailyReport(
                2L, today, token
        );

        assertEquals(1500.0, result.getTotalExpense());
        assertEquals(2L, result.getUserId());

        verify(reportRepo).save(any(Report.class));
    }

    // Test 9: Generate monthly report
    @Test
    void testGenerateMonthlyReport() {

        YearMonth currentMonth = YearMonth.now();

        when(expenseClient.getExpensesByUser(2L, token))
                .thenReturn(List.of(expense1, expense2));

        when(reportRepo.save(any(Report.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Report result = reportService.generateMonthlyReport(
                2L,
                currentMonth.getYear(),
                currentMonth.getMonthValue(),
                token
        );

        assertEquals(1500.0, result.getTotalExpense());

        verify(reportRepo).save(any(Report.class));
    }

    // Test 10: Generate category-wise report
    @Test
    void testGenerateCategoryReport() {

        when(expenseClient.getExpensesByUser(2L, token))
                .thenReturn(List.of(expense1, expense2));

        Map<Long, Double> result =
                reportService.generateCategoryReport(2L, token);

        assertEquals(500.0, result.get(1L));
        assertEquals(1000.0, result.get(2L));
        assertEquals(2, result.size());
    }

    // Test 11: Generate summary report
    @Test
    void testGenerateSummaryReport() {

        when(expenseClient.getExpensesByUser(2L, token))
                .thenReturn(List.of(expense1, expense2));

        Map<String, Object> result =
                reportService.generateSummaryReport(2L, token);

        assertEquals(2L, result.get("userId"));
        assertEquals(1500.0, result.get("totalExpense"));
        assertEquals(2, result.get("numberOfExpenses"));
        assertEquals(750.0, result.get("averageExpense"));
        assertEquals(1000.0, result.get("highestExpense"));
        assertEquals(500.0, result.get("lowestExpense"));
    }

    // Test 12: Budget within limit
    @Test
    void testBudgetWithinLimit() {

        expense1.setAmount(500.0);

        when(expenseClient.getExpensesByUser(2L, token))
                .thenReturn(List.of(expense1));

        Map<String, Object> result =
                reportService.generateBudgetReport(2L, token);

        assertEquals(500.0, result.get("totalExpense"));
        assertEquals(9500.0, result.get("remainingBudget"));
        assertEquals("WITHIN_BUDGET", result.get("status"));
    }

    // Test 13: Budget near limit
    @Test
    void testBudgetNearLimit() {

        expense1.setAmount(8500.0);

        when(expenseClient.getExpensesByUser(2L, token))
                .thenReturn(List.of(expense1));

        Map<String, Object> result =
                reportService.generateBudgetReport(2L, token);

        assertEquals(8500.0, result.get("totalExpense"));
        assertEquals(1500.0, result.get("remainingBudget"));
        assertEquals("NEAR_LIMIT", result.get("status"));
    }

    // Test 14: Budget exceeded
    @Test
    void testBudgetOverLimit() {

        expense1.setAmount(12000.0);

        when(expenseClient.getExpensesByUser(2L, token))
                .thenReturn(List.of(expense1));

        Map<String, Object> result =
                reportService.generateBudgetReport(2L, token);

        assertEquals(12000.0, result.get("totalExpense"));
        assertEquals(-2000.0, result.get("remainingBudget"));
        assertEquals("OVER_BUDGET", result.get("status"));
    }
}
