package org.example.view;

import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.stage.StageStyle;
import org.example.model.User;
import org.example.service.AuthService;

public class LoginDialog {

    public static User showLoginDialog() {
        while (true) {
            Dialog<ButtonType> dialog = new Dialog<>();
            dialog.setTitle("Вход в систему");
            dialog.setHeaderText("Введите логин и пароль");
            dialog.initStyle(StageStyle.DECORATED);

            ButtonType loginButtonType = new ButtonType("Войти", ButtonType.OK.getButtonData());
            dialog.getDialogPane().getButtonTypes().addAll(loginButtonType, ButtonType.CANCEL);

            GridPane grid = new GridPane();
            grid.setHgap(10);
            grid.setVgap(10);
            grid.setPadding(new Insets(20, 150, 10, 10));

            TextField usernameField = new TextField();
            usernameField.setPromptText("Логин");
            PasswordField passwordField = new PasswordField();
            passwordField.setPromptText("Пароль");

            grid.add(new Label("Логин:"), 0, 0);
            grid.add(usernameField, 1, 0);
            grid.add(new Label("Пароль:"), 0, 1);
            grid.add(passwordField, 1, 1);

            dialog.getDialogPane().setContent(grid);

            passwordField.setOnAction(e -> {
                dialog.setResult(loginButtonType);
            });

            ButtonType result = dialog.showAndWait().orElse(ButtonType.CANCEL);

            if (result == ButtonType.CANCEL) {
                return null;
            }

            String login = usernameField.getText().trim();
            String password = passwordField.getText();

            if (login.isEmpty() || password.isEmpty()) {
                DialogUtils.showWarning("Ошибка входа", null, "Логин и пароль не могут быть пустыми.");
                continue;
            }

            User user = AuthService.authenticate(login, password);
            if (user != null) {
                return user;
            } else {
                DialogUtils.showWarning("Ошибка входа", null, "Неверный логин или пароль. Попробуйте снова.");
            }
        }
    }
}