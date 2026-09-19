package soa.repo;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import soa.model.Expense;

public interface ExpenseRepo extends JpaRepository<Expense, Long> {

    List<Expense> findByUserId(Long userId);

    List<Expense> findByUserIdAndDate(
            Long userId,
            LocalDate date
    );

    List<Expense> findByUserIdAndCategoryId(
            Long userId,
            Long categoryId
    );
}