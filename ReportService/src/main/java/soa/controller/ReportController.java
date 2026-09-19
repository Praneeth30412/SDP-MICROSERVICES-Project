package soa.controller;

import java.util.List;
import java.util.Map;
import java.time.YearMonth;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import soa.model.Report;
import soa.service.ReportService;
import java.time.LocalDate;
@RestController
@RequestMapping("/reports")
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    // Generate report from Expense Service
    @PostMapping("/generate/{userId}")
    public ResponseEntity<?> generateReport(
            @PathVariable Long userId,
            HttpServletRequest request,
            org.springframework.security.core.Authentication authentication) {

        try {

            String role =
                    authentication.getAuthorities()
                            .iterator()
                            .next()
                            .getAuthority();

            // USER can generate only their own report
            if (role.equals("ROLE_USER")) {

                Long loggedInUserId =
                        (Long) authentication.getDetails();

                if (!loggedInUserId.equals(userId)) {

                    return ResponseEntity
                            .status(HttpStatus.FORBIDDEN)
                            .body(Map.of(
                                    "error",
                                    "You can generate only your own report"
                            ));
                }
            }

            String authorizationHeader =
                    request.getHeader("Authorization");

            Report report =
                    reportService.generateReport(
                            userId,
                            authorizationHeader
                    );

            return ResponseEntity.ok(report);

        } catch (RuntimeException e) {

            return ResponseEntity
                    .badRequest()
                    .body(Map.of(
                            "error",
                            e.getMessage()
                    ));
        }
    }

    // Get all reports - ADMIN
    @GetMapping
    public ResponseEntity<List<Report>> getAllReports() {

        return ResponseEntity.ok(
                reportService.getAllReports()
        );
    }

    // Get reports by user
    @GetMapping("/user/{userId}")
    public ResponseEntity<?> getReportsByUser(
            @PathVariable Long userId,
            org.springframework.security.core.Authentication authentication) {

        String role =
                authentication.getAuthorities()
                        .iterator()
                        .next()
                        .getAuthority();

        // USER can access only own reports
        if (role.equals("ROLE_USER")) {

            Long loggedInUserId =
                    (Long) authentication.getDetails();

            if (!loggedInUserId.equals(userId)) {

                return ResponseEntity
                        .status(HttpStatus.FORBIDDEN)
                        .body(Map.of(
                                "error",
                                "You can access only your own reports"
                        ));
            }
        }

        return ResponseEntity.ok(
                reportService.getReportsByUser(userId)
        );
    }

    // Get report by ID
    @GetMapping("/{id}")
    public ResponseEntity<?> getReportById(
            @PathVariable Long id,
            org.springframework.security.core.Authentication authentication) {

        try {

            Report report =
                    reportService.getReportById(id);

            String role =
                    authentication.getAuthorities()
                            .iterator()
                            .next()
                            .getAuthority();

            // USER can access only own report
            if (role.equals("ROLE_USER")) {

                Long loggedInUserId =
                        (Long) authentication.getDetails();

                if (!loggedInUserId.equals(
                        report.getUserId())) {

                    return ResponseEntity
                            .status(HttpStatus.FORBIDDEN)
                            .body(Map.of(
                                    "error",
                                    "You can access only your own reports"
                            ));
                }
            }

            return ResponseEntity.ok(report);

        } catch (RuntimeException e) {

            return ResponseEntity
                    .badRequest()
                    .body(Map.of(
                            "error",
                            e.getMessage()
                    ));
        }
    }

    // Delete report - ADMIN only
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteReport(
            @PathVariable Long id) {

        try {

            reportService.deleteReport(id);

            return ResponseEntity.ok(
                    Map.of(
                            "message",
                            "Report deleted successfully"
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
 // Generate daily report
    @GetMapping("/user/{userId}/daily/{date}")
    public ResponseEntity<?> generateDailyReport(
            @PathVariable Long userId,
            @PathVariable LocalDate date,
            HttpServletRequest request,
            org.springframework.security.core.Authentication authentication) {

        try {

            String role =
                    authentication.getAuthorities()
                            .iterator()
                            .next()
                            .getAuthority();

            // USER can access only their own daily report
            if (role.equals("ROLE_USER")) {

                Long loggedInUserId =
                        (Long) authentication.getDetails();

                if (!loggedInUserId.equals(userId)) {

                    return ResponseEntity
                            .status(HttpStatus.FORBIDDEN)
                            .body(Map.of(
                                    "error",
                                    "You can access only your own report"
                            ));
                }
            }

            String authorizationHeader =
                    request.getHeader("Authorization");

            Report report =
                    reportService.generateDailyReport(
                            userId,
                            date,
                            authorizationHeader
                    );

            return ResponseEntity.ok(report);

        } catch (RuntimeException e) {

            return ResponseEntity
                    .badRequest()
                    .body(Map.of(
                            "error",
                            e.getMessage()
                    ));
        }
    }
 // Generate monthly report
    @GetMapping("/user/{userId}/monthly/{year}/{month}")
    public ResponseEntity<?> generateMonthlyReport(
            @PathVariable Long userId,
            @PathVariable int year,
            @PathVariable int month,
            HttpServletRequest request,
            org.springframework.security.core.Authentication authentication) {

        try {

            String role =
                    authentication.getAuthorities()
                            .iterator()
                            .next()
                            .getAuthority();

            // USER can access only their own monthly report
            if (role.equals("ROLE_USER")) {

                Long loggedInUserId =
                        (Long) authentication.getDetails();

                if (!loggedInUserId.equals(userId)) {

                    return ResponseEntity
                            .status(HttpStatus.FORBIDDEN)
                            .body(Map.of(
                                    "error",
                                    "You can access only your own report"
                            ));
                }
            }

            String authorizationHeader =
                    request.getHeader("Authorization");

            Report report =
                    reportService.generateMonthlyReport(
                            userId,
                            year,
                            month,
                            authorizationHeader
                    );

            return ResponseEntity.ok(report);

        } catch (RuntimeException e) {

            return ResponseEntity
                    .badRequest()
                    .body(Map.of(
                            "error",
                            e.getMessage()
                    ));
        }
    }
 // Generate category-wise report
    @GetMapping("/user/{userId}/category")
    public ResponseEntity<?> generateCategoryReport(
            @PathVariable Long userId,
            HttpServletRequest request,
            org.springframework.security.core.Authentication authentication) {

        try {

            String role =
                    authentication.getAuthorities()
                            .iterator()
                            .next()
                            .getAuthority();

            // USER can access only their own category report
            if (role.equals("ROLE_USER")) {

                Long loggedInUserId =
                        (Long) authentication.getDetails();

                if (!loggedInUserId.equals(userId)) {

                    return ResponseEntity
                            .status(HttpStatus.FORBIDDEN)
                            .body(Map.of(
                                    "error",
                                    "You can access only your own report"
                            ));
                }
            }

            String authorizationHeader =
                    request.getHeader("Authorization");

            Map<Long, Double> result =
                    reportService.generateCategoryReport(
                            userId,
                            authorizationHeader
                    );

            return ResponseEntity.ok(result);

        } catch (RuntimeException e) {

            return ResponseEntity
                    .badRequest()
                    .body(Map.of(
                            "error",
                            e.getMessage()
                    ));
        }
    }
 // Generate summary report
    @GetMapping("/user/{userId}/summary")
    public ResponseEntity<?> generateSummaryReport(
            @PathVariable Long userId,
            HttpServletRequest request,
            org.springframework.security.core.Authentication authentication) {

        try {

            String role =
                    authentication.getAuthorities()
                            .iterator()
                            .next()
                            .getAuthority();

            // USER can access only their own summary
            if (role.equals("ROLE_USER")) {

                Long loggedInUserId =
                        (Long) authentication.getDetails();

                if (!loggedInUserId.equals(userId)) {

                    return ResponseEntity
                            .status(HttpStatus.FORBIDDEN)
                            .body(Map.of(
                                    "error",
                                    "You can access only your own report"
                            ));
                }
            }

            String authorizationHeader =
                    request.getHeader("Authorization");

            Map<String, Object> summary =
                    reportService.generateSummaryReport(
                            userId,
                            authorizationHeader
                    );

            return ResponseEntity.ok(summary);

        } catch (RuntimeException e) {

            return ResponseEntity
                    .badRequest()
                    .body(Map.of(
                            "error",
                            e.getMessage()
                    ));
        }
    }
 // Generate budget status
    @GetMapping("/user/{userId}/budget")
    public ResponseEntity<?> generateBudgetReport(
            @PathVariable Long userId,
            HttpServletRequest request,
            org.springframework.security.core.Authentication authentication) {

        try {

            String role =
                    authentication.getAuthorities()
                            .iterator()
                            .next()
                            .getAuthority();

            // USER can access only their own budget
            if (role.equals("ROLE_USER")) {

                Long loggedInUserId =
                        (Long) authentication.getDetails();

                if (!loggedInUserId.equals(userId)) {

                    return ResponseEntity
                            .status(HttpStatus.FORBIDDEN)
                            .body(Map.of(
                                    "error",
                                    "You can access only your own budget"
                            ));
                }
            }

            String authorizationHeader =
                    request.getHeader("Authorization");

            Map<String, Object> result =
                    reportService.generateBudgetReport(
                            userId,
                            authorizationHeader
                    );

            return ResponseEntity.ok(result);

        } catch (RuntimeException e) {

            return ResponseEntity
                    .badRequest()
                    .body(Map.of(
                            "error",
                            e.getMessage()
                    ));
        }
    }
}