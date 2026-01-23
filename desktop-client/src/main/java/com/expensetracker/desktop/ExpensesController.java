package com.expensetracker.desktop;

import com.expensetracker.desktop.api.ApiException;
import com.expensetracker.desktop.api.ExpenseService;
import com.expensetracker.desktop.model.Expense;
import com.expensetracker.desktop.session.SessionManager;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.BorderPane;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import com.lowagie.text.Document;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class ExpensesController {

    @FXML
    private BorderPane root;

    @FXML
    private TableView<Expense> expensesTable;

    @FXML
    private TableColumn<Expense, Long> idColumn;

    @FXML
    private TableColumn<Expense, String> dateColumn;

    @FXML
    private TableColumn<Expense, String> categoryColumn;

    @FXML
    private TableColumn<Expense, Double> amountColumn;

    @FXML
    private TableColumn<Expense, String> descriptionColumn;

    @FXML
    private DatePicker startDatePicker;

    @FXML
    private DatePicker endDatePicker;

    @FXML
    private ComboBox<String> categoryFilter;

    @FXML
    private TextField amountField;

    @FXML
    private ComboBox<String> categoryField;

    @FXML
    private DatePicker dateField;

    @FXML
    private TextArea descriptionField;

    @FXML
    private Label statusLabel;

    @FXML
    private Button addButton;

    @FXML
    private Button updateButton;

    @FXML
    private Button deleteButton;

    @FXML
    private Button filterButton;

    @FXML
    private Button resetFilterButton;

    @FXML
    private Button logoutButton;

    @FXML
    private Button exportPdfButton;

    @FXML
    private Button toggleThemeButton;

    @FXML
    private PieChart categoryChart;

    @FXML
    private LineChart<String, Number> trendChart;

    @FXML
    private TextField searchField;

    private final ExpenseService expenseService = new ExpenseService();
    private final ObservableList<Expense> allExpenses = FXCollections.observableArrayList();
    private final DateTimeFormatter monthFormatter = DateTimeFormatter.ofPattern("yyyy-MM");

    @FXML
    private void initialize() {
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        dateColumn.setCellValueFactory(new PropertyValueFactory<>("date"));
        categoryColumn.setCellValueFactory(new PropertyValueFactory<>("category"));
        amountColumn.setCellValueFactory(new PropertyValueFactory<>("amount"));
        descriptionColumn.setCellValueFactory(new PropertyValueFactory<>("description"));

        expensesTable.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                fillForm(newSelection);
            }
        });

        ObservableList<String> categories = FXCollections.observableArrayList(
                "Food",
                "Rent",
                "Transport",
                "Shopping",
                "Utilities",
                "Entertainment",
                "Other"
        );
        categoryFilter.setItems(categories);
        categoryField.setItems(categories);
        categoryField.setEditable(true);

        if (searchField != null) {
            searchField.textProperty().addListener((obs, oldValue, newValue) -> applySearchFilter());
        }

        statusLabel.setText("");
        loadExpenses(null, null, null);
    }

    @FXML
    private void handleAdd(ActionEvent event) {
        try {
            Expense expense = buildExpenseFromForm(null);
            Expense created = expenseService.createExpense(expense);
            loadExpenses(null, null, null);
            expensesTable.getSelectionModel().select(created);
            statusLabel.setText("Expense created");
        } catch (ApiException e) {
            statusLabel.setText(e.getMessage());
        }
    }

    @FXML
    private void handleUpdate(ActionEvent event) {
        Expense selected = expensesTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            statusLabel.setText("Select an expense to update");
            return;
        }
        try {
            Expense updatedExpense = buildExpenseFromForm(selected.getId());
            Expense updated = expenseService.updateExpense(updatedExpense);
            loadExpenses(null, null, null);
            expensesTable.getSelectionModel().select(updated);
            statusLabel.setText("Expense updated");
        } catch (ApiException e) {
            statusLabel.setText(e.getMessage());
        }
    }

    @FXML
    private void handleDelete(ActionEvent event) {
        Expense selected = expensesTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            statusLabel.setText("Select an expense to delete");
            return;
        }
        try {
            expenseService.deleteExpense(selected.getId());
            loadExpenses(null, null, null);
            clearForm();
            statusLabel.setText("Expense deleted");
        } catch (ApiException e) {
            statusLabel.setText(e.getMessage());
        }
    }

    @FXML
    private void handleFilter(ActionEvent event) {
        LocalDate start = startDatePicker.getValue();
        LocalDate end = endDatePicker.getValue();
        String category = categoryFilter.getValue();
        loadExpenses(start, end, category);
    }

    @FXML
    private void handleResetFilter(ActionEvent event) {
        startDatePicker.setValue(null);
        endDatePicker.setValue(null);
        categoryFilter.setValue(null);
        if (searchField != null) {
            searchField.clear();
        }
        loadExpenses(null, null, null);
    }

    @FXML
    private void handleExportPdf(ActionEvent event) {
        try {
            FileChooser chooser = new FileChooser();
            chooser.setTitle("Export Expenses to PDF");
            chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("PDF Files", "*.pdf"));
            File file = chooser.showSaveDialog(root.getScene().getWindow());
            if (file == null) {
                return;
            }
            exportTableToPdf(file);
            statusLabel.getStyleClass().remove("status-label-error");
            if (!statusLabel.getStyleClass().contains("status-label-success")) {
                statusLabel.getStyleClass().add("status-label-success");
            }
            statusLabel.setText("Exported to " + file.getName());
        } catch (Exception e) {
            statusLabel.getStyleClass().remove("status-label-success");
            if (!statusLabel.getStyleClass().contains("status-label-error")) {
                statusLabel.getStyleClass().add("status-label-error");
            }
            statusLabel.setText("Export failed");
        }
    }

    @FXML
    private void handleToggleTheme(ActionEvent event) {
        ThemeManager.Theme theme = ThemeManager.getCurrentTheme() == ThemeManager.Theme.DARK
                ? ThemeManager.Theme.LIGHT
                : ThemeManager.Theme.DARK;
        ThemeManager.setCurrentTheme(theme);
        MainApp.applyStyles(root.getScene());
    }

    @FXML
    private void handleLogout(ActionEvent event) {
        SessionManager.clear();
        try {
            Stage stage = (Stage) root.getScene().getWindow();
            FXMLLoader loader = new FXMLLoader(MainApp.class.getResource("/fxml/login.fxml"));
            Scene scene = new Scene(loader.load());
            MainApp.applyStyles(scene);
            stage.setScene(scene);
            stage.centerOnScreen();
        } catch (Exception e) {
            statusLabel.setText("Unable to load login screen");
        }
    }

    private void exportTableToPdf(File file) throws Exception {
        Document document = new Document();
        try (OutputStream out = new FileOutputStream(file)) {
            PdfWriter.getInstance(document, out);
            document.open();
            document.add(new Paragraph("Expenses Report"));
            document.add(new Paragraph(" "));
            PdfPTable table = new PdfPTable(4);
            table.addCell("Date");
            table.addCell("Category");
            table.addCell("Amount");
            table.addCell("Description");
            for (Expense expense : expensesTable.getItems()) {
                String date = expense.getDate() != null ? expense.getDate() : "";
                String category = expense.getCategory() != null ? expense.getCategory() : "";
                String amount = expense.getAmount() != null ? expense.getAmount().toString() : "";
                String description = expense.getDescription() != null ? expense.getDescription() : "";
                table.addCell(date);
                table.addCell(category);
                table.addCell(amount);
                table.addCell(description);
            }
            document.add(table);
        } finally {
            if (document.isOpen()) {
                document.close();
            }
        }
    }

    private void loadExpenses(LocalDate start, LocalDate end, String category) {
        try {
            List<Expense> expenses = expenseService.getExpenses(start, end, category);
            allExpenses.setAll(expenses);
            applySearchFilter();
            statusLabel.setText("");
        } catch (ApiException e) {
            statusLabel.setText(e.getMessage());
        }
    }

    private void applySearchFilter() {
        String query = searchField != null ? searchField.getText() : null;
        String q = query != null ? query.trim().toLowerCase() : "";
        List<Expense> filtered = allExpenses.stream()
                .filter(e -> {
                    if (q.isEmpty()) {
                        return true;
                    }
                    String category = e.getCategory() != null ? e.getCategory().toLowerCase() : "";
                    String description = e.getDescription() != null ? e.getDescription().toLowerCase() : "";
                    String amountText = e.getAmount() != null ? e.getAmount().toString() : "";
                    return category.contains(q) || description.contains(q) || amountText.contains(q);
                })
                .collect(Collectors.toList());
        expensesTable.setItems(FXCollections.observableArrayList(filtered));
        updateCharts();
    }

    private void updateCharts() {
        if (categoryChart != null) {
            Map<String, Double> byCategory = new HashMap<>();
            for (Expense expense : expensesTable.getItems()) {
                if (expense.getCategory() == null || expense.getAmount() == null) {
                    continue;
                }
                String key = expense.getCategory();
                double value = expense.getAmount();
                byCategory.merge(key, value, Double::sum);
            }
            ObservableList<PieChart.Data> data = FXCollections.observableArrayList();
            for (Map.Entry<String, Double> entry : byCategory.entrySet()) {
                data.add(new PieChart.Data(entry.getKey(), entry.getValue()));
            }
            categoryChart.setData(data);
        }

        if (trendChart != null) {
            trendChart.getData().clear();
            Map<String, Double> byMonth = new HashMap<>();
            for (Expense expense : expensesTable.getItems()) {
                if (expense.getDate() == null || expense.getAmount() == null) {
                    continue;
                }
                LocalDate date = LocalDate.parse(expense.getDate());
                String key = date.format(monthFormatter);
                double value = expense.getAmount();
                byMonth.merge(key, value, Double::sum);
            }
            XYChart.Series<String, Number> series = new XYChart.Series<>();
            byMonth.entrySet().stream()
                    .sorted(Comparator.comparing(Map.Entry::getKey))
                    .forEach(entry -> series.getData().add(new XYChart.Data<>(entry.getKey(), entry.getValue())));
            trendChart.getData().add(series);
        }
    }

    private void fillForm(Expense expense) {
        amountField.setText(expense.getAmount() != null ? expense.getAmount().toString() : "");
        categoryField.setValue(expense.getCategory() != null ? expense.getCategory() : "");
        descriptionField.setText(expense.getDescription() != null ? expense.getDescription() : "");
        if (expense.getDate() != null && !expense.getDate().isBlank()) {
            dateField.setValue(LocalDate.parse(expense.getDate()));
        } else {
            dateField.setValue(null);
        }
    }

    private void clearForm() {
        amountField.clear();
        categoryField.setValue(null);
        descriptionField.clear();
        dateField.setValue(null);
    }

    private Expense buildExpenseFromForm(Long id) {
        String amountText = amountField.getText();
        String category = categoryField.getValue();
        if ((category == null || category.isBlank()) && categoryField.getEditor() != null) {
            category = categoryField.getEditor().getText();
        }
        String description = descriptionField.getText();
        LocalDate date = dateField.getValue();

        if (amountText == null || amountText.isBlank()) {
            throw new ApiException("Amount is required");
        }
        if (category == null || category.isBlank()) {
            throw new ApiException("Category is required");
        }
        if (date == null) {
            throw new ApiException("Date is required");
        }
        Double amount;
        try {
            amount = Double.parseDouble(amountText);
        } catch (NumberFormatException e) {
            throw new ApiException("Amount must be a number");
        }

        Expense expense = new Expense();
        expense.setId(id);
        expense.setAmount(amount);
        expense.setCategory(category);
        expense.setDescription(description);
        expense.setDate(date.toString());
        return expense;
    }
}
