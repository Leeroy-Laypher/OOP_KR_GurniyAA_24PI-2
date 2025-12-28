package org.example;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.example.model.*;
import org.example.service.PublicationService;
import org.example.service.StorageService;
import org.example.view.LoginDialog;
import org.example.view.MainController;

import java.time.Year;

public class

MainApp extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        User user = LoginDialog.showLoginDialog();
        if (user == null) {
            System.exit(0);
            return;
        }

        StorageService storageService = new StorageService();
        PublicationService publicationService = new PublicationService();

        boolean hasData = false;
        try {
            var loaded = storageService.loadPublications();
            if (loaded != null && !loaded.isEmpty()) {
publicationService.getAllPublications().addAll(loaded);
hasData = true;
        }
        } catch (Exception ignored) {}

        if (!hasData) {
addSampleData(publicationService);
            storageService.savePublications(publicationService.getAllPublications());
        }

FXMLLoader loader = new FXMLLoader(MainApp.class.getResource("/main-view.fxml"));
Scene scene = new Scene(loader.load(), 1400, 750);

MainController controller = loader.getController();
        controller.setServices(publicationService, storageService, new org.example.service.AnalyticsService());
        controller.setCurrentUser(user);
        controller.setMainStage(stage);

        stage.setTitle("Система ведения научных публикаций");
        stage.setScene(scene);
        stage.setWidth(1400);
        stage.setHeight(750);
        stage.setResizable(true);
        stage.show();
    }

    private void addSampleData(PublicationService service) {
        service.addPublication(new JournalArticle(
                "Гравитационные волны от слияния нейтронных звёзд: анализ данных LIGO-Virgo",
                new Author("Волков Алексей Игоревич", "Московский государственный университет, Физический факультет"),
                Year.of(2024),
                92,
                "Астрономический журнал",
                101,
                5
        ));

        service.addPublication(new JournalArticle(
                "Новые методы обнаружения экзопланет с помощью космического телескопа TESS",
                new Author("Кузнецов Дмитрий Андреевич", "Институт космических исследований РАН"),
                Year.of(2023),
                45,
                "Письма в Астрономический журнал",
                49,
                3
        ));

        service.addPublication(new ConferencePaper(
                "Применение нейросетей для классификации галактик по изображениям",
                new Author("Иванова Софья Андреевна", "Санкт-Петербургский государственный университет"),
                Year.of(2023),
                21,
                "XV Всероссийская конференция по космической астрономии",
                "Санкт-Петербург, Россия"
        ));

        service.addPublication(new ConferencePaper(
                "Моделирование формирования звёзд в галактике Млечный Путь",
                new Author("Соколов Михаил Петрович", "Казанский федеральный университет"),
                Year.of(2022),
                18,
                "Международная конференция «Астрофизика и космология»",
                "Казань, Россия"
        ));

        service.addPublication(new BookChapter(
                "Тёмная материя и её роль в динамике галактик",
                new Author("Петрова Елена Сергеевна", "Институт астрономии РАН, Москва"),
                Year.of(2023),
                38,
                "Современные проблемы астрофизики: сборник научных трудов",
                "Смирнов А.В., Чжоу Л.М.",
                "Наука"
        ));

        service.addPublication(new BookChapter(
                "История развития радиоастрономии в России",
                new Author("Фёдоров Владимир Николаевич", "Московский государственный университет"),
                Year.of(2021),
                24,
                "Астрономия в XX веке: научное наследие",
                "Лебедев С.А., Орлов А.И.",
                "Физматлит"
        ));
    }

    public static void main(String[] args) {
        launch();
    }
}












