package com.expensetracker.desktop.session;

public class SessionManager {

    private static String token;

    public static String getToken() {
        return token;
    }

    public static void setToken(String value) {
        token = value;
    }

    public static void clear() {
        token = null;
    }
}

