package com.expensetracker.expense;

import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ExpenseRepository extends JpaRepository<Expense, Long> {

    List<Expense> findByUserId(Long userId);

    List<Expense> findByUserIdAndDateBetween(Long userId, LocalDate startDate, LocalDate endDate);

    List<Expense> findByUserIdAndCategoryIgnoreCase(Long userId, String category);

    List<Expense> findByUserIdAndCategoryIgnoreCaseAndDateBetween(
            Long userId,
            String category,
            LocalDate startDate,
            LocalDate endDate
    );
}
