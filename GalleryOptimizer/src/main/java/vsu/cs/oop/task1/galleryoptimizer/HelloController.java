package vsu.cs.oop.task1.galleryoptimizer;

import javafx.animation.ScaleTransition;
import javafx.fxml.FXML;
import javafx.scene.CacheHint;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.Duration;
import vsu.cs.oop.task1.galleryoptimizer.PhotoObject.CATEGORIES;
import vsu.cs.oop.task1.galleryoptimizer.PhotoObject.Folder;
import vsu.cs.oop.task1.galleryoptimizer.PhotoObject.Photo;
import vsu.cs.oop.task1.galleryoptimizer.PhotoObject.WEATHER;

import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class HelloController {

    @FXML
    private Label welcomeText;

    @FXML
    private TextField pathTextField;

    @FXML
    private FlowPane galleryContainer;

    @FXML
    private CheckBox natureCheck;
    @FXML
    private CheckBox animalCheck;
    @FXML
    private CheckBox naturmortCheck;
    @FXML
    private CheckBox peopleCheck;
    @FXML
    private CheckBox locationCheck;

    @FXML
    private CheckBox rainyCheck;
    @FXML
    private CheckBox sunnyCheck;
    @FXML
    private CheckBox darkCheck;
    @FXML
    private CheckBox calmCheck;
    @FXML
    private CheckBox warmCheck;

    private Obrabotchik obrabotchik = new Obrabotchik();
    private Folder mainfolder;

    @FXML
    private void onHelloButtonClick() {
        welcomeText.setText("Добро пожаловать! Нажмите 'Загрузить' для теста.");
    }

    private void addFolderImagesToGallery() {
        addPhotosToGallery(mainfolder.getContains());
    }

    private void addPhotosToGallery(List<Photo> photos) {
        galleryContainer.getChildren().clear();
        for(Photo photo : photos){
            addImageToGallery(photo);
        }
    }

    @FXML
    private void onLoadButtonClick() {
        String path = pathTextField.getText();

        if (path == null || path.trim().isEmpty()) {
            welcomeText.setText("загрузка из: путь не указан");
            return;
        }

        welcomeText.setText("загрузка из: " + path);
        try {
            mainfolder = obrabotchik.givePath(Path.of(path));
            addFolderImagesToGallery();
        } catch (Exception e) {
            welcomeText.setText("загрузка из: ошибка пути");
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Ошибка");
            alert.setHeaderText("Не удалось загрузить папку");
            alert.setContentText("Проверьте правильность указанного пути.");
            alert.showAndWait();
        }
    }

    @FXML
    private void onFilterChange() {
        if (mainfolder == null) return;

        Set<CATEGORIES> selectedCategories = new HashSet<>();
        if (natureCheck.isSelected()) selectedCategories.add(CATEGORIES.NATURE);
        if (animalCheck.isSelected()) selectedCategories.add(CATEGORIES.ANIMAL);
        if (naturmortCheck.isSelected()) selectedCategories.add(CATEGORIES.NATURMORT);
        if (peopleCheck.isSelected()) selectedCategories.add(CATEGORIES.PEOPLE);
        if (locationCheck.isSelected()) selectedCategories.add(CATEGORIES.LOCATION);

        Set<WEATHER> selectedWeather = new HashSet<>();
        if (rainyCheck.isSelected()) selectedWeather.add(WEATHER.RAINY);
        if (sunnyCheck.isSelected()) selectedWeather.add(WEATHER.SUNNY);
        if (darkCheck.isSelected()) selectedWeather.add(WEATHER.DARK);
        if (calmCheck.isSelected()) selectedWeather.add(WEATHER.CALM);
        if (warmCheck.isSelected()) selectedWeather.add(WEATHER.WARM);

        List<Photo> filteredPhotos = mainfolder.filterByTags(selectedCategories, selectedWeather);
        addPhotosToGallery(filteredPhotos);
    }

    private void addImageToGallery(Photo photo) {
        try {
            Image thumbnail = new Image(photo.getPath().toUri().toString(), 150, 150, true, true, true);
            ImageView imageView = new ImageView(thumbnail);
            imageView.setPreserveRatio(true);
            imageView.setFitWidth(150);
            imageView.setFitHeight(150);
            imageView.setSmooth(true);

            imageView.setCache(true);
            imageView.setCacheHint(CacheHint.SPEED);

            StackPane wrapper = new StackPane(imageView);
            wrapper.setStyle("-fx-border-color: #cccccc; -fx-border-width: 2; -fx-border-radius: 5;");

            wrapper.setCache(true);
            wrapper.setCacheHint(CacheHint.SPEED);

            StackPane.setMargin(wrapper, new javafx.geometry.Insets(8));

            ScaleTransition enterTransition = new ScaleTransition(Duration.millis(200), wrapper);
            enterTransition.setToX(1.15);
            enterTransition.setToY(1.15);

            ScaleTransition exitTransition = new ScaleTransition(Duration.millis(200), wrapper);
            exitTransition.setToX(1.0);
            exitTransition.setToY(1.0);

            wrapper.setOnMouseEntered(event -> {
                wrapper.setStyle("-fx-border-color: #0078d7; -fx-border-width: 3; -fx-border-radius: 5; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.5), 15, 0, 0, 0);");
                enterTransition.playFromStart();
            });

            wrapper.setOnMouseExited(event -> {
                wrapper.setStyle("-fx-border-color: #cccccc; -fx-border-width: 2; -fx-border-radius: 5; -fx-effect: null;");
                exitTransition.playFromStart();
            });

            wrapper.setOnMouseClicked(event -> {
                openImageInNewWindow(photo);
            });

            galleryContainer.getChildren().add(wrapper);

        } catch (Exception e) {
            System.err.println("Ошибка загрузки изображения: " + photo.getPath());
        }
    }

    private void openImageInNewWindow(Photo photo) {
        try {
            Image fullImage = new Image(photo.getPath().toUri().toString(), 800, 600, true, true, true);
            ImageView fullImageView = new ImageView(fullImage);

            fullImageView.setPreserveRatio(true);
            fullImageView.setFitWidth(800);
            fullImageView.setFitHeight(600);

            StringBuilder tagInfo = new StringBuilder();
            tagInfo.append("Файл: ").append(photo.getName()).append("\n");
            tagInfo.append("Размер: ").append((int)fullImage.getWidth()).append("x").append((int)fullImage.getHeight()).append("\n");

            if (!photo.getCategories().isEmpty()) {
                tagInfo.append("Категории: ");
                photo.getCategories().forEach(cat -> tagInfo.append(cat).append(" "));
                tagInfo.append("\n");
            }

            if (!photo.getWeather().isEmpty()) {
                tagInfo.append("Погода: ");
                photo.getWeather().forEach(w -> tagInfo.append(w).append(" "));
            }

            Label infoLabel = new Label(tagInfo.toString());
            infoLabel.setStyle("-fx-text-fill: white; -fx-background-color: rgba(0,0,0,0.7); -fx-padding: 10; -fx-font-size: 14px;");

            VBox root = new VBox(fullImageView, infoLabel);
            root.setAlignment(javafx.geometry.Pos.CENTER);

            Stage newStage = new Stage();
            newStage.setTitle("Просмотр изображения");
            newStage.setScene(new Scene(root));
            newStage.show();
        } catch (Exception e) {
            System.err.println("Не удалось открыть изображение в новом окне: " + photo.getPath());
        }
    }
}