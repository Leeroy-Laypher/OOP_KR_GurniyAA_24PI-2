package org.example.view;

import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.DialogPane;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.scene.shape.Polygon;
import javafx.stage.StageStyle;

import java.util.Optional;

public class DialogUtils {

    public static void showError(String title, String header, String content) {
        showCustomDialog(title, header, content, true, false);
    }

    public static void showWarning(String title, String header, String content) {
        showCustomDialog(title, header, content, false, false);
    }

    public static void showSuccess(String title, String header, String content) {
        showCustomDialog(title, header, content, false, true);
    }

    private static void showCustomDialog(String title, String header, String content, boolean isError, boolean isSuccess) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle(title);
        dialog.setHeaderText(null);
        dialog.initStyle(StageStyle.DECORATED);

        ButtonType okButtonType = new ButtonType("OK", ButtonType.OK.getButtonData());
        dialog.getDialogPane().getButtonTypes().add(okButtonType);

        Label iconLabel = new Label();

        if (isError) {
            Pane iconPane = new Pane();
            iconPane.setPrefSize(32, 32);

            Circle circle = new Circle(16, Color.web("#e74c3c"));
            circle.setStroke(Color.web("#c0392b"));
            circle.setStrokeWidth(2);
            circle.setCenterX(16);
            circle.setCenterY(16);

            Line line1 = new Line(8, 8, 24, 24);
            Line line2 = new Line(8, 24, 24, 8);
            line1.setStroke(Color.WHITE);
            line2.setStroke(Color.WHITE);
            line1.setStrokeWidth(3);
            line2.setStrokeWidth(3);

            iconPane.getChildren().addAll(circle, line1, line2);
            iconLabel.setGraphic(iconPane);
        } else if (isSuccess) {
            Pane iconPane = new Pane();
            iconPane.setPrefSize(32, 32);

            Circle circle = new Circle(16, Color.web("#2ecc71"));
            circle.setStroke(Color.web("#27ae60"));
            circle.setStrokeWidth(2);
            circle.setCenterX(16);
            circle.setCenterY(16);

            Polygon check = new Polygon();
            check.getPoints().addAll(
                    8.0, 16.0,
                    12.0, 20.0,
                    24.0, 8.0,
                    28.0, 12.0,
                    12.0, 28.0,
                    8.0, 24.0
            );
            check.setFill(Color.WHITE);
            check.setStroke(Color.WHITE);
            check.setStrokeWidth(2);

            iconPane.getChildren().addAll(circle, check);
            iconLabel.setGraphic(iconPane);
        } else {
            Pane iconPane = new Pane();
            iconPane.setPrefSize(32, 32);

            Circle circle = new Circle(16, Color.web("#f39c12"));
            circle.setStroke(Color.web("#d35400"));
            circle.setStrokeWidth(2);
            circle.setCenterX(16);
            circle.setCenterY(16);

            Label exclamation = new Label("!");
            exclamation.setStyle("-fx-font-size: 24px; -fx-text-fill: white; -fx-font-weight: bold;");
            exclamation.setLayoutX(12);
            exclamation.setLayoutY(4);

            iconPane.getChildren().addAll(circle, exclamation);
            iconLabel.setGraphic(iconPane);
        }

        Label headerLabel = new Label(header != null ? header : "");
        headerLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");

        TextArea textArea = new TextArea(content);
        textArea.setEditable(false);
        textArea.setWrapText(true);
        textArea.setMaxWidth(Double.MAX_VALUE);
        textArea.setMaxHeight(Double.MAX_VALUE);
        GridPane.setVgrow(textArea, Priority.ALWAYS);
        GridPane.setHgrow(textArea, Priority.ALWAYS);

        GridPane grid = new GridPane();
        grid.setHgap(15);
        grid.setVgap(10);
        grid.add(iconLabel, 0, 0, 1, 2);
        grid.add(headerLabel, 1, 0);
        grid.add(textArea, 1, 1);
        GridPane.setVgrow(textArea, Priority.ALWAYS);
        GridPane.setHgrow(textArea, Priority.ALWAYS);

        DialogPane dialogPane = dialog.getDialogPane();
        dialogPane.setContent(grid);
        dialogPane.setPrefSize(600, 350);
        dialogPane.getStylesheets().add(DialogUtils.class.getResource("/styles/dialog.css").toExternalForm());
        dialogPane.getStyleClass().add("dialog-pane");

        Optional<ButtonType> result = dialog.showAndWait();
    }
}