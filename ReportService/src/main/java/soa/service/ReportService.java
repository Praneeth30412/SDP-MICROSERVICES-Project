package soa.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.time.YearMonth;
import org.springframework.stereotype.Service;
import java.util.Map;
import java.util.LinkedHashMap;
import soa.client.ExpenseClient;
import soa.model.Expense;
import soa.model.Report;
import soa.repo.ReportRepo;

@Service
public class ReportService {

    private final ReportRepo reportRepo;
    private final ExpenseClient expenseClient;

    public ReportService(
            ReportRepo reportRepo,
            ExpenseClient expenseClient) {

        this.reportRepo = reportRepo;
        this.expenseClient = expenseClient;
    }

    // Generate total expense report
    public Report generateReport(
            Long userId,
            String authorizationHeader) {

        List<Expense> expenses =
                expenseClient.getExpensesByUser(
                        userId,
                        authorizationHeader
                );

        double total = expenses.stream()
                .mapToDouble(Expense::getAmount)
                .sum();

        Report report = new Report();

        report.setUserId(userId);
        report.setTotalExpense(total);
        report.setGeneratedAt(LocalDateTime.now());

        return reportRepo.save(report);
    }

    // Get saved reports of a user
    public List<Report> getReportsByUser(Long userId) {

        return reportRepo.findByUserId(userId);
    }

    // Get all reports
    public List<Report> getAllReports() {

        return reportRepo.findAll();
    }

    // Get report by ID
    public Report getReportById(Long id) {

        return reportRepo.findById(id)
                .orElseThrow(() ->
                    new RuntimeException(
                        "Report not found"
                    )
                );
    }

    // Delete report
    public void deleteReport(Long id) {

        if (!reportRepo.existsById(id)) {

            throw new RuntimeException(
                    "Report not found"
            );
        }

        reportRepo.deleteById(id);
    }

//Generate daily expense report
public Report generateDailyReport(
     Long userId,
     LocalDate date,
     String authorizationHeader) {

 List<Expense> expenses =
         expenseClient.getExpensesByUser(
                 userId,
                 authorizationHeader
         );

 double total = expenses.stream()
         .filter(expense ->
                 expense.getDate() != null &&
                 expense.getDate().equals(date)
         )
         .mapToDouble(Expense::getAmount)
         .sum();

 Report report = new Report();

 report.setUserId(userId);
 report.setTotalExpense(total);
 report.setGeneratedAt(LocalDateTime.now());

 return reportRepo.save(report);
}
//Generate monthly expense report
public Report generateMonthlyReport(
     Long userId,
     int year,
     int month,
     String authorizationHeader) {

 List<Expense> expenses =
         expenseClient.getExpensesByUser(
                 userId,
                 authorizationHeader
         );

 YearMonth yearMonth =
         YearMonth.of(year, month);

 double total = expenses.stream()
         .filter(expense ->
                 expense.getDate() != null &&
                 YearMonth.from(expense.getDate())
                         .equals(yearMonth)
         )
         .mapToDouble(Expense::getAmount)
         .sum();

 Report report = new Report();

 report.setUserId(userId);
 report.setTotalExpense(total);
 report.setGeneratedAt(LocalDateTime.now());

 return reportRepo.save(report);
}
//Generate category-wise expense report
public Map<Long, Double> generateCategoryReport(
     Long userId,
     String authorizationHeader) {

 List<Expense> expenses =
         expenseClient.getExpensesByUser(
                 userId,
                 authorizationHeader
         );

 Map<Long, Double> categoryTotals =
         new LinkedHashMap<>();

 for (Expense expense : expenses) {

     Long categoryId = expense.getCategoryId();

     Double amount = expense.getAmount();

     categoryTotals.put(
             categoryId,
             categoryTotals.getOrDefault(categoryId, 0.0)
                     + amount
     );
 }

 return categoryTotals;
}
//Generate summary report
public Map<String, Object> generateSummaryReport(
     Long userId,
     String authorizationHeader) {

 List<Expense> expenses =
         expenseClient.getExpensesByUser(
                 userId,
                 authorizationHeader
         );

 double total = expenses.stream()
         .mapToDouble(Expense::getAmount)
         .sum();

 double average = expenses.isEmpty()
         ? 0.0
         : total / expenses.size();

 double highest = expenses.stream()
         .mapToDouble(Expense::getAmount)
         .max()
         .orElse(0.0);

 double lowest = expenses.stream()
         .mapToDouble(Expense::getAmount)
         .min()
         .orElse(0.0);

 Map<String, Object> summary =
         new LinkedHashMap<>();

 summary.put("userId", userId);
 summary.put("totalExpense", total);
 summary.put("numberOfExpenses", expenses.size());
 summary.put("averageExpense", average);
 summary.put("highestExpense", highest);
 summary.put("lowestExpense", lowest);

 return summary;
}
//Generate budget status
//Generate monthly budget status
public Map<String, Object> generateBudgetReport(
     Long userId,
     String authorizationHeader) {

 List<Expense> expenses =
         expenseClient.getExpensesByUser(
                 userId,
                 authorizationHeader
         );

 YearMonth currentMonth =
         YearMonth.now();

 double total = expenses.stream()
         .filter(expense ->
                 expense.getDate() != null &&
                 YearMonth.from(expense.getDate())
                         .equals(currentMonth)
         )
         .mapToDouble(Expense::getAmount)
         .sum();

 double budget = 10000.0;

 String status;

 if (total < 8000) {
     status = "WITHIN_BUDGET";
 } else if (total < 10000) {
     status = "NEAR_LIMIT";
 } else {
     status = "OVER_BUDGET";
 }

 double remaining = budget - total;

 Map<String, Object> result =
         new LinkedHashMap<>();

 result.put("userId", userId);
 result.put("month", currentMonth.toString());
 result.put("monthlyBudget", budget);
 result.put("totalExpense", total);
 result.put("remainingBudget", remaining);
 result.put("status", status);

 return result;
}
}