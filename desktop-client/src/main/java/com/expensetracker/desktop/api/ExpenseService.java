package com.expensetracker.desktop.api;

import com.expensetracker.desktop.model.Expense;
import com.expensetracker.desktop.session.SessionManager;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class ExpenseService {

    private final ApiClient apiClient;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final DateTimeFormatter dateFormatter = DateTimeFormatter.ISO_LOCAL_DATE;

    public ExpenseService() {
        this.apiClient = new ApiClient("http://localhost:8081/api");
    }

    public List<Expense> getExpenses(LocalDate start, LocalDate end, String category) {
        try {
            StringBuilder path = new StringBuilder("/expenses");
            boolean hasParam = false;
            if (start != null) {
                path.append(hasParam ? "&" : "?");
                path.append("startDate=").append(dateFormatter.format(start));
                hasParam = true;
            }
            if (end != null) {
                path.append(hasParam ? "&" : "?");
                path.append("endDate=").append(dateFormatter.format(end));
                hasParam = true;
            }
            if (category != null && !category.isBlank()) {
                path.append(hasParam ? "&" : "?");
                path.append("category=").append(category);
            }
            String token = SessionManager.getToken();
            String responseBody = apiClient.get(path.toString(), token);
            return objectMapper.readValue(responseBody, new TypeReference<List<Expense>>() {
            });
        } catch (Exception ex) {
            throw new ApiException(ex.getMessage());
        }
    }

    public Expense createExpense(Expense expense) {
        try {
            String token = SessionManager.getToken();
            String body = objectMapper.writeValueAsString(expense);
            String responseBody = apiClient.post("/expenses", body, token);
            return objectMapper.readValue(responseBody, Expense.class);
        } catch (Exception ex) {
            throw new ApiException(ex.getMessage());
        }
    }

    public Expense updateExpense(Expense expense) {
        if (expense.getId() == null) {
            throw new ApiException("Expense id is required");
        }
        try {
            String token = SessionManager.getToken();
            String body = objectMapper.writeValueAsString(expense);
            String responseBody = apiClient.put("/expenses/" + expense.getId(), body, token);
            return objectMapper.readValue(responseBody, Expense.class);
        } catch (Exception ex) {
            throw new ApiException(ex.getMessage());
        }
    }

    public void deleteExpense(Long id) {
        if (id == null) {
            throw new ApiException("Expense id is required");
        }
        try {
            String token = SessionManager.getToken();
            apiClient.delete("/expenses/" + id, token);
        } catch (Exception ex) {
            throw new ApiException(ex.getMessage());
        }
    }
}
