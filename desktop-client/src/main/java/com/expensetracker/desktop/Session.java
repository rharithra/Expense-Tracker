package com.expensetracker.desktop;

public class Session {

    private String accessToken;
    private Long userId;
    private String email;
    private String name;

    public void setAuth(String accessToken, Long userId, String email, String name) {
        this.accessToken = accessToken;
        this.userId = userId;
        this.email = email;
        this.name = name;
    }

    public String getAccessToken() {
        return accessToken;
    }

    public Long getUserId() {
        return userId;
    }

    public String getEmail() {
        return email;
    }

    public String getName() {
        return name;
    }

    public boolean isAuthenticated() {
        return accessToken != null;
    }

    public void clear() {
        accessToken = null;
        userId = null;
        email = null;
        name = null;
    }
}

