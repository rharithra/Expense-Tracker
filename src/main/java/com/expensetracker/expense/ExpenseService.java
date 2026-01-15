package com.expensetracker.expense;

import com.expensetracker.expense.dto.ExpenseRequest;
import com.expensetracker.expense.dto.ExpenseResponse;
import com.expensetracker.user.User;
import com.expensetracker.user.UserRepository;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ExpenseService {

    private final ExpenseRepository expenseRepository;
    private final UserRepository userRepository;

    public ExpenseService(ExpenseRepository expenseRepository, UserRepository userRepository) {
        this.expenseRepository = expenseRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public ExpenseResponse createExpense(Long userId, ExpenseRequest request) {
        User user = userRepository.findById(userId).orElseThrow();
        Expense expense = new Expense();
        expense.setUser(user);
        expense.setAmount(request.getAmount());
        expense.setCategory(request.getCategory());
        expense.setDescription(request.getDescription());
        expense.setDate(request.getDate());
        expense.setCreatedAt(LocalDateTime.now());
        expense.setUpdatedAt(LocalDateTime.now());
        Expense saved = expenseRepository.save(expense);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<ExpenseResponse> getExpenses(Long userId, LocalDate startDate, LocalDate endDate, String category) {
        List<Expense> expenses;
        boolean hasDateRange = startDate != null && endDate != null;
        boolean hasCategory = category != null && !category.isBlank();

        if (hasCategory && hasDateRange) {
            expenses = expenseRepository.findByUserIdAndCategoryIgnoreCaseAndDateBetween(
                    userId,
                    category,
                    startDate,
                    endDate
            );
        } else if (hasCategory) {
            expenses = expenseRepository.findByUserIdAndCategoryIgnoreCase(userId, category);
        } else if (hasDateRange) {
            expenses = expenseRepository.findByUserIdAndDateBetween(userId, startDate, endDate);
        } else {
            expenses = expenseRepository.findByUserId(userId);
        }
        return expenses.stream().map(this::toResponse).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public ExpenseResponse getExpense(Long userId, Long expenseId) {
        Expense expense = expenseRepository.findById(expenseId).orElseThrow();
        if (!expense.getUser().getId().equals(userId)) {
            throw new IllegalArgumentException("Access denied");
        }
        return toResponse(expense);
    }

    @Transactional
    public ExpenseResponse updateExpense(Long userId, Long expenseId, ExpenseRequest request) {
        Expense expense = expenseRepository.findById(expenseId).orElseThrow();
        if (!expense.getUser().getId().equals(userId)) {
            throw new IllegalArgumentException("Access denied");
        }
        expense.setAmount(request.getAmount());
        expense.setCategory(request.getCategory());
        expense.setDescription(request.getDescription());
        expense.setDate(request.getDate());
        expense.setUpdatedAt(LocalDateTime.now());
        Expense saved = expenseRepository.save(expense);
        return toResponse(saved);
    }

    @Transactional
    public void deleteExpense(Long userId, Long expenseId) {
        Expense expense = expenseRepository.findById(expenseId).orElseThrow();
        if (!expense.getUser().getId().equals(userId)) {
            throw new IllegalArgumentException("Access denied");
        }
        expenseRepository.delete(expense);
    }

    private ExpenseResponse toResponse(Expense expense) {
        ExpenseResponse response = new ExpenseResponse();
        response.setId(expense.getId());
        response.setAmount(expense.getAmount());
        response.setCategory(expense.getCategory());
        response.setDescription(expense.getDescription());
        response.setDate(expense.getDate());
        response.setCreatedAt(expense.getCreatedAt());
        response.setUpdatedAt(expense.getUpdatedAt());
        return response;
    }
}
