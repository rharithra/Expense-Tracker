package com.expensetracker.desktop;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class MainApp extends Application {

    private static final String LIGHT_STYLES = "/styles/app.css";
    private static final String DARK_STYLES = "/styles/app-dark.css";

    @Override
    public void start(Stage primaryStage) throws Exception {
        ThemeManager.load();
        FXMLLoader loader = new FXMLLoader(MainApp.class.getResource("/fxml/login.fxml"));
        Scene scene = new Scene(loader.load());
        applyStyles(scene);
        primaryStage.setTitle("Expense Tracker");
        primaryStage.setScene(scene);
        primaryStage.setResizable(true);
        primaryStage.show();
    }

    public static void applyStyles(Scene scene) {
        if (scene == null) {
            return;
        }
        String path = ThemeManager.getCurrentTheme() == ThemeManager.Theme.DARK ? DARK_STYLES : LIGHT_STYLES;
        if (MainApp.class.getResource(path) == null) {
            path = LIGHT_STYLES;
        }
        String css = MainApp.class.getResource(path).toExternalForm();
        scene.getStylesheets().clear();
        scene.getStylesheets().add(css);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
