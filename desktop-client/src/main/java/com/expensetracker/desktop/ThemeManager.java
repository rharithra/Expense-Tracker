package com.expensetracker.desktop;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Properties;

public class ThemeManager {

    public enum Theme {
        LIGHT,
        DARK
    }

    private static final String FILE_NAME = ".expense-tracker-desktop.properties";
    private static final String KEY_THEME = "theme";
    private static Theme currentTheme = Theme.LIGHT;

    public static void load() {
        Path path = getPath();
        if (!Files.exists(path)) {
            return;
        }
        Properties props = new Properties();
        try (InputStream in = Files.newInputStream(path)) {
            props.load(in);
            String value = props.getProperty(KEY_THEME);
            if ("DARK".equalsIgnoreCase(value)) {
                currentTheme = Theme.DARK;
            } else {
                currentTheme = Theme.LIGHT;
            }
        } catch (IOException ignored) {
        }
    }

    public static void save() {
        Path path = getPath();
        Properties props = new Properties();
        props.setProperty(KEY_THEME, currentTheme.name());
        try (OutputStream out = Files.newOutputStream(path)) {
            props.store(out, "Expense Tracker Desktop Settings");
        } catch (IOException ignored) {
        }
    }

    public static Theme getCurrentTheme() {
        return currentTheme;
    }

    public static void setCurrentTheme(Theme theme) {
        if (theme == null) {
            return;
        }
        currentTheme = theme;
        save();
    }

    private static Path getPath() {
        String home = System.getProperty("user.home");
        return Paths.get(home, FILE_NAME);
    }
}

