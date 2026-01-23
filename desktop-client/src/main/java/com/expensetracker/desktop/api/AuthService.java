package com.expensetracker.desktop.api;

import com.expensetracker.desktop.model.AuthRequest;
import com.expensetracker.desktop.model.AuthResponse;
import com.expensetracker.desktop.session.SessionManager;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.HashMap;
import java.util.Map;

public class AuthService {

    private final ApiClient apiClient;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public AuthService() {
        this.apiClient = new ApiClient("http://localhost:8081/api");
    }

    public void login(String email, String password) {
        try {
            AuthRequest request = new AuthRequest(email, password);
            String body = objectMapper.writeValueAsString(request);
            String responseBody = apiClient.post("/auth/login", body, null);
            AuthResponse response = objectMapper.readValue(responseBody, AuthResponse.class);
            String token = response.getToken();
            if (token == null || token.isBlank()) {
                throw new ApiException("Missing token in response");
            }
            SessionManager.setToken(token);
        } catch (ApiException e) {
            throw e;
        } catch (Exception ex) {
            throw new ApiException("Login failed: " + (ex.getMessage() != null ? ex.getMessage() : ex.getClass().getSimpleName()));
        }
    }

    public void register(String name, String email, String password) {
        try {
            Map<String, String> payload = new HashMap<>();
            payload.put("name", name);
            payload.put("email", email);
            payload.put("password", password);
            String body = objectMapper.writeValueAsString(payload);
            apiClient.post("/auth/register", body, null);
        } catch (ApiException e) {
            throw e;
        } catch (Exception ex) {
            throw new ApiException("Register failed: " + (ex.getMessage() != null ? ex.getMessage() : ex.getClass().getSimpleName()));
        }
    }
}
