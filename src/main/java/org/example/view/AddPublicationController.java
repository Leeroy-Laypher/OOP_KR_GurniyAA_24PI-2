package org.example.view;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import org.example.model.*;
import org.example.service.PublicationService;

import java.time.Year;

public class AddPublicationController {
    @FXML
    private ComboBox<String> typeBox;
    @FXML
    private TextField titleField;
    @FXML
    private TextField authorNameField;
    @FXML
    private TextField authorAffField;
    @FXML
    private TextField yearField;
    @FXML
    private TextField citationField;

    // Journal
    @FXML
    private TextField journalNameField;
    @FXML
    private TextField volumeField;
    @FXML
    private TextField issueField;

    // Conference
    @FXML
    private TextField confNameField;
    @FXML
    private TextField confLocationField;

    // Book
    @FXML
    private TextField bookTitleField;
    @FXML
    private TextField editorsField;
    @FXML
    private TextField publisherField;

    @FXML
    private VBox journalPane;
    @FXML
    private VBox conferencePane;
    @FXML
    private VBox bookPane;
    @FXML
    private Label formTitleLabel;

    private PublicationService service;
    private Runnable onComplete;
    private Publication editingPub;

    public AddPublicationController() {}

    public AddPublicationController(VBox bookPane) {
        this.bookPane = bookPane;
    }

    public void setServiceAndCallback(PublicationService service, Runnable onComplete) {
        this.service = service;
        this.onComplete = onComplete;
        typeBox.getItems().addAll("Статья в журнале", "Доклад конференции", "Глава книги");
        typeBox.setValue("Статья в журнале");
        typeBox.setOnAction(e -> updateVisibility());
        updateVisibility();

        if (formTitleLabel != null) {
            formTitleLabel.setText("Добавить новую публикацию");
        }
    }

    public void setEditingPublication(Publication pub) {
        this.editingPub = pub;
        populateFields(pub);
        if (formTitleLabel != null) {
            formTitleLabel.setText("Редактировать публикацию");
        }
    }

    private void populateFields(Publication pub) {
        titleField.setText(pub.getTitle());
        authorNameField.setText(pub.getAuthor().getName());
        authorAffField.setText(pub.getAuthor().getAffiliation());
        yearField.setText(String.valueOf(pub.getYear().getValue()));
        citationField.setText(String.valueOf(pub.getCitationCount()));

        if (pub instanceof JournalArticle) {
            typeBox.setValue("Статья в журнале");
            JournalArticle ja = (JournalArticle) pub;
            journalNameField.setText(ja.getJournalName());
            volumeField.setText(String.valueOf(ja.getVolume()));
            issueField.setText(String.valueOf(ja.getIssue()));
        } else if (pub instanceof ConferencePaper) {
            typeBox.setValue("Доклад конференции");
            ConferencePaper cp = (ConferencePaper) pub;
            confNameField.setText(cp.getConferenceName());
            confLocationField.setText(cp.getLocation());
        } else if (pub instanceof BookChapter) {
            typeBox.setValue("Глава книги");
            BookChapter bc = (BookChapter) pub;
            bookTitleField.setText(bc.getBookTitle());
            editorsField.setText(bc.getEditors());
            publisherField.setText(bc.getPublisher());
        }

        updateVisibility();
    }

    @FXML
    private void handleSave() {
        try {
            String title = titleField.getText().trim();
            String authorName = authorNameField.getText().trim();
            String affiliation = authorAffField.getText().trim();
            String yearStr = yearField.getText().trim();
            String citationStr = citationField.getText().trim();

            if (authorName.matches(".*\\d.*")) {
                throw new IllegalArgumentException("Имя автора не может содержать цифры: '" + authorName + "'");
            }

            if (yearStr.isEmpty()) {
                throw new IllegalArgumentException("Поле 'Год' не может быть пустым.");
            }

            int year = Integer.parseInt(yearStr);
            if (year < 1900 || year > 2025) {
                throw new IllegalArgumentException("Год должен быть в диапазоне 1900–2025.");
            }

            int citations = 0;
            if (!citationStr.isEmpty()) {
                citations = Integer.parseInt(citationStr);
            }

            Author author = new Author(authorName, affiliation);

            Publication pub = null;
            String type = typeBox.getValue();

            if ("Статья в журнале".equals(type)) {
                String journal = journalNameField.getText().trim();
                int vol = volumeField.getText().isEmpty() ? 0 : Integer.parseInt(volumeField.getText().trim());
                int iss = issueField.getText().isEmpty() ? 0 : Integer.parseInt(issueField.getText().trim());
                pub = new JournalArticle(title, author, Year.of(year), citations, journal, vol, iss);
            } else if ("Доклад конференции".equals(type)) {
                String conf = confNameField.getText().trim();
                String loc = confLocationField.getText().trim();
                pub = new ConferencePaper(title, author, Year.of(year), citations, conf, loc);
            } else if ("Глава книги".equals(type)) {
                String book = bookTitleField.getText().trim();
                String eds = editorsField.getText().trim();
                String publ = publisherField.getText().trim();
                pub = new BookChapter(title, author, Year.of(year), citations, book, eds, publ);
            }

            if (pub != null) {
                if (editingPub != null) {
                    service.removePublication(editingPub);
                }
                service.addPublication(pub);
                onComplete.run();
                ViewUtils.closeCurrentWindow(titleField);
            }
        } catch (NumberFormatException e) {
            String message = e.getMessage();
            String fieldName = "";
            if (yearField.getText().trim().isEmpty()) {
                fieldName = "Год";
            } else if (volumeField.getText().trim().isEmpty()) {
                fieldName = "Том";
            } else if (issueField.getText().trim().isEmpty()) {
                fieldName = "Номер";
            } else if (citationField.getText().trim().isEmpty()) {
                fieldName = "Цитирования";
            }

            if (!fieldName.isEmpty()) {
                DialogUtils.showError(
                        "Ошибка ввода",
                        "Некорректное значение",
                        fieldName + " должен быть числом. Пустые поля или текст недопустимы."
                );
            } else {
                DialogUtils.showError(
                        "Ошибка ввода",
                        "Некорректный формат данных",
                        "Один из числовых параметров содержит некорректное значение (не число)."
                );
            }
        } catch (IllegalArgumentException e) {
            DialogUtils.showWarning("Предупреждение", "Недопустимые данные", e.getMessage());
        } catch (Exception e) {
            DialogUtils.showError("Ошибка", "Произошла ошибка", e.getMessage());
        }
    }

    @FXML
    private void handleCancel() {
        ViewUtils.closeCurrentWindow(titleField);
    }

    private void updateVisibility() {
        String type = typeBox.getValue();
        journalPane.setVisible("Статья в журнале".equals(type));
        conferencePane.setVisible("Доклад конференции".equals(type));
        bookPane.setVisible("Глава книги".equals(type));
    }
}