package com.expensetracker.expense;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.expensetracker.expense.dto.ExpenseRequest;
import com.expensetracker.expense.dto.ExpenseResponse;
import com.expensetracker.user.User;
import com.expensetracker.user.UserRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

public class ExpenseServiceTest {

    @Mock
    private ExpenseRepository expenseRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private ExpenseService expenseService;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void createExpenseSavesAndReturnsResponse() {
        Long userId = 1L;
        User user = new User();
        user.setId(userId);

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));

        ExpenseRequest request = new ExpenseRequest();
        request.setAmount(new BigDecimal("10.50"));
        request.setCategory("Food");
        request.setDescription("Lunch");
        request.setDate(LocalDate.now());

        Expense expense = new Expense();
        expense.setId(1L);
        expense.setUser(user);
        expense.setAmount(request.getAmount());
        expense.setCategory(request.getCategory());
        expense.setDescription(request.getDescription());
        expense.setDate(request.getDate());
        expense.setCreatedAt(LocalDateTime.now());
        expense.setUpdatedAt(LocalDateTime.now());

        when(expenseRepository.save(any(Expense.class))).thenReturn(expense);

        ExpenseResponse response = expenseService.createExpense(userId, request);

        assertEquals(expense.getId(), response.getId());
        assertEquals(expense.getAmount(), response.getAmount());
        verify(expenseRepository).save(any(Expense.class));
    }

    @Test
    void getExpenseThrowsWhenUserDoesNotOwn() {
        Long userId = 1L;
        Long expenseId = 2L;

        User owner = new User();
        owner.setId(3L);

        Expense expense = new Expense();
        expense.setId(expenseId);
        expense.setUser(owner);

        when(expenseRepository.findById(expenseId)).thenReturn(Optional.of(expense));

        assertThrows(IllegalArgumentException.class, () -> expenseService.getExpense(userId, expenseId));
    }

    @Test
    void getExpensesFiltersByCategoryAndDate() {
        Long userId = 1L;
        LocalDate startDate = LocalDate.of(2026, 1, 1);
        LocalDate endDate = LocalDate.of(2026, 1, 31);
        String category = "Food";

        when(expenseRepository.findByUserIdAndCategoryIgnoreCaseAndDateBetween(
                userId,
                category,
                startDate,
                endDate
        )).thenReturn(Collections.emptyList());

        expenseService.getExpenses(userId, startDate, endDate, category);

        verify(expenseRepository).findByUserIdAndCategoryIgnoreCaseAndDateBetween(userId, category, startDate, endDate);
    }
}
