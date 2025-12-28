package org.example.view;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import org.example.MainApp;
import org.example.model.Author;
import org.example.model.Publication;
import org.example.model.User;
import org.example.service.AnalyticsService;
import org.example.service.FileImportService;
import org.example.service.PublicationService;
import org.example.service.StorageService;

import java.io.IOException;
import java.time.Year;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class MainController {
    @FXML private TableView<Publication> publicationsTable;
    @FXML private TableColumn<Publication, String> titleCol;
    @FXML private TableColumn<Publication, String> authorCol;
    @FXML private TableColumn<Publication, String> yearCol;
    @FXML private TableColumn<Publication, String> typeCol;
    @FXML private TextField filterTitleField;
    @FXML private TextField filterAuthorField;
    @FXML private TextField filterYearField;
    @FXML private ComboBox<String> filterTypeBox;
    @FXML private VBox analyticsBox;
    @FXML private Label userLabel;
    @FXML private Button logoutButton;

    @FXML private Button handleAddPublicationButton;
    @FXML private Button handleEditSelectedButton;
    @FXML private Button handleDeleteSelectedButton;
    @FXML private Button importFromFileButton;

    private PublicationService publicationService;
    private StorageService storageService;
    private AnalyticsService analyticsService;
    private User currentUser;
    private Stage mainStage;

    public void setServices(PublicationService pubService, StorageService storage, AnalyticsService analytics) {
        this.publicationService = pubService;
        this.storageService = storage;
        this.analyticsService = analytics;
        initializeFilters();
        setupEditableColumns();
        refreshTable();
        updateAnalytics();
    }

    public void setCurrentUser(User user) {
        this.currentUser = user;
        userLabel.setText("Пользователь: " + user.username() + " (" + user.role().getDisplayName() + ")");
        applyRolePermissions();
    }

    public void setMainStage(Stage stage) {
        this.mainStage = stage;
    }

    private void applyRolePermissions() {
        boolean isEditor = currentUser.role() == User.Role.EDITOR;

        if (handleAddPublicationButton != null) handleAddPublicationButton.setVisible(isEditor);
        if (handleEditSelectedButton != null) handleEditSelectedButton.setVisible(isEditor);
        if (handleDeleteSelectedButton != null) handleDeleteSelectedButton.setVisible(isEditor);
        if (importFromFileButton != null) importFromFileButton.setVisible(isEditor);

        publicationsTable.setEditable(isEditor);
    }

    private void initializeFilters() {
        filterTypeBox.setItems(FXCollections.observableArrayList(
                "Все", "Статья в журнале", "Доклад конференции", "Глава книги"
        ));
        filterTypeBox.setValue("Все");

        filterTitleField.textProperty().addListener((obs, old, nev) -> refreshTable());
        filterAuthorField.textProperty().addListener((obs, old, nev) -> refreshTable());
        filterYearField.textProperty().addListener((obs, old, nev) -> refreshTable());
        filterTypeBox.setOnAction(e -> refreshTable());
    }

    private void setupEditableColumns() {
        titleCol.setCellFactory(column -> new TableCell<Publication, String>() {
            private final TextField textField = new TextField();

            {
                textField.setOnAction(event -> {
                    if (!textField.getText().trim().isEmpty()) {
                        Publication pub = getTableView().getItems().get(getIndex());
                        pub.setTitle(textField.getText());
                        saveChanges();
                    }
                    setGraphic(null);
                    setText(textField.getText());
                });
                textField.focusedProperty().addListener((obs, wasFocused, isNowFocused) -> {
                    if (!isNowFocused) {
                        cancelEdit();
                        setGraphic(null);
                        setText(textField.getText());
                    }
                });
            }

            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    if (isEditing()) {
                        textField.setText(item);
                        setGraphic(textField);
                        setText(null);
                    } else {
                        setText(item);
                        setGraphic(null);
                    }
                }
            }
        });

        authorCol.setCellFactory(column -> new TableCell<Publication, String>() {
            private final TextField textField = new TextField();

            {
                textField.setOnAction(event -> applyAuthorEdit());
                textField.focusedProperty().addListener((obs, wasFocused, isNowFocused) -> {
                    if (!isNowFocused) {
                        applyAuthorEdit();
                    }
                });
            }

            private void applyAuthorEdit() {
                String newValue = textField.getText();
                if (newValue != null && !newValue.trim().isEmpty()) {
                    if (newValue.matches(".*\\d.*")) {
                        DialogUtils.showWarning("Ошибка", "Недопустимое имя автора", "Имя автора не может содержать цифры.");
                        return;
                    }
                    Publication pub = getTableView().getItems().get(getIndex());
                    pub.getAuthor().setName(newValue);
                    saveChanges();
                }
                setGraphic(null);
                setText(newValue);
            }

            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    if (isEditing()) {
                        textField.setText(item);
                        setGraphic(textField);
                        setText(null);
                    } else {
                        setText(item);
                        setGraphic(null);
                    }
                }
            }
        });

        yearCol.setCellFactory(column -> new TableCell<Publication, String>() {
            private final TextField textField = new TextField();

            {
                textField.setOnAction(event -> applyYearEdit());
                textField.focusedProperty().addListener((obs, wasFocused, isNowFocused) -> {
                    if (!isNowFocused) {
                        applyYearEdit();
                    }
                });
            }

            private void applyYearEdit() {
                String text = textField.getText().trim();
                if (text.isEmpty()) {
                    DialogUtils.showWarning("Ошибка", "Недопустимый год", "Год не может быть пустым.");
                    return;
                }
                try {
                    int year = Integer.parseInt(text);
                    if (year < 1900 || year > 2025) {
                        DialogUtils.showWarning("Ошибка", "Недопустимый год", "Год должен быть в диапазоне 1900–2025.");
                        return;
                    }
                    Publication pub = getTableView().getItems().get(getIndex());
                    pub.setYear(Year.of(year));
                    saveChanges();
                } catch (NumberFormatException e) {
                    DialogUtils.showWarning("Ошибка", "Недопустимый год", "Год должен быть числом.");
                }
                setGraphic(null);
                setText(textField.getText());
            }

            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    if (isEditing()) {
                        textField.setText(item);
                        setGraphic(textField);
                        setText(null);
                    } else {
                        setText(item);
                        setGraphic(null);
                    }
                }
            }
        });

        typeCol.setCellFactory(column -> new TableCell<Publication, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item);
                }
            }
        });
    }

    private void refreshTable() {
        String title = filterTitleField.getText().trim();
        String author = filterAuthorField.getText().trim();
        String yearStr = filterYearField.getText().trim();
        String selectedType = filterTypeBox.getValue();

        // Получаем публикации с применением всех фильтров через сервис
        List<Publication> filtered = applyAllFilters(title, author, yearStr, selectedType);

        publicationsTable.setItems(FXCollections.observableList(filtered));
    }

    private List<Publication> applyAllFilters(String title, String author, String yearStr, String selectedType) {
        List<Publication> result = publicationService.getAllPublications();

        // Фильтрация по заголовку (если не пусто)
        if (!title.isEmpty()) {
            result = filterByTitle(result, title);
        }

        // Фильтрация по автору
        if (!author.isEmpty()) {
            result = filterIntersection(result, publicationService.filterByAuthor(author));
        }

        // Фильтрация по году
        if (!yearStr.isEmpty()) {
            try {
                int year = Integer.parseInt(yearStr);
                result = filterIntersection(result, publicationService.filterByYear(year));
            } catch (NumberFormatException ignored) {
                // Оставляем текущий результат если год некорректный
            }
        }

        // Фильтрация по типу
        if (selectedType != null && !"Все".equals(selectedType)) {
            result = filterIntersection(result, publicationService.filterByType(selectedType));
        }

        return result;
    }

    // Вспомогательный метод для фильтрации по заголовку
    private List<Publication> filterByTitle(List<Publication> publications, String title) {
        return publications.stream()
                .filter(p -> p.getTitle().toLowerCase().contains(title.toLowerCase()))
                .collect(Collectors.toList());
    }

    // Вспомогательный метод для пересечения двух списков
    private List<Publication> filterIntersection(List<Publication> list1, List<Publication> list2) {
        return list1.stream()
                .filter(list2::contains)
                .collect(Collectors.toList());
    }

    @FXML
    private void handleAddPublication() {
        ViewUtils.openAddPublicationDialog(publicationService, this::refreshTableAndSave);
    }

    @FXML
    private void handleDeleteSelected() {
        Publication selected = publicationsTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            publicationService.removePublication(selected);
            refreshTableAndSave();
            publicationsTable.refresh(); // Обновляем визуализацию
            publicationsTable.requestFocus(); // ← Передаём фокус обратно таблице
            publicationsTable.getSelectionModel().clearSelection(); // ← Снимаем выделение
        }
    }

    @FXML
    private void handleEditSelected() {
        Publication selected = publicationsTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            ViewUtils.openAddPublicationDialogForEdit(publicationService, selected, this::refreshTableAndSave);
        }
    }

    @FXML
    private void handleSaveToFile() {
        try {
            storageService.savePublications(publicationService.getAllPublications());
            DialogUtils.showSuccess("Успех", null, "Данные успешно сохранены в файл 'publications.json'");
        } catch (IOException e) {
            DialogUtils.showError("Ошибка", "Не удалось сохранить файл", e.getMessage());
        }
    }

    @FXML
    private void handleImportFromFile() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Выберите файл с публикациями");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Текстовые файлы", "*.txt"));

        Stage stage = (Stage) publicationsTable.getScene().getWindow();
        java.io.File selectedFile = fileChooser.showOpenDialog(stage);

        if (selectedFile != null) {
            try {
                List<Publication> imported = FileImportService.importPublicationsFromFile(selectedFile.toPath());
                for (Publication pub : imported) {
                    publicationService.addPublication(pub);
                }
                DialogUtils.showSuccess("Успех", null, "Успешно импортировано " + imported.size() + " публикаций.");
                refreshTableAndSave();
            } catch (Exception e) {
                DialogUtils.showError("Ошибка импорта", "Не удалось импортировать файл", e.getMessage());
            }
        }
    }

    @FXML
    private void handleLogout() {
        if (mainStage != null) {
            mainStage.close();
        }

        User newUser = LoginDialog.showLoginDialog();
        if (newUser == null) {
            System.exit(0);
        } else {
            try {
                FXMLLoader loader = new FXMLLoader(MainApp.class.getResource("/main-view.fxml"));
                Scene scene = new Scene(loader.load(), 1400, 750); // ✅ Размер сцены

                MainController controller = loader.getController();
                controller.setServices(publicationService, storageService, new AnalyticsService());
                controller.setCurrentUser(newUser);

                Stage newStage = new Stage();
                newStage.setTitle("Система ведения научных публикаций");
                newStage.setScene(scene);
                newStage.setWidth(1400);
                newStage.setHeight(750);
                newStage.setResizable(true);
                newStage.show();

                controller.setMainStage(newStage);

            } catch (Exception e) {
                DialogUtils.showError("Ошибка", "Не удалось перезапустить приложение", e.getMessage());
            }
        }
    }

    private void saveChanges() {
        if (currentUser != null && currentUser.role() == User.Role.EDITOR) {
            try {
                storageService.savePublications(publicationService.getAllPublications());
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    private void refreshTableAndSave() {
        refreshTable();
        updateAnalytics();
        if (currentUser != null && currentUser.role() == User.Role.EDITOR) {
            try {
                storageService.savePublications(publicationService.getAllPublications());
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    private void updateAnalytics() {
        analyticsBox.getChildren().clear();

        Label title = new Label("Рейтинг авторов по взвешенной эффективности:");
        title.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");
        analyticsBox.getChildren().add(title);

        Map<Author, Double> ranking = analyticsService.rankAuthorsByImpact(
                publicationService.getAllPublications()
        );

        if (ranking.isEmpty()) {
            Label empty = new Label("Нет данных для анализа.");
            empty.setStyle("-fx-text-fill: #888;");
            analyticsBox.getChildren().add(empty);
            return;
        }

        Label description = new Label(
                "Взвешенная эффективность рассчитывается по формуле:\n" +
                        "Вес = (Тип публикации × Фактор свежести) + (Цитирования × 0.05)\n\n" +
                        "• Тип публикации: Журнал=3, Конференция=2, Глава книги=1\n" +
                        "• Фактор свежести: 1.0 (если год издания текущий), уменьшается на 0.1 за каждый год назад\n" +
                        "• Цитирования: каждая цитата добавляет 0.05 к весу"
        );
        description.setStyle("-fx-font-size: 12px; -fx-text-fill: #555; -fx-wrap-text: true; -fx-text-alignment: left;");
        analyticsBox.getChildren().add(description);

        List<Map.Entry<Author, Double>> sorted = ranking.entrySet().stream()
                .sorted(Map.Entry.<Author, Double>comparingByValue().reversed())
                .toList();

        for (int i = 0; i < sorted.size(); i++) {
            Map.Entry<Author, Double> entry = sorted.get(i);
            Author author = entry.getKey();
            double weight = entry.getValue();

            String aff = author.getAffiliation() != null ? author.getAffiliation() : "N/A";
            Label line = new Label(String.format("%s (%s): %.2f", author.getName(), aff, weight));

            String style;
            if (i == 0) {
                style = "-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #0066cc;";
            } else if (i == 1) {
                style = "-fx-font-size: 13px; -fx-text-fill: #009933;";
            } else {
                style = "-fx-font-size: 13px;";
            }
            line.setStyle(style);
            analyticsBox.getChildren().add(line);
        }
    }

    @FXML
    private void initialize() {
        titleCol.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(d.getValue().getTitle()));
        authorCol.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(
                d.getValue().getAuthor() != null ? d.getValue().getAuthor().getName() : "N/A"));
        yearCol.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(
                String.valueOf(d.getValue().getYear().getValue())));
        typeCol.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(d.getValue().getTypeName()));
    }
}