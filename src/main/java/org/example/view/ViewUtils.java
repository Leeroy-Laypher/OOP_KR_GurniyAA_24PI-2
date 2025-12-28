package org.example.view;

import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import org.example.model.Publication;
import org.example.service.PublicationService;

import java.io.IOException;

public class ViewUtils {

    public static void openAddPublicationDialog(PublicationService service, Runnable onComplete) {
        openAddPublicationDialogForEdit(service, null, onComplete);
    }

    public static void openAddPublicationDialogForEdit(PublicationService service, Publication pubToEdit, Runnable onComplete) {
        try {
            FXMLLoader loader = new FXMLLoader(ViewUtils.class.getResource("/add-publication-view.fxml"));
            Scene scene = new Scene(loader.load(), 600, 650);
            Stage stage = new Stage();
            stage.initStyle(StageStyle.DECORATED);
            stage.setScene(scene);

            AddPublicationController controller = loader.getController();

            controller.setServiceAndCallback(service, onComplete);

            if (pubToEdit != null) {
                controller.setEditingPublication(pubToEdit);
                stage.setTitle("Редактировать публикацию");
            } else {
                stage.setTitle("Добавить публикацию");
            }

            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            DialogUtils.showError("Ошибка", "Не удалось открыть окно", e.getMessage());
        }
    }

    public static void closeCurrentWindow(javafx.scene.Node node) {
        Stage stage = (Stage) node.getScene().getWindow();
        stage.close();
    }
}